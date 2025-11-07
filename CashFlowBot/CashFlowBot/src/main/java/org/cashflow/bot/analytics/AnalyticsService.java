package org.cashflow.bot.analytics;
import org.cashflow.bot.model.Transaction;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.ArrayList;

public class AnalyticsService {

    //ежедневный отсчёт

    public String getFinancialDailyReport(ArrayList<Transaction> transactions) {
        double income = 0.0; // доходы
        double expenses = 0.0; //расходы
        LocalDateTime startOfToday = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0); // начало дня

        LocalDateTime endOfToday = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999999999);//конец дня

        for (Transaction t : transactions) {
            if (!t.getTimestamp().isBefore(startOfToday) && !t.getTimestamp().isAfter(endOfToday)) {
                double amount = t.getAmount();
                if (amount > 0) {
                    income += amount;          // доходы — как есть
                } else if (amount < 0) {
                    expenses += -amount;       // расходы — делаем положительными
                }
            }
        }

        // Формируем итоговое сообщение
        StringBuilder sb = new StringBuilder();
        sb.append("Финансовый отчёт за сегодня:\n");
        sb.append("Доходы: ").append(income).append(" руб\n");
        sb.append("Расходы: ").append(expenses).append(" руб\n");
        sb.append("\n");

        double balance = income - expenses;
        if (balance >= 0) {
            sb.append("✅ Прибыль: ").append(balance).append(" руб");
        } else {
            sb.append("⚠️ Убыток: ").append((-balance)).append(" руб");
        }

        return sb.toString();
    }

    //отсчёт за неделю

    public String getFinancialWeeklyReport(ArrayList<Transaction> transactions) {
        double income = 0.0;
        double expenses = 0.0;

        //.with(previousOrSame(MONDAY)) перемещает дату на ближайший понедельник назад (или остаётся, если сегодня понедельник)

        LocalDateTime starOfWeek = LocalDateTime.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        LocalDateTime endOfWeek = LocalDateTime.now()
                .with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                .withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        for (Transaction t : transactions) {
            if (!t.getTimestamp().isBefore(starOfWeek) && !t.getTimestamp().isAfter(endOfWeek) ) {
                double amount = t.getAmount();
                if (amount > 0) {
                    income += amount;
                } else if (amount < 0) {
                    expenses += -amount;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Финансовый отчёт за неделю:\n");
        sb.append("Доходы: ").append(income).append(" руб\n");
        sb.append("Расходы: ").append(expenses).append(" руб\n");
        sb.append("\n");

        double balance = income - expenses;
        if (balance >= 0) {
            sb.append("✅ Прибыль: ").append(balance).append(" руб");
        } else {
            sb.append("⚠️ Убыток: ").append((-balance)).append(" руб");
        }

        return sb.toString();


    }


    //месячный отсчёт

    public String getFinancialMonthlyReport(ArrayList<Transaction> transactions) {
        double income = 0.0;
        double expenses = 0.0;
        LocalDateTime startOfMonth = LocalDateTime.now()
                .withDayOfMonth(1)          // устанавливает первое число месяца
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        LocalDateTime endOfMonth = LocalDateTime.now().withDayOfMonth(1)
                .plusMonths(1)
                .minusDays(1)
                .withHour(23).withMinute(59).withSecond(59).withNano(999999999); //последний день месяца


        for (Transaction t : transactions) {
            if (!t.getTimestamp().isBefore(startOfMonth) && !t.getTimestamp().isAfter(endOfMonth)) {
                double amount = t.getAmount();
                if (amount > 0) {
                    income += amount;
                } else if (amount < 0) {
                    expenses += -amount;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Финансовый отчёт за месяц:\n");
        sb.append("Доходы: ").append(income).append(" руб\n");
        sb.append("Расходы: ").append(expenses).append(" руб\n");
        sb.append("\n");

        double balance = income - expenses;
        if (balance >= 0) {
            sb.append("✅ Прибыль: ").append(balance).append(" руб");
        } else {
            sb.append("⚠️ Убыток: ").append((-balance)).append(" руб");
        }

        return sb.toString();


    }
}




//то есть через getTimestamp()(класс Transaction) мы подтягиваем время когда была сделана транзацкия, метод isBefore проверяет была ли сделана транзакция раньше этого времени
//мы проверяем отрицание этого факта
//дальше мы смотрим, что сумма меньше нуля