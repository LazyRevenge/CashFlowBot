package org.cashflow.bot.parser;
import org.cashflow.bot.model.Transaction;
import java.time.LocalDateTime;

public class TransactionParser {

    public static Transaction parse(String input, long userId){
        String text = input.trim(); //убираем первый и последний пробелы

        if(input.trim().isEmpty()) {
            throw new IllegalArgumentException("где строка");
        }//ну думаю тут все понятно
        int firstSpace = text.indexOf(" "); //там где первый пробел
        if (firstSpace == -1) {
            throw new IllegalArgumentException("Формат: <сумма>, <категория>");//короче если пробела нет то кердык
        }

        String amountStr = text.substring(0, firstSpace).trim();//разделяем на подстроки и удаляем пробелы
        String category = text.substring(firstSpace + 1).trim();

        if (category.isEmpty()) {
            throw new IllegalArgumentException("где категория");
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr.replace(',','.'));//здесь прикол в том, что пользователь может написать условно 149,9 потратил, а в java разделитель не . а ,
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Давайка ещё разок " + amountStr);
        }

        double copecs = amount * 100;

        if (copecs % 1 != 0 ){
            throw new IllegalArgumentException("Максимум 2 цифры после запятой");
        }


        return new Transaction(userId, amount, category.toLowerCase(), LocalDateTime.now());
    }



}







