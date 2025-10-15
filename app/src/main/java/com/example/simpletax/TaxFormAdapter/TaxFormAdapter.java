package com.example.simpletax.TaxFormAdapter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.AsyncListDiffer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simpletax.R;
import com.example.simpletax.domain.IncomeForm;
import com.example.simpletax.domain.DeductibleForm;
import com.example.simpletax.domain.TaxForm;

import java.util.List;

public class TaxFormAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int INCOME_VIEW = 0;
    private static final int DEDUCTIBLE_VIEW = 1;

    private final AsyncListDiffer<TaxForm> taxFormDiffer = new AsyncListDiffer(this, DIFF_CALLBACK);

    public interface TaxFormAdapterListener {
        void onTaxFormClick(int position);
    }

    private final TaxFormAdapterListener listener;

    public TaxFormAdapter(TaxFormAdapterListener listener) {
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        TaxForm taxForm = taxFormDiffer.getCurrentList().get(position);
        if (taxForm instanceof IncomeForm) {
            return INCOME_VIEW;
        } else if (taxForm instanceof DeductibleForm) {
            return DEDUCTIBLE_VIEW;
        }
        return -1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch(viewType) {
            case INCOME_VIEW:
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.card_income_form, parent, false);
                return new IncomeViewHolder(view, listener);
            case DEDUCTIBLE_VIEW:
                view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.card_deductible_form, parent, false);
                return new DeductibleViewHolder(view, listener);
            default:
                throw new IllegalArgumentException("Invalid view type");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TaxForm taxForm = taxFormDiffer.getCurrentList().get(position);
        if (holder instanceof IncomeViewHolder) {
            ((IncomeViewHolder) holder).bind((IncomeForm) taxForm);
        } else if (holder instanceof DeductibleViewHolder) {
            ((DeductibleViewHolder) holder).bind((DeductibleForm) taxForm);
        } else {
            throw new IllegalArgumentException("Invalid view holder type");
        }
    }

    @Override
    public int getItemCount() {
        return taxFormDiffer.getCurrentList().size();
    }

    @Override
    public long getItemId(int position) {
        return taxFormDiffer.getCurrentList().get(position).hashCode();
    }

    /* * * * * * * * * * * * * * * * * * * * * * */

    public void submitList(List<TaxForm> taxForms) {
        taxFormDiffer.submitList(taxForms);
    }

    public static final DiffUtil.ItemCallback<TaxForm> DIFF_CALLBACK
            = new DiffUtil.ItemCallback<TaxForm>() {

        @Override
        public boolean areItemsTheSame(@NonNull TaxForm oldItem, @NonNull TaxForm newItem) {

//            if(!oldItem.getClass().equals(newItem.getClass())) {
//                return false;
//            }

            return
                oldItem.getCreatedAt() == newItem.getCreatedAt() &&
                oldItem.getName().equals(newItem.getName());
        }

        @Override
        public boolean areContentsTheSame(@NonNull TaxForm oldItem, @NonNull TaxForm newItem) {

//            if(!oldItem.getClass().equals(newItem.getClass())) {
//                return false;
//            }

            return oldItem.equals(newItem);
        }
    };
}
