package com.customerregister.app;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

public class CustomerViewModel extends AndroidViewModel {

    private static final int MODE_ALL    = 0;
    private static final int MODE_SEARCH = 1;
    private static final int MODE_LETTER = 2;

    private final CustomerRepository repository;

    private final MutableLiveData<String> searchQuery  = new MutableLiveData<>("");
    private final MutableLiveData<String> letterFilter = new MutableLiveData<>("");
    private final MutableLiveData<Integer> mode        = new MutableLiveData<>(MODE_ALL);

    // Each source separately
    private final LiveData<List<Customer>> allCustomers;
    private LiveData<List<Customer>> searchSource  = null;
    private LiveData<List<Customer>> letterSource  = null;

    private final MediatorLiveData<List<Customer>> customers = new MediatorLiveData<>();

    public CustomerViewModel(Application application) {
        super(application);
        repository   = new CustomerRepository(application);
        allCustomers = repository.getAllCustomers();

        // Start with all customers
        customers.addSource(allCustomers, customers::setValue);
    }

    public LiveData<List<Customer>> getCustomers() {
        return customers;
    }

    public void insert(Customer customer)  { repository.insert(customer); }
    public void update(Customer customer)  { repository.update(customer); }
    public void delete(Customer customer)  { repository.delete(customer); }

    public void search(String query) {
        if (query == null || query.isEmpty()) {
            clearFilters();
            return;
        }
        // Remove previous sources
        if (searchSource != null) customers.removeSource(searchSource);
        if (letterSource != null) customers.removeSource(letterSource);
        customers.removeSource(allCustomers);

        searchSource = repository.search(query);
        customers.addSource(searchSource, customers::setValue);
        mode.setValue(MODE_SEARCH);
    }

    public void filterByLetter(String letter) {
        if (letter == null || letter.isEmpty()) {
            clearFilters();
            return;
        }
        // Remove previous sources
        if (searchSource != null) customers.removeSource(searchSource);
        if (letterSource != null) customers.removeSource(letterSource);
        customers.removeSource(allCustomers);

        letterSource = repository.filterByLetter(letter);
        customers.addSource(letterSource, customers::setValue);
        mode.setValue(MODE_LETTER);
    }

    public void clearFilters() {
        if (searchSource != null) customers.removeSource(searchSource);
        if (letterSource != null) customers.removeSource(letterSource);
        customers.removeSource(allCustomers);

        customers.addSource(allCustomers, customers::setValue);
        mode.setValue(MODE_ALL);
    }
}
