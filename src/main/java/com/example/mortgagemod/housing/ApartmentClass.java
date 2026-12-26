package com.example.mortgagemod.housing;

public enum ApartmentClass {
    ECONOMY(5000, 300),
    COMFORT(15000, 900),
    LUXURY(40000, 2400);

    private final int price;
    private final int monthlyPayment;

    ApartmentClass(int price, int monthlyPayment) {
        this.price = price;
        this.monthlyPayment = monthlyPayment;
    }

    public int getPrice() {
        return price;
    }

    public int getMonthlyPayment() {
        return monthlyPayment;
    }
}
