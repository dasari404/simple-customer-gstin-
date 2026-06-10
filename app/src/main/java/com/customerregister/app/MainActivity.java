package com.customerregister.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private CustomerViewModel viewModel;
    private CustomerAdapter adapter;

    private static final String[] ALPHABET = {
        "ALL","A","B","C","D","E","F","G","H","I","J","K","L","M",
        "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(CustomerViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupAlphabetFilter();
        setupFab();
        observeCustomers();
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        adapter = new CustomerAdapter();
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter.setListener(new CustomerAdapter.OnCustomerClickListener() {
            @Override
            public void onEdit(Customer customer) {
                showAddEditDialog(customer);
            }

            @Override
            public void onDelete(Customer customer) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Customer")
                        .setMessage("Delete " + customer.name + "?")
                        .setPositiveButton("Delete", (d, w) -> viewModel.delete(customer))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    private void setupSearch() {
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (!query.isEmpty()) {
                    highlightChip("ALL");
                    viewModel.search(query);
                } else {
                    viewModel.clearFilters();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupAlphabetFilter() {
        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        chipGroup.removeAllViews();

        for (String letter : ALPHABET) {
            Chip chip = new Chip(this);
            chip.setText(letter);
            chip.setCheckable(true);
            chip.setChecked(letter.equals("ALL"));
            chip.setTag(letter);
            chip.setOnClickListener(v -> {
                ((EditText) findViewById(R.id.etSearch)).setText("");
                if (letter.equals("ALL")) {
                    viewModel.clearFilters();
                } else {
                    viewModel.filterByLetter(letter);
                }
                highlightChip(letter);
            });
            chipGroup.addView(chip);
        }
    }

    private void highlightChip(String letter) {
        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            chip.setChecked(letter.equals(chip.getTag()));
        }
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void observeCustomers() {
        View tvEmpty = findViewById(R.id.tvEmpty);
        viewModel.getCustomers().observe(this, customers -> {
            adapter.submitList(customers);
            tvEmpty.setVisibility(customers == null || customers.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showAddEditDialog(Customer existing) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_customer, null);
        EditText etName     = dialogView.findViewById(R.id.etName);
        EditText etGstId    = dialogView.findViewById(R.id.etGstId);
        EditText etLocation = dialogView.findViewById(R.id.etLocation);

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.name);
            etGstId.setText(existing.gstId);
            etLocation.setText(existing.location);
        }

        new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Customer" : "Add Customer")
                .setView(dialogView)
                .setPositiveButton(isEdit ? "Save" : "Add", (dialog, which) -> {
                    String name     = etName.getText().toString().trim();
                    String gstId    = etGstId.getText().toString().trim().toUpperCase();
                    String location = etLocation.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (gstId.isEmpty()) {
                        Toast.makeText(this, "GST ID is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (location.isEmpty()) {
                        Toast.makeText(this, "Location is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isEdit) {
                        existing.name     = name;
                        existing.gstId    = gstId;
                        existing.location = location;
                        viewModel.update(existing);
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                    } else {
                        viewModel.insert(new Customer(name, gstId, location));
                        Toast.makeText(this, "Customer added", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
