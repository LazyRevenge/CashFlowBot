package org.cashflow.bot;

import org.cashflow.bot.analytics.AnalyticsService;
import org.cashflow.bot.model.Transaction;
import org.cashflow.bot.parser.Dictionary;
import org.cashflow.bot.parser.TransactionParser;
import org.cashflow.bot.storage.DeletedTransactions;
import org.cashflow.bot.storage.InMemoryStorage;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;


public class CashFlowBot extends TelegramLongPollingBot {

    private final Map<Long, Boolean> userWaitingForDelete = new HashMap<>();
    private final Map<Long, Map<Integer, UUID>> userSessionMap = new HashMap<>(); //NOTE: временное хранилище для функции вывода транзакций и удаления

    private final InMemoryStorage storage = new InMemoryStorage();
    private final AnalyticsService analyticsService = new AnalyticsService();
    private final DeletedTransactions deletedTransactions = new DeletedTransactions();

    @Override
    public String getBotUsername() {
        return "CASH_FLOW0_BOT";
    }

    @Override
    public String getBotToken() {
        return ""; // сюда вставь токен
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String message = update.getMessage().getText();

            //айди чата и пользователя
            long userId = update.getMessage().getFrom().getId();
            long chatId = update.getMessage().getChatId();


            if (message.startsWith("/")) {
                receiveCommand(userId, chatId, message);
                return; // важно выйти
            }


            if (userWaitingForDelete.getOrDefault(userId, false)) {
                receiveCommand(userId, chatId, message);
                return; // важно выйти
            }

            receiveTransaction(userId, chatId, message);
        }

        else if (update.hasCallbackQuery()){
            receiveCallbackQuery(update.getCallbackQuery());
        }
    }

    //обработчик сообщения

    private static final Set<String> COMMANDS = Set.of(
            "/start", "/dailystats", "/weeklystats", "/monthlystats", "/mytransactions", "/categories",
            "/delete"
    );

    private void receiveTransaction(long userId, long chatId, String message){


        if (COMMANDS.contains(message)){
            return;
        }

        try {

            Transaction transaction = TransactionParser.parse(message, userId);
            TransactionValidator.validate(transaction);
            storage.addTransaction(transaction);

            SendMessage response = new SendMessage();
            response.setChatId(String.valueOf(chatId));
            response.setText("Записано: " + transaction.getAmount() + " --> " + transaction.getCategory());
            execute(response);

        }catch(Exception e) { //NOTE: ловим любую ошибку
            SendMessage response = new SendMessage();
            response.setChatId(String.valueOf(chatId));
            response.setText("Ошибка: " + e.getMessage());
            try {
                execute(response);
            } catch(TelegramApiException ex){ //NOTE: ловим только ТГ ошибки
                ex.printStackTrace();
            }

        }

    }

    //HACK
    private void handleDeleteInCommand(long userId, long chatId, String numberText, SendMessage response) {
        try {
            int transactionNumber = Integer.parseInt(numberText);
            Map<Integer, UUID> numberToIdMap = userSessionMap.get(userId);

            if (numberToIdMap != null && numberToIdMap.containsKey(transactionNumber)) {
                UUID transactionId = numberToIdMap.get(transactionNumber);

                // Находим транзакцию по ID
                Transaction transactionToDelete = null;
                for (Transaction t : storage.getByUserId(userId)) {
                    if (t.getTransactionId().equals(transactionId)) {
                        transactionToDelete = t;
                        break;
                    }
                }

                if (transactionToDelete != null) {
                    deletedTransactions.deleteTransaction(transactionId, transactionToDelete);
                    response.setText("Транзакция номер " + transactionNumber + " удалена");

                    userSessionMap.remove(userId);

                } else {
                    response.setText("Транзакция не найдена");
                }
            } else {
                response.setText("Транзакция с номером " + transactionNumber + " не найдена");
            }

        } catch (NumberFormatException e) {
            response.setText("Введите корректный номер транзакции");
        }

        userWaitingForDelete.put(userId, false);

        try {
            execute(response);
        } catch (TelegramApiException ex) {
            ex.printStackTrace();
        }
    }

    //NOTE: Фукнкция введена для того, чтобы в дальнейшем использовать в функиции удаления
    private void showListOfTransactions(long userId, SendMessage response) throws TelegramApiException{
        ArrayList<Transaction> transaction = storage.getByUserId(userId);
        StringBuilder sb = new StringBuilder();
        if (transaction.isEmpty()) {
            response.setText("Список ваших транзакций пуст");
            try {
                execute(response);
            }catch (TelegramApiException ex){
                ex.printStackTrace();
            }
            return; //NOTE: важно выйти из метода, иначе выполнение может продолжиться и привести к ошибкам
        }

        Map<Integer, UUID> currentNumberToIdDict = new HashMap<>();
        int counter = 1;

        for (Transaction t : transaction) {

            if (deletedTransactions.isDeleted(t.getTransactionId())){
                continue;
            }

            currentNumberToIdDict.put(counter, t.getTransactionId());

            double amount = t.getAmount();
            String category = t.getCategory();
            String timestamp = t.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy"));
            sb
                    .append(counter)
                    .append(". ")
                    .append(amount)
                    .append(" руб | ")
                    .append(category)
                    .append(" | ")
                    .append(timestamp)
                    .append("\n");

            counter = counter + 1;

        }
        userSessionMap.put(userId, currentNumberToIdDict);

        response.setText(sb.toString());
        execute(response);
    }

    //обработчик команд
    private void receiveCommand(long userId, long chatId, String command){
        //TODO: возможно следует сделать через свитч кейс
        //FIXME: добавить исключения команд в парсере
        try { ///NOTE: команды аналитики
            SendMessage response = new SendMessage();
            response.setChatId(String.valueOf(chatId));

            if (userWaitingForDelete.getOrDefault(userId, false)){
                handleDeleteInCommand(userId, chatId, command, response);
                return;
            }

            else if ("/start".equals(command)) {
                // Отправляем inline-кнопки
                inLineButtons(chatId);
            }

            else if ("/dailystats".equals(command)) {
                ArrayList<Transaction> transaction = storage.getByUserId(userId);
                String report = analyticsService.getFinancialDailyReport(transaction);
                response.setText(report);
                execute(response);
            }

            else if("/weeklystats".equals(command)){
                ArrayList<Transaction> transaction = storage.getByUserId(userId);
                String report = analyticsService.getFinancialWeeklyReport(transaction);
                response.setText(report);
                execute(response);
            }
            else if("/monthlystats".equals(command)){
                ArrayList<Transaction> transaction = storage.getByUserId(userId);
                String report = analyticsService.getFinancialMonthlyReport(transaction);
                response.setText(report);
                execute(response);
            }
            else if ("/mytransactions".equals(command)) {
                showListOfTransactions(userId, response);
            }
            else if("/delete".equals(command)){

                showListOfTransactions(userId, response);
                Map<Integer, UUID> userTransactions = userSessionMap.get(userId);
                if (userTransactions != null && !userTransactions.isEmpty()){
                    userWaitingForDelete.put(userId, true);

                    try {
                        SendMessage instruction = new SendMessage();
                        instruction.setChatId(String.valueOf(chatId));
                        instruction.setText("Введите номер транзакции для удаления:");
                        execute(instruction);
                    } catch (TelegramApiException ex) {
                        ex.printStackTrace();
                    }

                }

            }

            else if("/categories".equals(command)){
                String categoryList = Dictionary.getDictionary();
                response.setText("Все категории:\n" + categoryList);
                execute(response);
            }

            else{
                response.setText("неизвестная команда\n попробуйте /dailystats, /weeklystats, /monthlystats, /mytransactions, /categories");
            }

        }catch (Exception e){SendMessage response = new SendMessage();
            response.setChatId(String.valueOf(chatId));
            response.setText("Ошибка: " + e.getMessage());
            try {
                execute(response);
            } catch(TelegramApiException ex){
                ex.printStackTrace();
            }

        }


    }

    private void receiveCallbackQuery(CallbackQuery callbackQuery){
        String callbackData = callbackQuery.getData();
        long userId = callbackQuery.getFrom().getId();
        long chatId = callbackQuery.getMessage().getChatId();

        SendMessage response = new SendMessage();
        response.setChatId(String.valueOf(chatId));

        ArrayList<Transaction> transaction = storage.getByUserId(userId);


        if (callbackData.equals("daily")){
            response.setText(analyticsService.getFinancialDailyReport(transaction));
        }
        else if (callbackData.equals("weekly")){
            response.setText(analyticsService.getFinancialWeeklyReport(transaction));
        }
        else if (callbackData.equals("monthly")){
            response.setText(analyticsService.getFinancialMonthlyReport(transaction));
        }
        else if (callbackData.equals("categories")){
            response.setText(Dictionary.getDictionary());
        }
        else if (callbackData.equals("history")){

            StringBuilder sb = new StringBuilder();
            if (transaction.isEmpty()) {
                response.setText("Список ваших транзакций пуст");
                try {
                    execute(response);
                }catch (TelegramApiException ex){
                    ex.printStackTrace();
                }
                return; //NOTE: важно выйти из метода, иначе выполнение может продолжиться и привести к ошибкам
            }

            for (Transaction t : transaction) {

                double amount = t.getAmount();
                String category = t.getCategory();
                String timestamp = t.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd.MM.yyyy"));
                sb.append(amount)
                        .append(" руб | ")
                        .append(category)
                        .append(" | ")
                        .append(timestamp)
                        .append("\n");
            }

            response.setText(sb.toString());



        }
        else{
            response.setText("Неизвестная команда");
        }


    try {
        execute(response);
    } catch (TelegramApiException e) {
        e.printStackTrace();
    }

}

    //NOTE: телеграмм выдаёт кнопки в виде двумерного массива(грубого говоря таблица)
    //NOTE: InlineKeyboardMarkup класс, который создаёт структуру кнопок("рамку")

    private void inLineButtons(long chatId) {

        SendMessage response = new SendMessage();
        response.setChatId(String.valueOf(chatId));
        response.setText("Выберите действие:");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        //первая строка кнопок
        List<InlineKeyboardButton> row1 = new ArrayList<>();

        InlineKeyboardButton daily = new InlineKeyboardButton(); //создали кнопку
        daily.setText("День"); //что кнопка показывает
        daily.setCallbackData("daily"); //текст, который получаем при нажатии на кнопку
        row1.add(daily);

        InlineKeyboardButton weekly = new InlineKeyboardButton();
        weekly.setText("Неделя");
        weekly.setCallbackData("weekly"); //текст, который получаем при нажатии на кнопку
        row1.add(weekly);

        keyboard.add(row1);

        //Вторая строка кнопок
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton monthly = new InlineKeyboardButton();
        monthly.setText("Месяц");
        monthly.setCallbackData("monthly");
        row2.add(monthly);

        InlineKeyboardButton history = new InlineKeyboardButton();
        history.setText("История");
        history.setCallbackData("history");
        row2.add(history);

        keyboard.add(row2);

        markup.setKeyboard(keyboard); //положили кнопки в "рамку"
        response.setReplyMarkup(markup); //привязали к сообщению

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        InlineKeyboardButton addTransaction = new InlineKeyboardButton();
        addTransaction.setText("Добавить транзакцию");
        addTransaction.setCallbackData("addtransaction");
        row3.add(addTransaction);

        InlineKeyboardButton deleteTransaction = new InlineKeyboardButton();
        deleteTransaction.setText("Удалить транзакцию");
        deleteTransaction.setCallbackData("deletetransaction");
        row3.add(deleteTransaction);

        keyboard.add(row3);

        List<InlineKeyboardButton> row4 = new ArrayList<>();
        InlineKeyboardButton categories = new InlineKeyboardButton();
        categories.setText("Категории");
        categories.setCallbackData("categories");
        row4.add(categories);

        keyboard.add(row4);

        try {
            execute(response);
        } catch (TelegramApiException e) {
            e.printStackTrace();


        }
    }

    public static class TransactionValidator{
        public static void validate(Transaction transaction) throws IllegalArgumentException {
            if (transaction == null){
                throw new IllegalArgumentException("Транзакция не может быть пустой");
            }
            if (transaction.getAmount() == 0){
                throw new IllegalArgumentException("Сумма не может быть нулевой");
            }
            if(!Dictionary.isValid(transaction.getCategory())){
                throw new IllegalArgumentException("Такой категории нет: " + transaction.getCategory());

            }
        }
    }

}
