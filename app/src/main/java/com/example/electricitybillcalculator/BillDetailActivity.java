package com.example.electricitybillcalculator;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    TextView detailMonth, detailUnits;
    TextView detailTotal, detailRebate, detailFinal;

    Button btnEdit, btnDelete, btnBackToHistory;

    DatabaseHelper databaseHelper;

    int billId;

    String currentMonth;
    int currentUnits;
    double currentTotal;
    double currentRebate;
    double currentFinal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotal = findViewById(R.id.detailTotal);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinal = findViewById(R.id.detailFinal);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBackToHistory = findViewById(R.id.btnBackToHistory);

        databaseHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        displayBillDetails();

        btnEdit.setOnClickListener(v -> editBill());

        btnDelete.setOnClickListener(v -> deleteBill());

        btnBackToHistory.setOnClickListener(v -> {
            finish();
        });
    }

    private void displayBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            currentMonth = cursor.getString(1);
            currentUnits = cursor.getInt(2);
            currentTotal = cursor.getDouble(3);
            currentRebate = cursor.getDouble(4);
            currentFinal = cursor.getDouble(5);

            detailMonth.setText("Month: " + currentMonth);

            detailUnits.setText(
                    "Electricity Units: " + currentUnits + " kWh"
            );

            detailTotal.setText(String.format(
                    Locale.getDefault(),
                    "Total Charges: RM %.2f",
                    currentTotal
            ));

            detailRebate.setText(String.format(
                    Locale.getDefault(),
                    "Rebate: %.1f%%",
                    currentRebate
            ));

            detailFinal.setText(String.format(
                    Locale.getDefault(),
                    "Final Cost: RM %.2f",
                    currentFinal
            ));

        } else {

            Toast.makeText(this,
                    "Bill record not found",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
    }

    private void editBill() {

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        Spinner monthSpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        monthSpinner.setAdapter(adapter);

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(currentMonth)) {
                monthSpinner.setSelection(i);
                break;
            }
        }

        EditText unitsInput = new EditText(this);
        unitsInput.setHint("Electricity Units (1 - 1000)");
        unitsInput.setInputType(2);
        unitsInput.setText(String.valueOf(currentUnits));

        EditText rebateInput = new EditText(this);
        rebateInput.setHint("Rebate (0 - 5)");
        rebateInput.setInputType(8194);
        rebateInput.setText(String.valueOf(currentRebate));

        layout.addView(monthSpinner);
        layout.addView(unitsInput);
        layout.addView(rebateInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit Bill")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    try {

                        int units = Integer.parseInt(
                                unitsInput.getText().toString()
                        );

                        double rebate = Double.parseDouble(
                                rebateInput.getText().toString()
                        );

                        if (units < 1 || units > 1000 ||
                                rebate < 0 || rebate > 5) {

                            Toast.makeText(this,
                                    "Invalid units or rebate",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        double total = calculateCharges(units);

                        double finalCost = total -
                                (total * rebate / 100);

                        boolean updated = databaseHelper.updateBill(
                                billId,
                                monthSpinner.getSelectedItem().toString(),
                                units,
                                total,
                                rebate,
                                finalCost
                        );

                        if (updated) {

                            Toast.makeText(this,
                                    "Bill updated successfully!",
                                    Toast.LENGTH_SHORT).show();

                            displayBillDetails();

                        } else {

                            Toast.makeText(this,
                                    "Update failed",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {

                        Toast.makeText(this,
                                "Please enter valid numbers",
                                Toast.LENGTH_SHORT).show();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateCharges(int units) {

        if (units <= 200) {
            return units * 0.218;

        } else if (units <= 300) {
            return (200 * 0.218) +
                    ((units - 200) * 0.334);

        } else if (units <= 600) {
            return (200 * 0.218) +
                    (100 * 0.334) +
                    ((units - 300) * 0.516);

        } else {
            return (200 * 0.218) +
                    (100 * 0.334) +
                    (300 * 0.516) +
                    ((units - 600) * 0.546);
        }
    }

    private void deleteBill() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteBill(billId);

                    if (deleted) {

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Delete failed",
                                Toast.LENGTH_SHORT).show();
                    }

                })
                .setNegativeButton("No", null)
                .show();
    }
}
