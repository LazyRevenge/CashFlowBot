package org.cashflow.bot.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Dictionary {
    private static final Set<String> dictionary =  Set.of(
        "зарплата", "продукты", "одежда и обувь", "косметика", "аптека", "транспорт",
        "рестораны и кафе", "коммунальные услуги", "образование", "путешествия", "переводы людям",
        "комиссия", "электроника", "дети");
    //приватный конструктор для неизменяемости словаря из вне
    private Dictionary(){}

    //проверка на допустимость категории
    public static boolean isValid (String category){
        if (category == null) return false;
        return dictionary.contains(category);
    }

    public static String getDictionary(){
        List<String> sorted = new ArrayList<>(dictionary);
        sorted.sort(null);
        return String.join(" ", sorted);
    }
}
