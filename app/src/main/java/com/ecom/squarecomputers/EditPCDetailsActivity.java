package com.ecom.squarecomputers;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EditPCDetailsActivity extends AppCompatActivity {

    private EditText editTextName, editTextPrice, editTextRam, editTextStorage, editTextDisplay, editTextGPU, editTextBattery, editTextProcessor, editTextOS;
    private Button buttonEditPC;
    private DatabaseReference databaseReference;
    private String pcKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pcdetails);

        // Get the pcKey from the intent
        pcKey = getIntent().getStringExtra("pcKey");

        // Initialize UI components
        editTextName = findViewById(R.id.edittext_name);
        editTextPrice = findViewById(R.id.edittext_price);
        editTextRam = findViewById(R.id.edittext_ram);
        editTextStorage = findViewById(R.id.edittext_storage);
        editTextDisplay = findViewById(R.id.edittext_display);
        editTextGPU = findViewById(R.id.edittext_gpu);
        editTextBattery = findViewById(R.id.edittext_battery);
        editTextProcessor = findViewById(R.id.edittext_processor);
        editTextOS = findViewById(R.id.edittext_os);
        buttonEditPC = findViewById(R.id.button_edit);

        // Get Firebase reference to the specific PC
        databaseReference = FirebaseDatabase.getInstance().getReference("Refurbished").child(pcKey);

        // Load PC details from Firebase
        loadPCDetails();

        // Handle edit button click
        buttonEditPC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    updatePCDetails();
                }
            }
        });
    }

    // Load the PC details from Firebase and display them in the form
    private void loadPCDetails() {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    editTextName.setText(dataSnapshot.child("Name").getValue(String.class));

                    // Handle Price as Long and convert to String
                    Long price = dataSnapshot.child("Price").getValue(Long.class);
                    if (price != null) {
                        editTextPrice.setText(String.valueOf(price));
                    }

                    editTextRam.setText(dataSnapshot.child("Ram").getValue(String.class));
                    editTextStorage.setText(dataSnapshot.child("Storage").getValue(String.class));
                    editTextDisplay.setText(dataSnapshot.child("Display").getValue(String.class));
                    editTextGPU.setText(dataSnapshot.child("GPU").getValue(String.class));
                    editTextBattery.setText(dataSnapshot.child("Battery").getValue(String.class));
                    editTextProcessor.setText(dataSnapshot.child("Processor").getValue(String.class));
                    editTextOS.setText(dataSnapshot.child("OS").getValue(String.class));
                } else {
                    Toast.makeText(EditPCDetailsActivity.this, "PC not found", Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity if PC not found
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(EditPCDetailsActivity.this, "Failed to load PC details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Validate form inputs
    private boolean validateForm() {
        if (TextUtils.isEmpty(editTextName.getText())) {
            editTextName.setError("Enter PC Name");
            return false;
        }
        if (TextUtils.isEmpty(editTextPrice.getText())) {
            editTextPrice.setError("Enter Price");
            return false;
        }
        // Add other validations as necessary
        return true;
    }

    // Update the PC details in Firebase
    private void updatePCDetails() {
        String name = editTextName.getText().toString();
        String price = editTextPrice.getText().toString();
        String ram = editTextRam.getText().toString();
        String storage = editTextStorage.getText().toString();
        String display = editTextDisplay.getText().toString();
        String gpu = editTextGPU.getText().toString();
        String battery = editTextBattery.getText().toString();
        String processor = editTextProcessor.getText().toString();
        String os = editTextOS.getText().toString();

        // Create a map to store the updated values
        databaseReference.child("Name").setValue(name);
        databaseReference.child("Price").setValue(Long.parseLong(price)); // Store price as Long
        databaseReference.child("Ram").setValue(ram);
        databaseReference.child("Storage").setValue(storage);
        databaseReference.child("Display").setValue(display);
        databaseReference.child("GPU").setValue(gpu);
        databaseReference.child("Battery").setValue(battery);
        databaseReference.child("Processor").setValue(processor);
        databaseReference.child("OS").setValue(os).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(EditPCDetailsActivity.this, "PC updated successfully", Toast.LENGTH_SHORT).show();
                // Return to the previous activity
                finish();
            } else {
                Toast.makeText(EditPCDetailsActivity.this, "Failed to update PC", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
