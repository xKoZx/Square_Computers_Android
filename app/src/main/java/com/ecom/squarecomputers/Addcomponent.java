package com.ecom.squarecomputers;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Addcomponent extends AppCompatActivity {

    private static final int PICK_COVER_IMAGE = 101;
    private static final int PICK_MULTIPLE_IMAGES = 102;

    private LinearLayout mainLayout;
    private ImageView coverImageView;
    private LinearLayout imagesPreviewLayout;  // Layout for multiple image previews
    private Button addButton;  // Button to add more details
    private Button submitButton;  // Button to submit all data

    private Uri coverImageUri;  // To store the selected cover image URI
    private List<Uri> imageUris = new ArrayList<>();  // To store selected images URIs
    private int detailsCounter = 1;  // Counter to track number of details sets
    private ArrayList<EditText> keyList = new ArrayList<>();  // Store all key EditTexts
    private ArrayList<EditText> valueList = new ArrayList<>();  // Store all value EditTexts

    private DatabaseReference componentsRef;  // Firebase Database reference
    private StorageReference storageRef;  // Firebase Storage reference

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addcomponent);

        // Find the main layout where components will be dynamically added
        mainLayout = findViewById(R.id.mainLayout);

        // Initialize Firebase Database and Storage references
        componentsRef = FirebaseDatabase.getInstance().getReference("components");
        storageRef = FirebaseStorage.getInstance().getReference("components");

        // Dynamically add text fields for "Name" and "Price"
        addDynamicFields();

        // Add upload buttons for Cover Image and Images
        addUploadButtons();

        // Add the first set of "Details" fields
        addDetailsSection();

        // Add the "+ Add More Details" and "Submit" buttons
        addAddAndSubmitButtons();
    }

    private void addDynamicFields() {
        // Add label and text box for "Name"
        TextView nameLabel = new TextView(this);
        nameLabel.setText("Name");
        mainLayout.addView(nameLabel);

        EditText nameTextBox = new EditText(this);
        nameTextBox.setHint("Enter name");
        mainLayout.addView(nameTextBox);

        // Add label and text box for "Price"
        TextView priceLabel = new TextView(this);
        priceLabel.setText("Price");
        mainLayout.addView(priceLabel);

        EditText priceTextBox = new EditText(this);
        priceTextBox.setHint("Enter price");
        priceTextBox.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        mainLayout.addView(priceTextBox);
    }

    private void addUploadButtons() {
        // Add button to upload Cover Image
        Button uploadCoverImageButton = new Button(this);
        uploadCoverImageButton.setText("Upload Cover Image");
        uploadCoverImageButton.setOnClickListener(v -> pickCoverImage());
        mainLayout.addView(uploadCoverImageButton);

        // Add an ImageView for Cover Image preview
        coverImageView = new ImageView(this);
        coverImageView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 300));
        coverImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mainLayout.addView(coverImageView);

        // Add button to upload additional Images (multiple)
        Button uploadImagesButton = new Button(this);
        uploadImagesButton.setText("Upload Images");
        uploadImagesButton.setOnClickListener(v -> pickMultipleImages());
        mainLayout.addView(uploadImagesButton);

        // Add a layout for previewing multiple images
        imagesPreviewLayout = new LinearLayout(this);
        imagesPreviewLayout.setOrientation(LinearLayout.HORIZONTAL);
        mainLayout.addView(imagesPreviewLayout);
    }

    // Method to open file picker for Cover Image (single image)
    private void pickCoverImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_COVER_IMAGE);  // PICK_COVER_IMAGE is request code for single image
    }

    // Method to open file picker for multiple images
    private void pickMultipleImages() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);  // Enable multiple selection
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), PICK_MULTIPLE_IMAGES);
    }

    // Handle the result from the image picker
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == PICK_COVER_IMAGE && data != null) {
                // Single image selected for Cover Image
                coverImageUri = data.getData();
                if (coverImageUri != null) {
                    try {
                        // Set the selected image as cover image preview
                        Bitmap bitmap = getBitmapFromUri(coverImageUri);
                        coverImageView.setImageBitmap(bitmap);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (requestCode == PICK_MULTIPLE_IMAGES && data != null) {
                // Handle multiple images selected
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    imagesPreviewLayout.removeAllViews();  // Clear previous previews
                    imageUris.clear();  // Clear the previous selection

                    for (int i = 0; i < count; i++) {
                        Uri imageUri = data.getClipData().getItemAt(i).getUri();
                        imageUris.add(imageUri);  // Add to list
                        try {
                            // Add each image to the preview layout
                            ImageView imageView = new ImageView(this);
                            imageView.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
                            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            Bitmap bitmap = getBitmapFromUri(imageUri);
                            imageView.setImageBitmap(bitmap);
                            imagesPreviewLayout.addView(imageView);  // Add to the layout
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                } else if (data.getData() != null) {
                    // Handle single image selection in multi-image mode
                    Uri imageUri = data.getData();
                    imagesPreviewLayout.removeAllViews();  // Clear previous previews
                    imageUris.clear();  // Clear the previous selection
                    imageUris.add(imageUri);  // Add to list
                    try {
                        ImageView imageView = new ImageView(this);
                        imageView.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
                        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        Bitmap bitmap = getBitmapFromUri(imageUri);
                        imageView.setImageBitmap(bitmap);
                        imagesPreviewLayout.addView(imageView);  // Add to the layout
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // Helper method to get Bitmap from Uri
    private Bitmap getBitmapFromUri(Uri uri) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
            return ImageDecoder.decodeBitmap(source);
        } else {
            return MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
        }
    }

    private void addDetailsSection() {
        // Add label "Details X" (where X is detailsCounter)
        TextView detailsLabel = new TextView(this);
        detailsLabel.setText("Details " + detailsCounter);
        mainLayout.addView(detailsLabel);

        // Add label and text box for "Key"
        TextView keyLabel = new TextView(this);
        keyLabel.setText("Key");
        mainLayout.addView(keyLabel);

        EditText keyTextBox = new EditText(this);
        keyTextBox.setHint("Enter key");
        mainLayout.addView(keyTextBox);
        keyList.add(keyTextBox);  // Add to list to retrieve later

        // Add label and text box for "Value"
        TextView valueLabel = new TextView(this);
        valueLabel.setText("Value");
        mainLayout.addView(valueLabel);

        EditText valueTextBox = new EditText(this);
        valueTextBox.setHint("Enter value");
        mainLayout.addView(valueTextBox);
        valueList.add(valueTextBox);  // Add to list to retrieve later
    }

    private void addAddAndSubmitButtons() {
        // Add button to add more details
        addButton = new Button(this);
        addButton.setText("+ Add More Details");
        mainLayout.addView(addButton);

        // Add Submit button
        submitButton = new Button(this);
        submitButton.setText("Submit");
        mainLayout.addView(submitButton);

        // OnClickListener for the "+" button
        addButton.setOnClickListener(v -> {
            detailsCounter++;
            mainLayout.removeView(addButton);  // Remove current "+" button
            mainLayout.removeView(submitButton);  // Remove current Submit button

            addDetailsSection();  // Add the next set of Details fields

            mainLayout.addView(addButton);  // Re-add the "+" button
            mainLayout.addView(submitButton);  // Re-add the Submit button below "+"
        });

        // OnClickListener for the "Submit" button
        submitButton.setOnClickListener(v -> {
            // Extract and store all data in Firebase Database

            // Get Name and Price values
            EditText nameTextBox = (EditText) mainLayout.getChildAt(1);
            String name = nameTextBox.getText().toString();

            EditText priceTextBox = (EditText) mainLayout.getChildAt(3);
            String price = priceTextBox.getText().toString();

            // Generate a 4-digit random ID and append to "c"
            Random random = new Random();
            int randomID = 1000 + random.nextInt(9000);
            String componentID = "c" + randomID;

            // Prepare data to store in Firebase
            Map<String, Object> componentData = new HashMap<>();
            componentData.put("Name", name);
            componentData.put("Price", price);

            // Upload the Cover Image to Firebase Storage
            if (coverImageUri != null) {
                String coverImageName = getFileNameFromUri(coverImageUri);
                StorageReference coverImageRef = storageRef.child(coverImageName);
                coverImageRef.putFile(coverImageUri).addOnSuccessListener(taskSnapshot -> {
                    // Only store the image name in the database
                    componentData.put("Cover_image", coverImageName);
                    storeData(componentID, componentData);
                }).addOnFailureListener(e -> Toast.makeText(Addcomponent.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }

            // Upload multiple images to Firebase Storage
            List<String> imageNames = new ArrayList<>();
            for (Uri uri : imageUris) {
                String imageName = getFileNameFromUri(uri);
                imageNames.add(imageName);
                StorageReference imageRef = storageRef.child(imageName);
                imageRef.putFile(uri).addOnSuccessListener(taskSnapshot -> {
                    // Only store the image names in the database
                    componentData.put("Images", String.join(",", imageNames));  // Add image names to database
                    storeData(componentID, componentData);  // Store final data
                }).addOnFailureListener(e -> Toast.makeText(Addcomponent.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }

            // Extract Details (Key-Value pairs) and add them directly to the main data map
            for (int i = 0; i < keyList.size(); i++) {
                String key = keyList.get(i).getText().toString();
                String value = valueList.get(i).getText().toString();
                componentData.put(key, value);  // Add each key-value directly to the main map
            }

            // If no cover image or multiple images were selected, directly store the rest of the data
            if (coverImageUri == null && imageUris.isEmpty()) {
                storeData(componentID, componentData);
            }

            // Display success toast message and refresh the activity to clear all inputs
            Toast.makeText(Addcomponent.this, "Details added to database", Toast.LENGTH_SHORT).show();
            refreshActivity();
        });
    }

    // Method to store the final data in Firebase Database
    private void storeData(String componentID, Map<String, Object> componentData) {
        componentsRef.child(componentID).setValue(componentData)
                .addOnSuccessListener(aVoid -> Toast.makeText(Addcomponent.this, "Data stored successfully!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(Addcomponent.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Method to refresh the activity (clear all input fields)
    private void refreshActivity() {
        finish();  // Close the current activity
        startActivity(getIntent());  // Restart the activity
    }

    // Method to extract file name from URI
    private String getFileNameFromUri(Uri uri) {
        return uri.getLastPathSegment();  // Basic extraction, you can modify as needed
    }
}
