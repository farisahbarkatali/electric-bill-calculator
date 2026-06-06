package com.example.electricbillcalculator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.util.Locale;

public class BillDetailActivity extends Activity {

    private Spinner detailMonthSpinner;
    private EditText detailUnitEditText;
    private SeekBar detailRebateSeekBar;
    private TextView detailRebateTextView;
    private TextView detailTotalChargesTextView;
    private TextView detailFinalCostTextView;
    private Button updateButton;
    private Button deleteButton;

    private DatabaseHelper databaseHelper;
    private int billId;

    private double totalCharges;
    private double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        setTitle("Bill Detail");

        if (getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
            getActionBar().setBackgroundDrawable(
                    new ColorDrawable(getResources().getColor(R.color.primary, getTheme()))
            );
        }

        databaseHelper = new DatabaseHelper(this);

        detailMonthSpinner = findViewById(R.id.detailMonthSpinner);
        detailUnitEditText = findViewById(R.id.detailUnitEditText);
        detailRebateSeekBar = findViewById(R.id.detailRebateSeekBar);
        detailRebateTextView = findViewById(R.id.detailRebateTextView);
        detailTotalChargesTextView = findViewById(R.id.detailTotalChargesTextView);
        detailFinalCostTextView = findViewById(R.id.detailFinalCostTextView);
        updateButton = findViewById(R.id.updateButton);
        deleteButton = findViewById(R.id.deleteButton);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_spinner_item
        );

        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        detailMonthSpinner.setAdapter(monthAdapter);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill data not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        detailRebateSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                detailRebateTextView.setText("Rebate: " + progress + "%");
                calculatePreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateBill();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete();
            }
        });
    }

    private void loadBillDetails() {
        Bill bill = databaseHelper.getBillById(billId);

        if (bill == null) {
            Toast.makeText(this, "Bill data not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String[] months = getResources().getStringArray(R.array.months_array);
        int monthPosition = Arrays.asList(months).indexOf(bill.getMonth());

        if (monthPosition >= 0) {
            detailMonthSpinner.setSelection(monthPosition);
        }

        detailUnitEditText.setText(String.valueOf(bill.getUnit()));
        detailRebateSeekBar.setProgress(bill.getRebate());
        detailRebateTextView.setText("Rebate: " + bill.getRebate() + "%");

        totalCharges = bill.getTotalCharges();
        finalCost = bill.getFinalCost();

        detailTotalChargesTextView.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        detailFinalCostTextView.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));
    }

    private boolean validateInput() {
        String unitText = detailUnitEditText.getText().toString().trim();

        if (unitText.isEmpty()) {
            detailUnitEditText.setError("Please enter electricity unit used.");
            detailUnitEditText.requestFocus();
            return false;
        }

        int unit;

        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            detailUnitEditText.setError("Please enter a valid number.");
            detailUnitEditText.requestFocus();
            return false;
        }

        if (unit < 1 || unit > 1000) {
            detailUnitEditText.setError("Unit must be between 1 and 1000 kWh.");
            detailUnitEditText.requestFocus();
            return false;
        }

        return true;
    }

    private boolean calculatePreview() {
        if (!validateInput()) {
            return false;
        }

        int unit = Integer.parseInt(detailUnitEditText.getText().toString().trim());
        int rebate = detailRebateSeekBar.getProgress();

        totalCharges = BillCalculator.calculateTotalCharges(unit);
        finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        detailTotalChargesTextView.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        detailFinalCostTextView.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));

        return true;
    }

    private void updateBill() {
        if (!calculatePreview()) {
            return;
        }

        String month = detailMonthSpinner.getSelectedItem().toString();
        int unit = Integer.parseInt(detailUnitEditText.getText().toString().trim());
        int rebate = detailRebateSeekBar.getProgress();

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                unit,
                rebate,
                totalCharges,
                finalCost
        );

        if (updated) {
            Toast.makeText(this, "Bill updated successfully.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update bill.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Bill");
        builder.setMessage("Are you sure you want to delete this bill?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                deleteBill();
            }
        });

        builder.setNegativeButton("No", null);
        builder.show();
    }

    private void deleteBill() {
        boolean deleted = databaseHelper.deleteBill(billId);

        if (deleted) {
            Toast.makeText(this, "Bill deleted successfully.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete bill.", Toast.LENGTH_SHORT).show();
        }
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