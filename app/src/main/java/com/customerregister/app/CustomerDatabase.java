package com.customerregister.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Customer.class}, version = 2, exportSchema = false)
public abstract class CustomerDatabase extends RoomDatabase {

    private static volatile CustomerDatabase instance;

    public abstract CustomerDao customerDao();

    // Migration from v1 (no location) to v2 (with location)
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE customers ADD COLUMN location TEXT NOT NULL DEFAULT ''");
        }
    };

    public static CustomerDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (CustomerDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            CustomerDatabase.class,
                            "customer_database"
                    )
                    .addMigrations(MIGRATION_1_2)
                    .build();
                }
            }
        }
        return instance;
    }
}
