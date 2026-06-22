package com.ecom.squarecomputers;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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

public class BillDetailsActivity extends AppCompatActivity {

    private TextView customerNameTextView, dateOfPurchaseTextView, itemDetailsTextView, totalAmountTextView, invoiceNumberTextView, phoneNumberTextView;
    private Button downloadBillButton, backButton;
    private String invoiceNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        customerNameTextView = findViewById(R.id.customerNameTextView);
        dateOfPurchaseTextView = findViewById(R.id.dateOfPurchaseTextView);
        itemDetailsTextView = findViewById(R.id.itemDetailsTextView);
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        invoiceNumberTextView = findViewById(R.id.invoiceNumberTextView);
        phoneNumberTextView = findViewById(R.id.phoneNumberTextView);
        downloadBillButton = findViewById(R.id.downloadBillButton);
        backButton = findViewById(R.id.backButton);

        // Get the invoice number from the Intent
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("invoiceNumber")) {
            invoiceNumber = intent.getStringExtra("invoiceNumber");
            fetchBillDetails(invoiceNumber);
        } else {
            Toast.makeText(this, "Invoice number not found", Toast.LENGTH_SHORT).show();
            finish();  // Close the activity if no invoice number is found
        }

        // Set the back button functionality
        backButton.setOnClickListener(v -> finish());  // Finish activity and return to the previous screen

        // Set the download bill button functionality
        downloadBillButton.setOnClickListener(v -> downloadBill(invoiceNumber));
    }

    // Fetch bill details from Firebase using the invoice number
    private void fetchBillDetails(String invoiceNumber) {
        DatabaseReference billRef = FirebaseDatabase.getInstance().getReference("bill").child(invoiceNumber);

        billRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String customerName = dataSnapshot.child("customerName").getValue(String.class);
                String dateOfPurchase = dataSnapshot.child("dateOfPurchase").getValue(String.class);
                String totalPrice = dataSnapshot.child("totalPrice").getValue(String.class);
                String phoneNumber = dataSnapshot.child("phoneNumber").getValue(String.class);
                if (totalPrice == null) {
                    totalPrice = "0";  // Set a default value if the field is missing
                }

                StringBuilder itemDetails = new StringBuilder();

                // Fetch item details and include warranty information
                for (DataSnapshot itemSnapshot : dataSnapshot.child("items").getChildren()) {
                    String itemName = itemSnapshot.child("itemName").getValue(String.class);
                    String quantity = itemSnapshot.child("quantity").getValue(String.class);
                    String price = itemSnapshot.child("price").getValue(String.class);
                    String warranty = itemSnapshot.child("warranty").getValue(String.class);

                    // Handle warranty status, default to "No Warranty" if not provided
                    if (warranty == null || warranty.equals("No Warranty")) {
                        warranty = "No Warranty";
                    }

                    // Append the item details and warranty information with a blank line for separation
                    itemDetails.append(itemName).append(" (Qty: ").append(quantity)
                            .append(", Price: ₹").append(price).append(", Warranty: ").append(warranty).append(")\n\n");
                }

                // Set the fetched details into the TextViews
                customerNameTextView.setText("Customer Name: " + customerName);
                dateOfPurchaseTextView.setText("Date of Purchase: " + dateOfPurchase);
                phoneNumberTextView.setText("Phone Number: " + phoneNumber);
                invoiceNumberTextView.setText("Invoice Number: " + invoiceNumber);
                itemDetailsTextView.setText("Items:\n" + itemDetails.toString().trim());  // Trim to remove last unnecessary space

                // Display the total price as fetched
                totalAmountTextView.setText("Total Price: ₹ " + totalPrice);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error fetching data: " + databaseError.getMessage());
                Toast.makeText(BillDetailsActivity.this, "Failed to load bill details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Download the bill file (whatever is present in the invoiceNumber directory)
    private void downloadBill(String invoiceNumber) {
        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
        StorageReference invoiceFolderRef = storageRef.child("bills/" + invoiceNumber);

        // Get all files in the folder
        invoiceFolderRef.listAll().addOnSuccessListener(listResult -> {
            if (listResult.getItems().size() > 0) {
                // Get the first file in the folder (assuming there's only one file)
                StorageReference billFileRef = listResult.getItems().get(0);

                // Get the download URL and open the file
                billFileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    // Open the file in an external app (PDF viewer, etc.)
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(uri, "application/pdf");  // Assuming the file is a PDF
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(intent);
                }).addOnFailureListener(e -> {
                    Toast.makeText(BillDetailsActivity.this, "Failed to download bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            } else {
                Toast.makeText(BillDetailsActivity.this, "No file found in the folder.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(BillDetailsActivity.this, "Error fetching file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
