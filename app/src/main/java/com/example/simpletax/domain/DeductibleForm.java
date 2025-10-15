package com.example.simpletax.domain;

import java.util.Objects;

public class DeductibleForm extends TaxForm {

    private final double deductiblePercent;
    private final double max;
    private boolean enabled;

    public DeductibleForm(
        String name,
        String id,
        double deductiblePercent,
        double minGrossIncome
    ) {
        super(name, id);
        this.deductiblePercent = deductiblePercent;
        this.max = minGrossIncome;
        this.enabled = true;
    }

    public double getDeductiblePercent() {
        return deductiblePercent;
    }

    public double getMax() {
        return max;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void flipEnabled() {
        this.enabled = !this.enabled;
    }

    public void setEnabled(boolean isEnabled) { this.enabled = isEnabled; }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DeductibleForm that = (DeductibleForm) o;
        return Double.compare(deductiblePercent, that.deductiblePercent) == 0 && Double.compare(max, that.max) == 0 && enabled == that.enabled;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), deductiblePercent, max, enabled);
    }
}
