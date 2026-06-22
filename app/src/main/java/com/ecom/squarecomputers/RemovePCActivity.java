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

public class RemovePCActivity extends AppCompatActivity {

    private LinearLayout linearLayoutPCList;
    private DatabaseReference databaseReference;
    private Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remove_pcactivity);

        linearLayoutPCList = findViewById(R.id.linearLayoutPCList);
        buttonBack = findViewById(R.id.button_back);
        databaseReference = FirebaseDatabase.getInstance().getReference("Refurbished");

        // Load all PC names from Firebase
        loadPCList();

        // Set an onClick listener for the back button to go to MainActivity
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RemovePCActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close RemovePCActivity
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

                    // Dynamically create a row with PC name and Remove button
                    addPCRow(pcKey, pcName);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(RemovePCActivity.this, "Failed to load PCs", Toast.LENGTH_SHORT).show();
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

        // Create a Button for removing the PC
        Button buttonRemove = new Button(this);
        buttonRemove.setText("Remove");
        buttonRemove.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Set click listener to handle removal of the PC
        buttonRemove.setOnClickListener(v -> removePC(pcKey));

        // Add TextView and Button to the row layout
        rowLayout.addView(textViewPCName);
        rowLayout.addView(buttonRemove);

        // Add the row layout to the main LinearLayout
        linearLayoutPCList.addView(rowLayout);
    }

    // Method to remove a PC from Firebase
    private void removePC(String pcKey) {
        databaseReference.child(pcKey).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(RemovePCActivity.this, "PC removed successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(RemovePCActivity.this, "Failed to remove PC", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
