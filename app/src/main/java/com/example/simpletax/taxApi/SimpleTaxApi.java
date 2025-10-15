package com.example.simpletax.taxApi;

import com.example.simpletax.domain.DeductibleForm;
import com.example.simpletax.domain.IncomeForm;
import com.example.simpletax.domain.TaxForm;

import java.util.List;

public interface SimpleTaxApi {

    int INSERT = 0;
    int UPDATE = 1;
    int DELETE = 2;
    interface SimpleTaxApiListener {
        void onTaxFormsUpdated();
    }

    double EFFECTIVE_TAX_RATE = 0.25;

    void loadInitialIncomeForms();

    void fetchT5();

    List<IncomeForm> getIncomeForms();

    List<TaxForm> getTaxForms();

    void addDeductibleForm(DeductibleForm deductibleForm);

    void addIncomeForm(IncomeForm incomeForm);

    void removeIncomeForm(int position);

    void toggleDeductibleForm(int position);

    double getGrossIncome();

    double getDeductions();

    double getTaxableIncome();

    double getNetIncome();

}
