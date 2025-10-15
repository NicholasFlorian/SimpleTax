package com.example.simpletax.domain;

import java.util.Objects;

public class IncomeForm extends TaxForm {

    private double amount;

    public IncomeForm(String name, String id, double amount) {
        super(name, id);
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        IncomeForm that = (IncomeForm) o;
        return Double.compare(amount, that.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), amount);
    }
}
