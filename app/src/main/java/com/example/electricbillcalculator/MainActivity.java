package com.example.electricbillcalculator;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private Spinner monthSpinner;
    private EditText unitEditText;
    private SeekBar rebateSeekBar;
    private TextView rebateTextView;
    private TextView totalChargesTextView;
    private TextView finalCostTextView;
    private Button calculateButton;
    private Button saveButton;
    private Button viewListButton;
    private Button aboutButton;

    private DatabaseHelper databaseHelper;

    private double totalCharges = 0.0;
    private double finalCost = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTitle("Electricity Bill Estimator");

        if (getActionBar() != null) {
            getActionBar().setBackgroundDrawable(
                    new ColorDrawable(getResources().getColor(R.color.primary, getTheme()))
            );
        }

        databaseHelper = new DatabaseHelper(this);

        monthSpinner = findViewById(R.id.monthSpinner);
        unitEditText = findViewById(R.id.unitEditText);
        rebateSeekBar = findViewById(R.id.rebateSeekBar);
        rebateTextView = findViewById(R.id.rebateTextView);
        totalChargesTextView = findViewById(R.id.totalChargesTextView);
        finalCostTextView = findViewById(R.id.finalCostTextView);
        calculateButton = findViewById(R.id.calculateButton);
        saveButton = findViewById(R.id.saveButton);
        viewListButton = findViewById(R.id.viewListButton);
        aboutButton = findViewById(R.id.aboutButton);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_spinner_item
        );

        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(monthAdapter);

        rebateSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateTextView.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBill();
            }
        });

        viewListButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, BillListActivity.class);
                startActivity(intent);
            }
        });

        aboutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private boolean validateInput() {
        String unitText = unitEditText.getText().toString().trim();

        if (unitText.isEmpty()) {
            unitEditText.setError("Please enter electricity unit used.");
            unitEditText.requestFocus();
            return false;
        }

        int unit;

        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            unitEditText.setError("Please enter a valid number.");
            unitEditText.requestFocus();
            return false;
        }

        if (unit < 1 || unit > 1000) {
            unitEditText.setError("Unit must be between 1 and 1000 kWh.");
            unitEditText.requestFocus();
            return false;
        }

        return true;
    }

    private boolean calculateBill() {
        if (!validateInput()) {
            return false;
        }

        int unit = Integer.parseInt(unitEditText.getText().toString().trim());
        int rebate = rebateSeekBar.getProgress();

        totalCharges = BillCalculator.calculateTotalCharges(unit);
        finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        totalChargesTextView.setText(String.format(Locale.getDefault(), "Total Charges: RM %.2f", totalCharges));
        finalCostTextView.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", finalCost));

        Toast.makeText(this, "Calculation completed.", Toast.LENGTH_SHORT).show();

        return true;
    }

    private void saveBill() {
        if (!calculateBill()) {
            return;
        }

        String month = monthSpinner.getSelectedItem().toString();
        int unit = Integer.parseInt(unitEditText.getText().toString().trim());
        int rebate = rebateSeekBar.getProgress();

        boolean inserted = databaseHelper.insertBill(month, unit, rebate, totalCharges, finalCost);

        if (inserted) {
            Toast.makeText(this, "Bill saved successfully.", Toast.LENGTH_SHORT).show();

            unitEditText.setText("");
            rebateSeekBar.setProgress(0);
            totalChargesTextView.setText("Total Charges: RM 0.00");
            finalCostTextView.setText("Final Cost After Rebate: RM 0.00");
        } else {
            Toast.makeText(this, "Failed to save bill.", Toast.LENGTH_SHORT).show();
        }
    }
}