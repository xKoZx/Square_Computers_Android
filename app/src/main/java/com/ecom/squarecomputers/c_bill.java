package com.ecom.squarecomputers;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class c_bill extends Fragment {

    private TextView customerNameTextView, dateOfPurchaseTextView, itemDetailsTextView, totalAmountTextView;
    private Button downloadBillButton, backButton;
    private String invoiceNumber;

    public c_bill() {
        // Required empty public constructor
    }

    public static c_bill newInstance(String customerName, String dateOfPurchase, String itemDetails, String totalAmount, String invoiceNumber) {
        c_bill fragment = new c_bill();
        Bundle args = new Bundle();
        args.putString("customerName", customerName);
        args.putString("dateOfPurchase", dateOfPurchase);
        args.putString("itemDetails", itemDetails);  // Can be a stringified item list
        args.putString("totalAmount", totalAmount);
        args.putString("invoiceNumber", invoiceNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_c_bill, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        customerNameTextView = view.findViewById(R.id.customerNameTextView);
        dateOfPurchaseTextView = view.findViewById(R.id.dateOfPurchaseTextView);
        itemDetailsTextView = view.findViewById(R.id.itemDetailsTextView);
        totalAmountTextView = view.findViewById(R.id.totalAmountTextView);
        downloadBillButton = view.findViewById(R.id.downloadBillButton);
        backButton = view.findViewById(R.id.backButton);

        if (getArguments() != null) {
            // Retrieve the passed data
            String customerName = getArguments().getString("customerName");
            String dateOfPurchase = getArguments().getString("dateOfPurchase");
            String itemDetails = getArguments().getString("itemDetails");
            String totalAmount = getArguments().getString("totalAmount");
            invoiceNumber = getArguments().getString("invoiceNumber");

            // Display the data dynamically
            customerNameTextView.setText("Customer Name: " + customerName);
            dateOfPurchaseTextView.setText("Date of Purchase: " + dateOfPurchase);
            itemDetailsTextView.setText("Items: " + itemDetails);
            totalAmountTextView.setText("Total Amount: ₹ " + totalAmount);
        }

        // Download Bill Button Click Listener
        downloadBillButton.setOnClickListener(v -> downloadBill(invoiceNumber));

        // Back Button Click Listener
        backButton.setOnClickListener(v -> {
            // Handle back navigation
            getParentFragmentManager().popBackStack();
        });
    }

    private void downloadBill(String invoiceNumber) {
        // Firebase Storage reference
        StorageReference storageRef = FirebaseStorage.getInstance().getReference();

        // Path to the PDF in Firebase Storage
        StorageReference pdfRef = storageRef.child("bills/" + invoiceNumber + "/" + invoiceNumber + ".pdf");

        // Get the download URL
        pdfRef.getDownloadUrl().addOnSuccessListener(uri -> {
            // Open the PDF in a web browser or PDF viewer
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        }).addOnFailureListener(e -> {
            Toast.makeText(getActivity(), "Failed to download bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
