package com.ecom.squarecomputers;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.view.View;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ViewAllBills extends AppCompatActivity {

    private LinearLayout billContainer;
    private DatabaseReference billRef;
    private StorageReference storageRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_bills);

        billContainer = findViewById(R.id.tableLayout);

        // Initialize Firebase database reference
        billRef = FirebaseDatabase.getInstance().getReference("bill");

        // Initialize Firebase storage reference
        storageRef = FirebaseStorage.getInstance().getReference("bills");

        // Fetch bills from Firebase
        billRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                billContainer.removeAllViews();  // Clear any previous rows to avoid duplicates

                // Loop through all bill entries in the Firebase database
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String invoiceNumber = snapshot.getKey();  // Invoice number (used as key)
                    String customerName = snapshot.child("customerName").getValue(String.class);
                    String dateOfPurchase = snapshot.child("dateOfPurchase").getValue(String.class);

                    // Add a new row for each bill
                    addBillEntry(customerName, dateOfPurchase, invoiceNumber);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching data: " + databaseError.getMessage());
            }
        });
    }

    // Method to add a row with customer name, date, View button, and Delete button
    private void addBillEntry(String customerName, String dateOfPurchase, String invoiceNumber) {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.VERTICAL);
        rowLayout.setPadding(16, 16, 16, 16);

        // Customer Name
        TextView customerText = new TextView(this);
        customerText.setText("Customer: " + customerName);
        customerText.setPadding(8, 8, 8, 8);
        customerText.setTextSize(16);
        rowLayout.addView(customerText);

        // Date of Purchase
        TextView dateText = new TextView(this);
        dateText.setText("Date: " + dateOfPurchase);
        dateText.setPadding(8, 8, 8, 8);
        dateText.setTextSize(16);
        rowLayout.addView(dateText);

        // View and Delete Buttons Row
        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setPadding(8, 8, 8, 8);

        // View Button
        Button viewButton = new Button(this);
        viewButton.setText("View");
        viewButton.setPadding(16, 8, 16, 8);
        viewButton.setOnClickListener(v -> {
            // Open BillDetailsActivity and pass the invoice number
            Intent intent = new Intent(ViewAllBills.this, BillDetailsActivity.class);
            intent.putExtra("invoiceNumber", invoiceNumber);
            startActivity(intent);
        });
        buttonRow.addView(viewButton);

        // Delete Button
        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setPadding(16, 8, 16, 8);
        deleteButton.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(ViewAllBills.this)
                    .setTitle("Delete Confirmation")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Delete the bill from the real-time database
                        billRef.child(invoiceNumber).removeValue().addOnSuccessListener(aVoid -> {
                            // Delete the corresponding bill from storage
                            storageRef.child(invoiceNumber).listAll().addOnSuccessListener(listResult -> {
                                for (StorageReference item : listResult.getItems()) {
                                    item.delete().addOnSuccessListener(aVoid1 -> {
                                        Toast.makeText(ViewAllBills.this, "Bill deleted successfully", Toast.LENGTH_SHORT).show();
                                    }).addOnFailureListener(e -> {
                                        Log.e("Firebase", "Error deleting file: " + e.getMessage());
                                    });
                                }
                            }).addOnFailureListener(e -> {
                                Log.e("Firebase", "Error deleting files from storage: " + e.getMessage());
                            });
                        }).addOnFailureListener(e -> {
                            Log.e("Firebase", "Error deleting data: " + e.getMessage());
                        });
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .create()
                    .show();
        });
        buttonRow.addView(deleteButton);

        rowLayout.addView(buttonRow);

        // Add the row layout to the container
        billContainer.addView(rowLayout);

        // Add a horizontal red line after each row
        View redLine = new View(this);
        redLine.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2 // Height of the line
        ));
        redLine.setBackgroundColor(Color.RED);
        billContainer.addView(redLine);
    }
}
