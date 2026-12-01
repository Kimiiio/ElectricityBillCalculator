package com.example.electricitybillcalculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "total_charges REAL, " +
                "rebate REAL, " +
                "final_cost REAL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Insert Bill
    public boolean insertBill(String month, int units,
                              double totalCharges, double rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        long result = db.insert(TABLE_NAME, null, values);

        return result != -1;
    }

    // View All Bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME,
                null
        );
    }

    // Search Bill by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Update Bill
    public boolean updateBill(int id, String month, int units,
                              double totalCharges, double rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        return db.update(
                TABLE_NAME,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // Delete Bill
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_NAME,
                "id = ?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
}
