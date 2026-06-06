package com.example.electricbillcalculator;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class BillListActivity extends Activity {

    private ListView billListView;
    private TextView emptyTextView;
    private DatabaseHelper databaseHelper;

    private ArrayList<String> billDisplayList;
    private ArrayList<Integer> billIdList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        setTitle("Saved Bills");

        if (getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
            getActionBar().setBackgroundDrawable(
                    new ColorDrawable(getResources().getColor(R.color.primary, getTheme()))
            );
        }

        billListView = findViewById(R.id.billListView);
        emptyTextView = findViewById(R.id.emptyTextView);
        billListView.setEmptyView(emptyTextView);

        databaseHelper = new DatabaseHelper(this);

        billListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                int billId = billIdList.get(position);

                Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
                intent.putExtra("bill_id", billId);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billDisplayList = new ArrayList<>();
        billIdList = new ArrayList<>();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTH));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FINAL_COST));

                billIdList.add(id);
                billDisplayList.add(String.format(Locale.getDefault(), "%s - RM %.2f", month, finalCost));
            }
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billDisplayList
        );

        billListView.setAdapter(adapter);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}