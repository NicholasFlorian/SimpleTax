package com.example.simpletax.taxApi;

import android.util.Log;

import com.example.simpletax.domain.DeductibleForm;
import com.example.simpletax.domain.IncomeForm;
import com.example.simpletax.domain.TaxForm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import kotlin.TypeCastException;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class RestSimpleTaxApi implements SimpleTaxApi {

    SimpleTaxApiListener listener;
    DeductibleService deductibleService;

    ArrayList<TaxForm> taxForms;
    ArrayList<DeductibleForm> deductibleForms;
    HashMap<String, ArrayList<IncomeForm>> idToIncomeForms;

    double grossIncome;
    double deductions;
    double taxableIncome;
    double netIncome;

    public RestSimpleTaxApi(SimpleTaxApiListener listener) {

        this.listener = listener;

        Retrofit retrofit = Client.getRetrofitClient();
        deductibleService = retrofit.create(DeductibleService.class);

        taxForms = new ArrayList<>();
        deductibleForms = new ArrayList<>();
        idToIncomeForms = new HashMap<>();

        grossIncome = 0;
        deductions = 0;
        taxableIncome = 0;
        netIncome = 0;
    }

    private void updateData(int position) {

        // update calculations
        grossIncome = 0;
        deductions = 0;
        taxableIncome = 0;
        netIncome = 0;

        List<IncomeForm> incomeForms = this.getIncomeForms();
        for(IncomeForm incomeForm : incomeForms ) {
            grossIncome+=incomeForm.getAmount();
        }

        for(DeductibleForm deductibleForm: deductibleForms) {

            if(!deductibleForm.isEnabled()) {
                continue;
            }

            double deductible = 0;

            String deductibleFormId = deductibleForm.getId();
            if(deductibleFormId.isEmpty()) {

                deductible = Math.min(
                    deductibleForm.getDeductiblePercent() * grossIncome,
                    deductibleForm.getMax()
                );
            }
            else {
                ArrayList<IncomeForm> subIncomeForms = idToIncomeForms.get(deductibleFormId);

                if(subIncomeForms == null || subIncomeForms.isEmpty()) {
                    continue;
                }

                double deductibleIdAmount = 0;
                for(IncomeForm incomeForm : incomeForms ) {
                    deductibleIdAmount+=incomeForm.getAmount();
                }

                deductible = Math.min(
                    deductibleForm.getDeductiblePercent() *  deductibleIdAmount,
                    deductibleForm.getMax()
                );
            }

            deductions+=deductible;
        }
        taxableIncome = grossIncome - deductions;
        netIncome = taxableIncome * 0.85;

        // update list
        taxForms.clear();
        taxForms.addAll(deductibleForms);
        taxForms.addAll(incomeForms);
        listener.onTaxFormsUpdated(position);
    }

    @Override
    public void loadInitialIncomeForms() {

        this.addIncomeForm(new IncomeForm("Marc Anthony Group", "BCTD", 40));
        this.addIncomeForm(new IncomeForm("Laughing Stock LTD", "WSET", 140));
        this.addIncomeForm(new IncomeForm("Earls", "3RL", 300));
        this.addIncomeForm(new IncomeForm("Upper Bench", "BCTD", 75));
    }

    @Override
    public void fetchT5() {

        Call<List<DeductibleForm>> call = deductibleService.getDeductibles();

        call.enqueue(new Callback<List<DeductibleForm>>() {
            @Override
            public void onResponse(
                Call<List<DeductibleForm>> call,
                Response<List<DeductibleForm>> response
            ) {

                if(!response.isSuccessful()) {
                    Log.e("REST_simpleTax", response.message());
                    return;
                }
                if(response.body() == null) {
                    Log.e("REST_simpleTax", "NULL BODY");
                    return;
                }

                Log.e("REST_simpleTax", "Success");
                deductibleForms.clear();
                listener.onTaxFormsUpdated(0);
                for(DeductibleForm deductibleForm : response.body()) {
                    addDeductibleForm(deductibleForm);
                }
            }

            @Override
            public void onFailure(
                Call<List<DeductibleForm>> call,
                Throwable t
            ) {

                Log.e("REST_simpleTax", t.getMessage());
            }
        });
    }

    @Override
    public List<IncomeForm> getIncomeForms() {

        return idToIncomeForms
            .values()
            .stream()
            .flatMap(ArrayList::stream)
            .sorted(Comparator.comparing(TaxForm::getCreatedAt))
            .toList();
    }

    @Override
    public List<TaxForm> getTaxForms() {

        return taxForms;
    }

    @Override
    public void addDeductibleForm(DeductibleForm deductibleForm){

        deductibleForm.setEnabled(true);
        deductibleForms.add(deductibleForm);
        updateData(deductibleForms.size() - 1);
    }

    @Override
    public void addIncomeForm(IncomeForm incomeForm) {

        String id = incomeForm.getId();
        if(idToIncomeForms.containsKey(id)){
            idToIncomeForms.get(id).add(incomeForm);
        } else {
            ArrayList<IncomeForm> incomeForms = new ArrayList<>();
            incomeForms.add(incomeForm);
            idToIncomeForms.put(id, incomeForms);
        }
    }

    @Override
    public void removeIncomeForm(int position) {

        TaxForm incomeForm = taxForms.get(position);
        if(incomeForm.getClass() != IncomeForm.class) {
            throw new TypeCastException("Not an incomeForm");
        }

        String id = incomeForm.getId();
        if(idToIncomeForms.containsKey(id)) {
            ArrayList<IncomeForm> incomeForms = idToIncomeForms.get(id);
            if(!incomeForms.remove(incomeForm)) {
                throw new TypeCastException("Form not removed");
            }

            if(incomeForms.isEmpty()) {
                idToIncomeForms.remove(id);
            }
        }
        else {
            throw new TypeCastException("Form not found in Hash");
        }

        updateData(position);
    }

    @Override
    public void toggleDeductibleForm(int position) {

        deductibleForms.get(position).flipEnabled();
        updateData(position);
    }

    @Override
    public double getGrossIncome() {
        return grossIncome;
    }

    @Override
    public double getDeductions() {
        return deductions;
    }

    @Override
    public double getTaxableIncome() {
        return taxableIncome;
    }

    @Override
    public double getNetIncome() {
        return netIncome;
    }
}
