package com.ecom.squarecomputers;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class AddPCActivity extends AppCompatActivity {

    private static final int PICK_COVER_IMAGE = 1;
    private static final int PICK_MULTIPLE_IMAGES = 2;

    private Button buttonUploadCoverImage, buttonUploadProductImages, buttonSubmit;
    private ImageView imageViewCoverPreview;
    private LinearLayout linearLayoutProductImages;
    private EditText editTextProductName, editTextPrice, editTextRAM, editTextStorage, editTextDisplay, editTextGPU, editTextBattery, editTextOS, editTextProcessor;

    private Uri coverImageUri;
    private ArrayList<Uri> productImageUris = new ArrayList<>();
    private DatabaseReference databaseReference;
    private StorageReference storageReference;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pcactivity);

        // Firebase setup
        databaseReference = FirebaseDatabase.getInstance().getReference("Refurbished");
        storageReference = FirebaseStorage.getInstance().getReference("Refurbished");

        // Initialize FirebaseAuth
        firebaseAuth = FirebaseAuth.getInstance();

        // Check if the user is signed in, if not sign in anonymously
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            signInAnonymously();
        }

        // Initialize UI components
        buttonUploadCoverImage = findViewById(R.id.button_upload_cover_image);
        buttonUploadProductImages = findViewById(R.id.button_upload_product_images);
        imageViewCoverPreview = findViewById(R.id.imageview_cover_preview);
        linearLayoutProductImages = findViewById(R.id.linear_layout_product_images);
        buttonSubmit = findViewById(R.id.button_submit);
        editTextProductName = findViewById(R.id.edittext_product_name);
        editTextPrice = findViewById(R.id.edittext_price);
        editTextRAM = findViewById(R.id.edittext_ram);
        editTextStorage = findViewById(R.id.edittext_storage);
        editTextDisplay = findViewById(R.id.edittext_display);
        editTextGPU = findViewById(R.id.edittext_gpu);
        editTextBattery = findViewById(R.id.edittext_battery);
        editTextOS = findViewById(R.id.edittext_os);
        editTextProcessor = findViewById(R.id.edittext_processor);

        // Handle cover image upload
        buttonUploadCoverImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_COVER_IMAGE);
        });

        // Handle product images upload
        buttonUploadProductImages.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(Intent.createChooser(intent, "Select Product Images"), PICK_MULTIPLE_IMAGES);
        });

        // Handle form submission
        buttonSubmit.setOnClickListener(v -> {
            if (validateForm()) {
                savePCData();
            }
        });
    }

    // Method to sign in anonymously to Firebase
    private void signInAnonymously() {
        firebaseAuth.signInAnonymously().addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(AddPCActivity.this, "Signed in anonymously", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(AddPCActivity.this, "Anonymous sign-in failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        // Validate the input fields
        if (TextUtils.isEmpty(editTextProductName.getText())) {
            editTextProductName.setError("Enter product name");
            return false;
        }
        if (TextUtils.isEmpty(editTextPrice.getText())) {
            editTextPrice.setError("Enter price");
            return false;
        }
        // You can add more validation for other fields here
        return true;
    }

    private void savePCData() {
        // Generate a random PC key with 3-digit random number
        String newPCKey = "pc" + generateRandom3DigitNumber();

        uploadImagesToFirebase(newPCKey);  // Proceed with the image upload and data storage
    }

    private void uploadImagesToFirebase(String newPCKey) {
        if (coverImageUri != null) {
            // Generate a random file name for the cover image
            String coverFileName = generateRandomCoverImageFileName();
            StorageReference coverImageRef = storageReference.child(coverFileName);
            coverImageRef.putFile(coverImageUri).addOnSuccessListener(taskSnapshot -> {
                // Pass the file name directly
                uploadProductImages(newPCKey, coverFileName);
            }).addOnFailureListener(e -> {
                Toast.makeText(AddPCActivity.this, "Failed to upload cover image", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void uploadProductImages(String newPCKey, String coverFileName) {
        if (!productImageUris.isEmpty()) {
            ArrayList<String> productFileNames = new ArrayList<>();
            for (int i = 0; i < productImageUris.size(); i++) {
                Uri imageUri = productImageUris.get(i);
                // Generate a random file name for each product image
                String productFileName = generateRandomImageFileName();
                StorageReference productImageRef = storageReference.child(productFileName);

                int finalI = i;
                productImageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
                    // Store file names instead of URLs
                    productFileNames.add(productFileName);
                    if (finalI == productImageUris.size() - 1) {
                        storePCDataInDatabase(newPCKey, coverFileName, productFileNames);
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(AddPCActivity.this, "Failed to upload product image", Toast.LENGTH_SHORT).show();
                });
            }
        } else {
            storePCDataInDatabase(newPCKey, coverFileName, null);
        }
    }

    private void storePCDataInDatabase(String newPCKey, String coverFileName, ArrayList<String> productFileNames) {
        Map<String, Object> pcData = new HashMap<>();
        pcData.put("Name", editTextProductName.getText().toString());
        pcData.put("Price", Integer.parseInt(editTextPrice.getText().toString()));
        pcData.put("Processor", editTextProcessor.getText().toString());
        pcData.put("Ram", editTextRAM.getText().toString());
        pcData.put("Storage", editTextStorage.getText().toString());
        pcData.put("Display", editTextDisplay.getText().toString());
        pcData.put("GPU", editTextGPU.getText().toString());
        pcData.put("Battery", editTextBattery.getText().toString());
        pcData.put("OS", editTextOS.getText().toString());
        pcData.put("Cover_image", coverFileName);  // Store random cover image file name
        if (productFileNames != null) {
            pcData.put("Images", String.join(",", productFileNames));  // Store product image file names
        }

        // Store data in the newly generated "pcX" subtable in the Realtime Database
        databaseReference.child(newPCKey).setValue(pcData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(AddPCActivity.this, "PC added successfully", Toast.LENGTH_SHORT).show();
                new android.os.Handler().postDelayed(() -> {
                    Intent intent = new Intent(AddPCActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();  // Close AddPCActivity
                }, 1500);  // Delay for 1.5 seconds to show toast message
            } else {
                Toast.makeText(AddPCActivity.this, "Failed to add PC", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == PICK_COVER_IMAGE) {
                coverImageUri = data.getData();
                try {
                    imageViewCoverPreview.setImageBitmap(MediaStore.Images.Media.getBitmap(this.getContentResolver(), coverImageUri));
                    imageViewCoverPreview.setVisibility(View.VISIBLE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == PICK_MULTIPLE_IMAGES) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    for (int i = 0; i < count; i++) {
                        Uri imageUri = data.getClipData().getItemAt(i).getUri();
                        productImageUris.add(imageUri);
                        addImageView(imageUri);
                    }
                } else if (data.getData() != null) {
                    Uri imageUri = data.getData();
                    productImageUris.add(imageUri);
                    addImageView(imageUri);
                }
            }
        }
    }

    // Helper method to dynamically add ImageView for each selected product image
    private void addImageView(Uri imageUri) {
        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(200, 200);
        layoutParams.setMargins(0, 10, 0, 10);
        imageView.setLayoutParams(layoutParams);
        imageView.setImageURI(imageUri);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        linearLayoutProductImages.addView(imageView);
    }

    // Helper method to generate random 3-digit number for the PC key
    private String generateRandom3DigitNumber() {
        Random random = new Random();
        int randomNumber = 100 + random.nextInt(900);
        return String.valueOf(randomNumber);  // Generate random 3-digit number
    }

    // Helper method to generate random 6-digit image file name
    private String generateRandomImageFileName() {
        Random random = new Random();
        int randomNumber = 100000 + random.nextInt(900000);
        return "Image" + randomNumber + ".jpg";  // Generate file name with 6 random digits
    }

    // Helper method to generate random 6-digit cover image file name
    private String generateRandomCoverImageFileName() {
        Random random = new Random();
        int randomNumber = 100000 + random.nextInt(900000);
        return "cover_image" + randomNumber + ".jpg";  // Generate cover image file name with 6 random digits
    }
}
