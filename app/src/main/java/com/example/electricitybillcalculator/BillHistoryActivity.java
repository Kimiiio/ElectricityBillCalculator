package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class BillHistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackToMain;
    DatabaseHelper databaseHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        listViewBills = findViewById(R.id.listViewBills);
        btnBackToMain = findViewById(R.id.btnBackToMain);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        displayBills();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    BillHistoryActivity.this,
                    BillDetailActivity.class
            );

            intent.putExtra("BILL_ID", selectedBillId);

            startActivity(intent);
        });

        btnBackToMain.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BillHistoryActivity.this,
                    MainActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void displayBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor.getCount() == 0) {

            Toast.makeText(this,
                    "No saved bills found",
                    Toast.LENGTH_SHORT).show();

        } else {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                billIds.add(id);

                String bill = String.format(
                        Locale.getDefault(),
                        "%s\nFinal Cost: RM %.2f",
                        month,
                        finalCost
                );

                billList.add(bill);
            }
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
    }
}
