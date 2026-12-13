package com.example.ccs3211lab;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class ReceiptActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        TextView receiptText = findViewById(R.id.receiptText);
        TextView grandTotalText = findViewById(R.id.receiptGrandTotal);
        Button backButton = findViewById(R.id.backButton);

        ArrayList<String> items = getIntent().getStringArrayListExtra("items");
        ArrayList<Integer> quantities = getIntent().getIntegerArrayListExtra("quantities");
        ArrayList<String> prices = getIntent().getStringArrayListExtra("prices");
        ArrayList<String> totals = getIntent().getStringArrayListExtra("totals");
        String grandTotal = getIntent().getStringExtra("grandTotal");

        StringBuilder receipt = new StringBuilder();
        receipt.append(String.format(Locale.getDefault(),
                "%-14s %-4s %-10s %-10s\n",
                "ITEM", "QTY", "UNIT", "TOTAL"));
        receipt.append("-------------------------------------------\n");

        if (items != null && quantities != null && prices != null && totals != null) {
            for (int i = 0; i < items.size(); i++) {
                receipt.append(String.format(Locale.getDefault(),
                        "%-14s %-4d %-10s %-10s\n",
                        items.get(i),
                        quantities.get(i),
                        "KSh " + prices.get(i),
                        "KSh " + totals.get(i)));
            }
        }

        receiptText.setText(receipt.toString());
        receiptText.setTextColor(Color.BLACK);

        if (grandTotal == null) {
            grandTotal = "0.00";
        }
        grandTotalText.setText("GRAND TOTAL: KSh " + grandTotal);
        grandTotalText.setTextColor(Color.BLACK);

        backButton.setOnClickListener(v -> finish());
    }
}
