package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits, editRebate;
    TextView textTotalCharges, textFinalCost;

    Button btnCalculate, btnSave, btnHistory, btnAbout;

    DatabaseHelper databaseHelper;

    double totalCharges = 0;
    double finalCost = 0;
    double rebate = 0;

    int units = 0;

    boolean calculationDone = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        editRebate = findViewById(R.id.editRebate);

        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        databaseHelper = new DatabaseHelper(this);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Calculate Bill
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Save Bill
        btnSave.setOnClickListener(v -> saveBill());

        // View Bill History
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    BillHistoryActivity.class
            );

            startActivity(intent);
        });

        // About Page
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }

    private void calculateBill() {

        String unitsInput = editUnits.getText().toString().trim();
        String rebateInput = editRebate.getText().toString().trim();

        calculationDone = false;

        if (unitsInput.isEmpty() || rebateInput.isEmpty()) {
            Toast.makeText(this,
                    "Please enter all information",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            units = Integer.parseInt(unitsInput);
            rebate = Double.parseDouble(rebateInput);

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Please enter valid numbers",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000");
            return;
        }

        if (rebate < 0 || rebate > 5) {
            editRebate.setError("Rebate must be between 0 and 5");
            return;
        }

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        finalCost = totalCharges - (totalCharges * rebate / 100);

        textTotalCharges.setText(String.format(
                Locale.getDefault(),
                "Total Charges: RM %.2f",
                totalCharges
        ));

        textFinalCost.setText(String.format(
                Locale.getDefault(),
                "Final Cost: RM %.2f",
                finalCost
        ));

        calculationDone = true;
    }

    private void saveBill() {

        if (!calculationDone) {
            Toast.makeText(this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();

        boolean inserted = databaseHelper.insertBill(
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (inserted) {

            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();

            calculationDone = false;

        } else {

            Toast.makeText(this,
                    "Failed to save bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
