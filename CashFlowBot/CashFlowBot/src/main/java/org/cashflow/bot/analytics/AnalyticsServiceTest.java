package org.cashflow.bot.analytics;

import org.cashflow.bot.model.Transaction; // чтобы создавать транзакции
import org.junit.jupiter.api.Test; // чтобы использовать @Test
import java.time.LocalDateTime;  // для дат
import java.util.ArrayList; // для списка транзакций

import static org.junit.jupiter.api.Assertions.*; // чтобы писать assertTrue и т.д.

public class AnalyticsServiceTest {


//@Test
//    Что это такое?
//    Это аннотация (начинается с @) из библиотеки JUnit.
//    Она говорит JUnit:
//            «Этот метод — тест. Запусти его как проверку».
//    Что делает JUnit?
//    Когда ты запускаешь тесты (в IDE или через mvn test), JUnit:
//    Находит все методы с @Test
//    Выполняет каждый из них
//    Смотрит, упал ли метод с ошибкой или нет
//    Пишет: "Passed" или "Failed"

    @Test
    public void testDailyReport() {
        // Подготовка данных
        ArrayList<Transaction> transactions = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime prevDay = LocalDateTime.now().minusHours(25);
        LocalDateTime nextDay = LocalDateTime.now().plusHours(25);

        transactions.add(new Transaction(123, 5000, "доход", now));
        transactions.add(new Transaction(123, -300, "еда", now));
        transactions.add(new Transaction(123, -300, "еда", prevDay));
        transactions.add(new Transaction(123, -300, "еда", nextDay));

        // Вызов метода
        AnalyticsService service = new AnalyticsService();
        String result = service.getFinancialDailyReport(transactions);

        // Вывести результат в консоль
        System.out.println("=== РЕЗУЛЬТАТ ОТЧЁТА ===");
        System.out.println(result);
        System.out.println("========================");

//        Что делает assertTrue?
//        Это метод из JUnit
//        Он проверяет: условие в скобках == true
//        Если true  тест проходит
//        Если false тест падает и пишет:
//        "Assertion failed"

//        Что делает result.contains("...")?
//        Это метод строки в Java
//        Проверяет: содержит ли строка result подстроку?
//        Например:
//        Доходы: 5000 руб".contains("Доходы: 5000") → true


        // Проверка (assertions)
        assertTrue(result.contains("Доходы: 5000"));
        assertTrue(result.contains("Расходы: 300"));
        assertTrue(result.contains("✅ Прибыль: 4700"));
    }

    @Test
    public void testWeeklyReport() {
        // Подготовка данных
        ArrayList<Transaction> transactions = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastWeek = now.minusDays(5);
        LocalDateTime prevWeek = now.minusDays(8);
        LocalDateTime nextWeek = now.plusDays(8);

        transactions.add(new Transaction(123, 2000, "доход", now));
        transactions.add(new Transaction(123, -500, "еда", lastWeek));
        transactions.add(new Transaction(123, -500, "еда", prevWeek));
        transactions.add(new Transaction(123, -500, "еда", nextWeek));

        // Вызов метода
        AnalyticsService service = new AnalyticsService();
        String result = service.getFinancialWeeklyReport(transactions);

        // Проверка
        assertTrue(result.contains("Доходы: 2000"));
        assertTrue(result.contains("Расходы: 500"));
        assertTrue(result.contains("✅ Прибыль: 1500"));
    }


    @Test
    public void testMonthlyReport(){

    ArrayList<Transaction> transactions = new ArrayList<>();
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime lastWeek = now.minusDays(5);
    LocalDateTime lastMonth = now.plusDays(15); //это отработало
//    LocalDateTime lastMonth = now.minusDays(15); // в итоге ошибка и тут
    LocalDateTime lastMoreMonth= now.plusDays(20);
//    LocalDateTime lastMoreMonth = now.minusDays(32); //ошибка

    transactions.add(new Transaction(123, 1500, "квартира", lastWeek));
    transactions.add(new Transaction(123, -100, "еда", lastMonth));
//    transactions.add(new Transaction(123, -100, "еда", lastMonth)); (1)
    transactions.add(new Transaction(123, 2000, "пиво", lastMoreMonth));



    AnalyticsService service = new AnalyticsService();
    String result = service.getFinancialMonthlyReport(transactions);

    System.out.println("=== РЕЗУЛЬТАТ ОТЧЁТА ===");
    System.out.println(result);
    System.out.println("========================");

    assertTrue(result.contains("Доходы: 1500"));
    assertTrue(result.contains("Расходы: 100")); // в итоге ошибку выплюнуло тут а вот почему
    // в методах все транзакции сравниваются, в частности метода для месяца, сравничаются с началом текущего месяца
    // а я написал (1) минус 15 дней то есть, пишу я это 12 числа, следовательно, минус 15 дней это прошлый месяц, короче  я дурачок
//    assertTrue(result.contains("✅ Прибыль: 1000"));

    assertTrue(result.contains("✅ Прибыль: 1400"));
    //столкунлся с проблемой что учитывается, что не раньше первого числа, а после конца месяца учитывается
    //всё, сделал, теперь учитывается начало месяца и конец

    }
}