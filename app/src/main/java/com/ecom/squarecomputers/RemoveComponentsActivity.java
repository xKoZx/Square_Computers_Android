package com.ecom.squarecomputers;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class RemoveComponentsActivity extends AppCompatActivity {

    private LinearLayout componentsLayout;
    private DatabaseReference componentsRef;
    private StorageReference storageRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remove_components);

        // Initialize the layout and Firebase references
        componentsLayout = findViewById(R.id.componentsLayout);
        componentsRef = FirebaseDatabase.getInstance().getReference("components");
        storageRef = FirebaseStorage.getInstance().getReference("components");

        // Load the components from the database and display them
        loadComponents();
    }

    // Load components from the database
    private void loadComponents() {
        componentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                componentsLayout.removeAllViews();  // Clear the existing views

                for (DataSnapshot componentSnapshot : dataSnapshot.getChildren()) {
                    String componentID = componentSnapshot.getKey();
                    String componentName = componentSnapshot.child("Name").getValue(String.class);

                    // Limit the display name to 4 words maximum
                    String displayName = limitWords(componentName, 4);

                    // Create a TextView to display the component name
                    TextView componentTextView = new TextView(RemoveComponentsActivity.this);
                    componentTextView.setText(displayName);
                    componentTextView.setTextSize(16);
                    componentTextView.setPadding(16, 16, 16, 16);
                    componentTextView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));  // Take available space

                    // Create a "Remove" button for each component
                    Button removeButton = new Button(RemoveComponentsActivity.this);
                    removeButton.setText("Remove");
                    removeButton.setPadding(16, 16, 16, 16);
                    removeButton.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));  // Wrap content for button
                    removeButton.setOnClickListener(v -> removeComponent(componentID));

                    // Create a new layout for each row, with horizontal orientation
                    LinearLayout componentLayout = new LinearLayout(RemoveComponentsActivity.this);
                    componentLayout.setOrientation(LinearLayout.HORIZONTAL);
                    componentLayout.setPadding(16, 16, 16, 16);
                    componentLayout.setGravity(Gravity.CENTER_VERTICAL);  // Align items vertically center

                    // Add the TextView and Remove button to the layout
                    componentLayout.addView(componentTextView);  // Name on the left
                    componentLayout.addView(removeButton);  // Remove button on the right
                    componentsLayout.addView(componentLayout);  // Add the row to the main layout
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(RemoveComponentsActivity.this, "Failed to load components", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Limit the number of words in the component name
    private String limitWords(String input, int wordLimit) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String[] words = input.split(" ");
        if (words.length <= wordLimit) {
            return input;  // Return the original string if it's within the word limit
        } else {
            StringBuilder truncated = new StringBuilder();
            for (int i = 0; i < wordLimit; i++) {
                truncated.append(words[i]).append(" ");
            }
            return truncated.toString().trim();  // Return the truncated string
        }
    }

    // Method to remove a component from the database and Firebase Storage
    private void removeComponent(String componentID) {
        componentsRef.child(componentID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Get the Cover_image and Images data to delete from storage
                String coverImageName = dataSnapshot.child("Cover_image").getValue(String.class);
                String images = dataSnapshot.child("Images").getValue(String.class);  // Comma-separated image names

                // Delete the cover image from Firebase Storage
                if (coverImageName != null && !coverImageName.isEmpty()) {
                    StorageReference coverImageRef = storageRef.child(coverImageName);
                    coverImageRef.delete().addOnSuccessListener(aVoid ->
                            Toast.makeText(RemoveComponentsActivity.this, "Cover Image Deleted", Toast.LENGTH_SHORT).show()
                    ).addOnFailureListener(e ->
                            Toast.makeText(RemoveComponentsActivity.this, "Error deleting cover image", Toast.LENGTH_SHORT).show()
                    );
                }

                // Delete multiple images from Firebase Storage
                if (images != null && !images.isEmpty()) {
                    String[] imageNames = images.split(",");
                    for (String imageName : imageNames) {
                        StorageReference imageRef = storageRef.child(imageName);
                        imageRef.delete().addOnSuccessListener(aVoid ->
                                Toast.makeText(RemoveComponentsActivity.this, "Image Deleted", Toast.LENGTH_SHORT).show()
                        ).addOnFailureListener(e ->
                                Toast.makeText(RemoveComponentsActivity.this, "Error deleting image", Toast.LENGTH_SHORT).show()
                        );
                    }
                }

                // Remove the component from the database
                componentsRef.child(componentID).removeValue().addOnSuccessListener(aVoid ->
                        Toast.makeText(RemoveComponentsActivity.this, "Component Removed", Toast.LENGTH_SHORT).show()
                ).addOnFailureListener(e ->
                        Toast.makeText(RemoveComponentsActivity.this, "Error removing component", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(RemoveComponentsActivity.this, "Failed to remove component", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
