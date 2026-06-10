package com.customerregister.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class Customer {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String gstId;
    public String location;

    public Customer(String name, String gstId, String location) {
        this.name = name;
        this.gstId = gstId;
        this.location = location;
    }
}
