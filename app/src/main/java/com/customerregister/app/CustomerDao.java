package com.customerregister.app;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert
    void insert(Customer customer);

    @Update
    void update(Customer customer);

    @Delete
    void delete(Customer customer);

    @Query("SELECT * FROM customers ORDER BY name ASC")
    LiveData<List<Customer>> getAllCustomers();

    // Search by name, GST ID or location
    @Query("SELECT * FROM customers WHERE name LIKE :query OR gstId LIKE :query OR location LIKE :query ORDER BY name ASC")
    LiveData<List<Customer>> search(String query);

    // Filter EXACTLY by first letter only
    @Query("SELECT * FROM customers WHERE UPPER(SUBSTR(name,1,1)) = UPPER(:letter) ORDER BY name ASC")
    LiveData<List<Customer>> filterByLetter(String letter);
}
