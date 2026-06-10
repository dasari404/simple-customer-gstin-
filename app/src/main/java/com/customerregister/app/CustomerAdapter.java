package com.customerregister.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class CustomerAdapter extends ListAdapter<Customer, CustomerAdapter.CustomerViewHolder> {

    public interface OnCustomerClickListener {
        void onEdit(Customer customer);
        void onDelete(Customer customer);
    }

    private OnCustomerClickListener listener;

    public CustomerAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setListener(OnCustomerClickListener listener) {
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Customer> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Customer>() {
                @Override
                public boolean areItemsTheSame(@NonNull Customer a, @NonNull Customer b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Customer a, @NonNull Customer b) {
                    return a.name.equals(b.name)
                            && a.gstId.equals(b.gstId)
                            && a.location.equals(b.location);
                }
            };

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        Customer customer = getItem(position);
        holder.bind(customer, listener);
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvGstValue, tvLocationValue, tvInitial;
        ImageButton btnEdit, btnDelete;

        CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName          = itemView.findViewById(R.id.tvName);
            tvGstValue      = itemView.findViewById(R.id.tvGstValue);
            tvLocationValue = itemView.findViewById(R.id.tvLocationValue);
            tvInitial       = itemView.findViewById(R.id.tvInitial);
            btnEdit         = itemView.findViewById(R.id.btnEdit);
            btnDelete       = itemView.findViewById(R.id.btnDelete);
        }

        void bind(Customer customer, OnCustomerClickListener listener) {
            tvName.setText(customer.name);
            tvGstValue.setText(customer.gstId);
            tvLocationValue.setText(customer.location != null ? customer.location : "-");
            tvInitial.setText(customer.name.isEmpty() ? "?"
                    : String.valueOf(customer.name.charAt(0)).toUpperCase());

            if (listener != null) {
                btnEdit.setOnClickListener(v -> listener.onEdit(customer));
                btnDelete.setOnClickListener(v -> listener.onDelete(customer));
            }
        }
    }
}
