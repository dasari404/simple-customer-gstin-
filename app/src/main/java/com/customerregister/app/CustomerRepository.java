package com.customerregister.app;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomerRepository {

    private final CustomerDao dao;
    private final ExecutorService executor;

    public CustomerRepository(Application application) {
        CustomerDatabase db = CustomerDatabase.getInstance(application);
        dao = db.customerDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Customer customer) {
        executor.execute(() -> dao.insert(customer));
    }

    public void update(Customer customer) {
        executor.execute(() -> dao.update(customer));
    }

    public void delete(Customer customer) {
        executor.execute(() -> dao.delete(customer));
    }

    public LiveData<List<Customer>> getAllCustomers() {
        return dao.getAllCustomers();
    }

    public LiveData<List<Customer>> search(String query) {
        return dao.search("%" + query + "%");
    }

    public LiveData<List<Customer>> filterByLetter(String letter) {
        return dao.filterByLetter(letter);
    }
}
