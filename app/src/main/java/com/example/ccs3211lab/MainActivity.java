package com.example.ccs3211lab;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private final String[] itemNames = {
            "Select Item", "Bread", "Milk", "Sugar", "Rice", "Cooking Oil"
    };

    private final double[] itemPrices = {
            0.00, 70.00, 80.00, 150.00, 220.00, 300.00
    };

    private final ArrayList<String> receiptItems = new ArrayList<>();
    private final ArrayList<Integer> receiptQuantities = new ArrayList<>();
    private final ArrayList<Double> receiptUnitPrices = new ArrayList<>();
    private final ArrayList<Double> receiptTotals = new ArrayList<>();

    private LinearLayout itemContainer;
    private TextView grandTotalText;
    private double grandTotal = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        itemContainer = findViewById(R.id.itemContainer);
        grandTotalText = findViewById(R.id.grandTotalText);

        Button addItemButton = findViewById(R.id.addItemButton);
        Button calculateButton = findViewById(R.id.calculateButton);
        Button receiptButton = findViewById(R.id.receiptButton);

        addItemRow();

        addItemButton.setOnClickListener(v -> {
            if (itemContainer.getChildCount() < 5) {
                addItemRow();
            } else {
                Toast.makeText(this, "Maximum of 5 items allowed.", Toast.LENGTH_SHORT).show();
            }
        });

        calculateButton.setOnClickListener(v -> calculateTotal());

        receiptButton.setOnClickListener(v -> {
            if (calculateTotal()) {
                openReceipt();
            }
        });
    }

    private void addItemRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                itemNames
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.BLACK);
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.BLACK);
                    view.setBackgroundColor(Color.WHITE);
                }
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        EditText quantity = new EditText(this);
        quantity.setHint("Qty");
        quantity.setTextColor(Color.BLACK);
        quantity.setHintTextColor(Color.GRAY);
        quantity.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantity.setText("1");

        TextView price = new TextView(this);
        price.setText(" KSh 0.00");
        price.setTextColor(Color.BLACK);
        price.setTextSize(15);
        price.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams spinnerParams =
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.2f);
        LinearLayout.LayoutParams qtyParams =
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f);
        LinearLayout.LayoutParams priceParams =
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f);

        row.addView(spinner, spinnerParams);
        row.addView(quantity, qtyParams);
        row.addView(price, priceParams);
        itemContainer.addView(row);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                price.setText(String.format(Locale.getDefault(), " KSh %.2f", itemPrices[position]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                price.setText(" KSh 0.00");
            }
        });
    }

    private boolean calculateTotal() {
        receiptItems.clear();
        receiptQuantities.clear();
        receiptUnitPrices.clear();
        receiptTotals.clear();
        grandTotal = 0.0;

        for (int i = 0; i < itemContainer.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) itemContainer.getChildAt(i);
            Spinner spinner = (Spinner) row.getChildAt(0);
            EditText quantityField = (EditText) row.getChildAt(1);

            int position = spinner.getSelectedItemPosition();
            if (position == 0) {
                continue;
            }

            String quantityText = quantityField.getText().toString().trim();
            if (quantityText.isEmpty()) {
                Toast.makeText(this, "Enter a quantity for " + itemNames[position], Toast.LENGTH_SHORT).show();
                return false;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid quantity for " + itemNames[position], Toast.LENGTH_SHORT).show();
                return false;
            }

            if (quantity <= 0) {
                Toast.makeText(this, "Quantity must be greater than zero.", Toast.LENGTH_SHORT).show();
                return false;
            }

            double unitPrice = itemPrices[position];
            double total = unitPrice * quantity;

            receiptItems.add(itemNames[position]);
            receiptQuantities.add(quantity);
            receiptUnitPrices.add(unitPrice);
            receiptTotals.add(total);

            grandTotal += total;
        }

        if (receiptItems.isEmpty()) {
            Toast.makeText(this, "Please select at least one item.", Toast.LENGTH_SHORT).show();
            return false;
        }

        grandTotalText.setText(String.format(Locale.getDefault(),
                "GRAND TOTAL: KSh %.2f", grandTotal));

        return true;
    }

    private void openReceipt() {
        Intent intent = new Intent(MainActivity.this, ReceiptActivity.class);

        intent.putStringArrayListExtra("items", receiptItems);
        intent.putIntegerArrayListExtra("quantities", receiptQuantities);

        ArrayList<String> prices = new ArrayList<>();
        ArrayList<String> totals = new ArrayList<>();

        for (double price : receiptUnitPrices) {
            prices.add(String.format(Locale.getDefault(), "%.2f", price));
        }

        for (double total : receiptTotals) {
            totals.add(String.format(Locale.getDefault(), "%.2f", total));
        }

        intent.putStringArrayListExtra("prices", prices);
        intent.putStringArrayListExtra("totals", totals);
        intent.putExtra("grandTotal",
                String.format(Locale.getDefault(), "%.2f", grandTotal));

        startActivity(intent);
    }
}
