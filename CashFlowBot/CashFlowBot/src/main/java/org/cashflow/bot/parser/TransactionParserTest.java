package org.cashflow.bot.parser;

import org.cashflow.bot.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class TransactionParserTest {

    @Test
    public void TransactionParseTest(){

        String input = "-1000 еда";
        long userId = 12345;

        Transaction transaction = TransactionParser.parse(input,userId);

        Assertions.assertEquals(-1000.0, transaction.getAmount(), 0.001);
        Assertions.assertEquals("еда", transaction.getCategory());
        Assertions.assertEquals(userId, transaction.getUserId());
        Assertions.assertNotNull(transaction.getTimestamp());

    }

    @Test
    public void testParseNoSpace(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            TransactionParser.parse("100",12345);
        });
    }

    @Test
    public void testParseInvalidAmountArgument(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            TransactionParser.parse("abc еда", 12345);
        });
    }

    @Test
    public void testParseInvalidCategoryArgument(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            TransactionParser.parse("100 ", 12345);
        });
    }

    @Test
    public void testParseValidInput() {
        Transaction tx = TransactionParser.parse("-300 еда", 12345);
        System.out.println("Сумма: " + tx.getAmount());
        System.out.println("Категория: " + tx.getCategory());
    }
}
//Ошибки, найденные во время тестов:
//1. "123 еда павфд" - выглядит очень плохо, но ошибкой не является, так как "-300 доставка еды" уже правильно.
//2. "123 едааааа" автотестами принимается и как таковой ошибкой не считается, но лучше шаблонный ввод.
//3. "123 123" считается правильным, но второй аргумент не является категорией - ошибка.
//4. "еда 123" на данный момент ошибка, но в перспективе нужно сделать не ошибкой, а возможностью записи.
//5. ""-300 Едa_1234567890" ну похоже на че то странное, но предположительно ошибка

//сам принцип работы всего этого теста, проверить правильность обработки данных, все бурные фантазии можно проверять в testParseValidInput()
//там в input можно менять все что душе угодно