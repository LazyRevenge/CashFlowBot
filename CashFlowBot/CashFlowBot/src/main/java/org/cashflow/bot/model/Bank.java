package org.cashflow.bot.model;

import java.util.Map;

public class Bank {
    private final String name;
    private final Map<String, Double> cashback;
    //конструктор
    public Bank(String name, Map<String, Double> cashback) {
        this.name = name;
        this.cashback = cashback; //спросить про Map(HashMap или TreeMap), нужно ли при наших объемах использование hashmap
    }
    //геттеры
    public String getName() {
        return name;
    }
    public Map<String, Double> getCashback(){
        return cashback;
    }

}

