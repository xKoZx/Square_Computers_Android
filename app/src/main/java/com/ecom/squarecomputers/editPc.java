package com.ecom.squarecomputers;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class editPc extends AppCompatActivity {

    private LinearLayout linearLayoutPCList;
    private DatabaseReference databaseReference;
    private Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pc);

        linearLayoutPCList = findViewById(R.id.linearLayoutPCList);
        buttonBack = findViewById(R.id.button_back);
        databaseReference = FirebaseDatabase.getInstance().getReference("Refurbished");

        // Load all PC names from Firebase
        loadPCList();

        // Set up back button to navigate to MainActivity
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(editPc.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close the current activity
            }
        });
    }

    private void loadPCList() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                linearLayoutPCList.removeAllViews(); // Clear the layout before adding new views

                // Loop through all PC entries in the database
                for (DataSnapshot pcSnapshot : dataSnapshot.getChildren()) {
                    String pcKey = pcSnapshot.getKey();  // Get the PC's key (e.g., "pc123")
                    String pcName = pcSnapshot.child("Name").getValue(String.class);  // Get the PC's name

                    // Dynamically create a row with PC name and Edit button
                    addPCRow(pcKey, pcName);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(editPc.this, "Failed to load PCs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to dynamically add a row for each PC
    private void addPCRow(String pcKey, String pcName) {
        // Create a horizontal LinearLayout to hold the TextView and Button
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Create TextView for displaying the PC name
        TextView textViewPCName = new TextView(this);
        textViewPCName.setText(pcName);
        textViewPCName.setLayoutParams(new LinearLayout.LayoutParams(
                0,  // Weight 1
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        ));

        // Create a Button for editing the PC
        Button buttonEdit = new Button(this);
        buttonEdit.setText("Edit");
        buttonEdit.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Set click listener to handle editing of the PC
        buttonEdit.setOnClickListener(v -> editPC(pcKey));

        // Add TextView and Button to the row layout
        rowLayout.addView(textViewPCName);
        rowLayout.addView(buttonEdit);

        // Add the row layout to the main LinearLayout
        linearLayoutPCList.addView(rowLayout);
    }

    // Method to navigate to the editing activity or perform edit logic
    private void editPC(String pcKey) {
        // Example: Navigate to another activity where the user can edit PC details
        Intent intent = new Intent(editPc.this, EditPCDetailsActivity.class);  // Example edit screen
        intent.putExtra("pcKey", pcKey);  // Pass the PC key to the edit screen
        startActivity(intent);

        // Alternatively, you can implement inline editing logic here instead
    }
}
