package com.ecom.squarecomputers;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class GenerateBill extends AppCompatActivity {

    private EditText customerName, phoneNumber, numberOfItems;
    private TextView dateOfPurchase;
    private LinearLayout itemsLayout;
    private Button viewButton, submitButton;
    private int itemCount;
    private String selectedDate = "";
    private static final int STORAGE_PERMISSION_CODE = 100;

    // Firebase database reference
    private DatabaseReference billRef;

    // Firebase Storage reference
    private StorageReference storageRef;

    // Store dynamic components for each item
    private ArrayList<EditText> itemNames = new ArrayList<>();
    private ArrayList<EditText> itemQuantities = new ArrayList<>();
    private ArrayList<EditText> itemPrices = new ArrayList<>();
    private ArrayList<RadioGroup> warrantyGroups = new ArrayList<>();
    private Map<Integer, Spinner> warrantySpinners = new HashMap<>();
    private Map<Integer, EditText> warrantyValues = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_bill);

        customerName = findViewById(R.id.customerName);
        phoneNumber = findViewById(R.id.phoneNumber);
        dateOfPurchase = findViewById(R.id.dateOfPurchase);
        numberOfItems = findViewById(R.id.numberOfItems);
        itemsLayout = findViewById(R.id.itemsLayout);
        viewButton = findViewById(R.id.viewButton);
        submitButton = findViewById(R.id.submitButton);

        // Initialize Firebase database reference
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        billRef = database.getReference("bill");

        // Initialize Firebase Storage reference
        storageRef = FirebaseStorage.getInstance().getReference();

        // Check for storage permission
        if (!checkPermission()) {
            requestPermission();
        }

        // Handle Date Picker for selecting the date
        dateOfPurchase.setOnClickListener(v -> showDatePickerDialog());

        // View Button Click Listener
        viewButton.setOnClickListener(v -> {
            itemCount = Integer.parseInt(numberOfItems.getText().toString());
            itemsLayout.removeAllViews(); // Clear previous items
            itemNames.clear();
            itemQuantities.clear();
            itemPrices.clear();
            warrantyGroups.clear();
            warrantySpinners.clear();
            warrantyValues.clear();

            for (int i = 0; i < itemCount; i++) {
                final int itemIndex = i; // Store item index for referencing later

                // Item Label
                TextView itemLabel = new TextView(this);
                itemLabel.setText("Item " + (i + 1));
                itemLabel.setPadding(0, 20, 0, 10);  // Adding padding between items
                itemsLayout.addView(itemLabel);

                // Item Name Input
                EditText itemName = new EditText(this);
                itemName.setHint("Item Name");
                itemName.setPadding(20, 20, 20, 20);
                itemsLayout.addView(itemName);
                itemNames.add(itemName);  // Store in list

                // Item Quantity Input
                EditText itemQuantity = new EditText(this);
                itemQuantity.setHint("Quantity");
                itemQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                itemQuantity.setPadding(20, 20, 20, 20);
                itemsLayout.addView(itemQuantity);
                itemQuantities.add(itemQuantity);  // Store in list

                // Item Price Input
                EditText itemPrice = new EditText(this);
                itemPrice.setHint("Price");
                itemPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                itemPrice.setPadding(20, 20, 20, 20);
                itemsLayout.addView(itemPrice);
                itemPrices.add(itemPrice);  // Store in list

                // Warranty Label
                TextView warrantyLabel = new TextView(this);
                warrantyLabel.setText("Warranty");
                warrantyLabel.setPadding(0, 30, 0, 10);
                itemsLayout.addView(warrantyLabel);

                // Warranty RadioGroup (Yes/No)
                RadioGroup warrantyGroup = new RadioGroup(this);
                RadioButton warrantyYes = new RadioButton(this);
                RadioButton warrantyNo = new RadioButton(this);
                warrantyYes.setText("Yes");
                warrantyNo.setText("No");

                warrantyGroup.addView(warrantyYes);
                warrantyGroup.addView(warrantyNo);
                warrantyGroup.setPadding(20, 20, 20, 20);
                itemsLayout.addView(warrantyGroup);

                // Add RadioGroup to list to be referenced later
                warrantyGroups.add(warrantyGroup);

                // Dynamically show spinner and textbox if "Yes" is checked for warranty
                warrantyGroup.setOnCheckedChangeListener((group, checkedId) -> {
                    if (checkedId == warrantyYes.getId()) {
                        // Show spinner and textbox for warranty duration right after the radio buttons
                        Spinner warrantySpinner = new Spinner(this);
                        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                                R.array.warranty_duration_units, android.R.layout.simple_spinner_item);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        warrantySpinner.setAdapter(adapter);
                        warrantySpinner.setPadding(20, 20, 20, 20);

                        EditText warrantyValue = new EditText(this);
                        warrantyValue.setHint("Enter Value");
                        warrantyValue.setInputType(InputType.TYPE_CLASS_NUMBER);
                        warrantyValue.setPadding(20, 20, 20, 20);

                        // Insert these views immediately after the RadioGroup in the item's layout
                        int index = itemsLayout.indexOfChild(warrantyGroup);
                        itemsLayout.addView(warrantySpinner, index + 1);
                        itemsLayout.addView(warrantyValue, index + 2);

                        // Store references for warranty spinner and value
                        warrantySpinners.put(itemIndex, warrantySpinner);
                        warrantyValues.put(itemIndex, warrantyValue);
                    } else {
                        // Remove spinner and textbox if "No" is checked
                        if (warrantySpinners.containsKey(itemIndex)) {
                            itemsLayout.removeView(warrantySpinners.get(itemIndex));
                            itemsLayout.removeView(warrantyValues.get(itemIndex));
                            warrantySpinners.remove(itemIndex);
                            warrantyValues.remove(itemIndex);
                        }
                    }
                });
            }
        });

        // Submit Button Click Listener
        submitButton.setOnClickListener(v -> {
            int invoiceNumber = generatePdf();  // Generate the PDF
            String fileName = customerName.getText().toString() + "_" + selectedDate + "_" + System.currentTimeMillis() + ".pdf";
            storeBillInFirebase(invoiceNumber, fileName); // Store the details in Firebase
            clearAllFields();  // Clear all fields after PDF generation
        });
    }

    // Show DatePickerDialog to select date
    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Set the selected date in the TextView
                    selectedDate = selectedDay + "-" + (selectedMonth + 1) + "-" + selectedYear;
                    dateOfPurchase.setText(selectedDate);
                }, year, month, day);

        datePickerDialog.show();
    }

    // Helper function to format price with commas according to Indian standards
    private String formatPrice(double price) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("en", "IN"));
        return nf.format(price);
    }

    // Method to generate the PDF and return the invoice number
    // Method to generate the PDF and return the invoice number
    // Method to generate the PDF and return the invoice number
    private int generatePdf() {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();

        // Create a page with width and height (A4 size)
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Set the background color to white
        canvas.drawColor(Color.WHITE); // White background

        // Set up paint for black text
        Paint textPaint = new Paint();
        textPaint.setColor(Color.BLACK); // Set text color to black
        textPaint.setTextSize(12);
        textPaint.setAntiAlias(true); // Use anti-aliasing for smoother text

        // Draw the logo at high quality
        // Load the logo from drawable as a vector resource to maintain quality
        Drawable logoDrawable = ContextCompat.getDrawable(this, R.drawable.logo_company);
        if (logoDrawable != null) {
            logoDrawable.setBounds(395, 10, 595, 150); // Set bounds for the logo slightly moved up
            logoDrawable.draw(canvas);
        }

        // Add company details (black text)
        textPaint.setTextSize(16);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Square Computers", 40, 40, textPaint);

        textPaint.setTextSize(10);
        textPaint.setFakeBoldText(false);
        canvas.drawText("KV HOLLA BUILDING, KARANTH STREET, Saligrama", 40, 60, textPaint);
        canvas.drawText("Phone no.: 9164915365", 40, 75, textPaint);
        canvas.drawText("Email: saligramasquare@gmail.com", 40, 90, textPaint);

        // Tax Invoice header
        textPaint.setColor(Color.DKGRAY); // Dark gray for the header
        textPaint.setTextSize(18);
        canvas.drawText("Bill Invoice", 240, 130, textPaint);

        // Generate a random 4-digit invoice number
        Random random = new Random();
        int invoiceNumber = 1000 + random.nextInt(9000);  // Generates a 4-digit random number

        // Bill To section with dynamic customer details
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(12);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Bill To", 40, 170, textPaint);

        textPaint.setTextSize(10);
        textPaint.setFakeBoldText(false);
        canvas.drawText(customerName.getText().toString(), 40, 190, textPaint);
        canvas.drawText("Phone: " + phoneNumber.getText().toString(), 40, 205, textPaint);

        // Invoice details section with dynamic date
        textPaint.setFakeBoldText(true);
        canvas.drawText("Invoice Details", 400, 170, textPaint);

        textPaint.setFakeBoldText(false);
        canvas.drawText("Invoice No.: " + invoiceNumber, 400, 190, textPaint);
        canvas.drawText("Date: " + selectedDate, 400, 205, textPaint);

        // Draw the table headers (item name, quantity, etc.)
        textPaint.setFakeBoldText(true);
        canvas.drawText("#", 40, 250, textPaint);
        canvas.drawText("Item name", 80, 250, textPaint);
        canvas.drawText("Quantity", 320, 250, textPaint);
        canvas.drawText("Price/ unit", 380, 250, textPaint);
        canvas.drawText("Amount", 480, 250, textPaint);

        // Draw a line under headers
        canvas.drawLine(40, 260, 550, 260, textPaint);

        // Draw table content with dynamic item details
        int yPosition = 280;
        double totalPrice = 0.0;

        ArrayList<String> warrantyDetailsList = new ArrayList<>();

        for (int i = 0; i < itemCount; i++) {
            // Use lists to retrieve stored views for each item
            String name = itemNames.get(i).getText().toString();
            String quantityStr = itemQuantities.get(i).getText().toString();
            String priceStr = itemPrices.get(i).getText().toString();

            // Validate if fields are not empty
            if (name.isEmpty() || quantityStr.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields for item " + (i + 1), Toast.LENGTH_SHORT).show();
                pdfDocument.close();
                return -1;  // Return -1 to indicate failure
            }

            int quantity = Integer.parseInt(quantityStr);
            double price = Double.parseDouble(priceStr);
            double amount = quantity * price;

            totalPrice += amount;

            canvas.drawText(String.valueOf(i + 1), 40, yPosition, textPaint);
            canvas.drawText(name, 80, yPosition, textPaint);
            canvas.drawText(quantityStr, 320, yPosition, textPaint);
            canvas.drawText("₹ " + formatPrice(price), 380, yPosition, textPaint);  // Formatted price
            canvas.drawText("₹ " + formatPrice(amount), 480, yPosition, textPaint);  // Formatted total price

            yPosition += 20;

            // Check if warranty is selected for this item and store details
            RadioGroup warrantyGroup = warrantyGroups.get(i);
            if (warrantyGroup.getCheckedRadioButtonId() != -1) {
                RadioButton selectedWarranty = findViewById(warrantyGroup.getCheckedRadioButtonId());
                if (selectedWarranty.getText().toString().equals("Yes")) {
                    String warrantyDuration = warrantyValues.get(i).getText().toString();
                    String warrantyUnit = warrantySpinners.get(i).getSelectedItem().toString();
                    warrantyDetailsList.add(name + " has " + warrantyDuration + " " + warrantyUnit + " warranty starting from " + selectedDate);
                }
            }
        }

        // Total section
        textPaint.setFakeBoldText(true);
        canvas.drawText("Total", 380, yPosition + 20, textPaint);
        canvas.drawText("₹ " + formatPrice(totalPrice), 480, yPosition + 20, textPaint);

        yPosition += 60;

        // Display all warranty details after the total
        if (!warrantyDetailsList.isEmpty()) {
            canvas.drawText("Warranty Details", 40, yPosition + 20, textPaint);
            yPosition += 40;
            textPaint.setFakeBoldText(false);
            for (String warrantyDetail : warrantyDetailsList) {
                canvas.drawText(warrantyDetail, 40, yPosition + 20, textPaint);
                yPosition += 20;
            }
        }

        // Display "Digitally signed by: Sharath Kumar" on the right side
        textPaint.setTextSize(12);
        textPaint.setFakeBoldText(true);
        canvas.drawText("Digitally signed by: Sharath Kumar", 350, yPosition + 60, textPaint);

        // Finish the page
        pdfDocument.finishPage(page);

        // Generate the file name in the format: CustomerName_Date_SystemTime.pdf
        long currentTime = System.currentTimeMillis();
        String fileName = customerName.getText().toString() + "_" + selectedDate + "_" + currentTime + ".pdf";

        // Save the document to external storage
        File folder = getStorageDir();
        File file = new File(folder, fileName);
        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "Invoice Generated", Toast.LENGTH_SHORT).show();
            viewPdf(file);
            uploadPdfToFirebase(file, fileName, invoiceNumber);  // Upload PDF to Firebase Storage with invoiceNumber as folder
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        // Close the document
        pdfDocument.close();
        return invoiceNumber;  // Return the generated invoice number
    }



    // Method to upload the generated PDF to Firebase Storage
    private void uploadPdfToFirebase(File file, String fileName, int invoiceNumber) {
        Uri fileUri = Uri.fromFile(file);
        // Create folder with invoice number and store the file inside it
        StorageReference pdfRef = storageRef.child("bills/" + invoiceNumber + "/" + fileName);
        UploadTask uploadTask = pdfRef.putFile(fileUri);

        uploadTask.addOnSuccessListener(taskSnapshot -> Log.d("Firebase", "PDF uploaded successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to upload PDF: " + e.getMessage()));
    }

    // Method to store bill details in Firebase
    private void storeBillInFirebase(int invoiceNumber, String fileName) {
        // Create a map to store the bill data
        Map<String, Object> billData = new HashMap<>();
        billData.put("customerName", customerName.getText().toString());
        billData.put("phoneNumber", phoneNumber.getText().toString());
        billData.put("dateOfPurchase", selectedDate);
        billData.put("totalPrice", formatPrice(calculateTotalPrice()));  // Store total price

        // Create an ArrayList to store item details
        ArrayList<Map<String, Object>> itemsList = new ArrayList<>();

        for (int i = 0; i < itemCount; i++) {
            Map<String, Object> itemDetails = new HashMap<>();
            itemDetails.put("itemName", itemNames.get(i).getText().toString());
            itemDetails.put("quantity", itemQuantities.get(i).getText().toString());
            itemDetails.put("price", itemPrices.get(i).getText().toString());

            RadioGroup warrantyGroup = warrantyGroups.get(i);
            if (warrantyGroup.getCheckedRadioButtonId() != -1) {
                RadioButton selectedWarranty = findViewById(warrantyGroup.getCheckedRadioButtonId());
                if (selectedWarranty.getText().toString().equals("Yes")) {
                    String warrantyDuration = warrantyValues.get(i).getText().toString();
                    String warrantyUnit = warrantySpinners.get(i).getSelectedItem().toString();
                    itemDetails.put("warranty", warrantyDuration + " " + warrantyUnit);
                } else {
                    itemDetails.put("warranty", "No Warranty");
                }
            }
            itemsList.add(itemDetails);
        }

        // Add the item list to the bill data
        billData.put("items", itemsList);

        // Push the data to Firebase under the "bill" node using invoiceNumber as the key
        billRef.child(String.valueOf(invoiceNumber)).setValue(billData)
                .addOnSuccessListener(aVoid -> Log.d("Firebase", "Bill data saved successfully"))
                .addOnFailureListener(e -> Log.e("Firebase", "Failed to save bill data: " + e.getMessage()));
    }

    // Calculate total price for all items
    private double calculateTotalPrice() {
        double totalPrice = 0.0;
        for (int i = 0; i < itemCount; i++) {
            String quantityStr = itemQuantities.get(i).getText().toString();
            String priceStr = itemPrices.get(i).getText().toString();
            int quantity = Integer.parseInt(quantityStr);
            double price = Double.parseDouble(priceStr);
            totalPrice += (quantity * price);
        }
        return totalPrice;
    }

    // Method to view the PDF
    private void viewPdf(File file) {
        Uri fileUri = FileProvider.getUriForFile(this, "com.ecom.squarecomputers.fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(fileUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }

    // Method to clear all input fields and dynamically generated components
    private void clearAllFields() {
        customerName.setText("");
        phoneNumber.setText("");
        dateOfPurchase.setText("");
        numberOfItems.setText("");
        itemsLayout.removeAllViews();  // Clear all dynamically added views
        itemNames.clear();
        itemQuantities.clear();
        itemPrices.clear();
        warrantyGroups.clear();
        warrantySpinners.clear();
        warrantyValues.clear();
    }

    // Method to get storage directory (Handles Scoped Storage for Android 10+)
    private File getStorageDir() {
        File folder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Scoped Storage
            folder = new File(getExternalFilesDir(null), "Generated_Bill");
        } else {
            // Legacy storage for devices below Android 10
            folder = new File(Environment.getExternalStorageDirectory(), "Generated_Bill");
        }
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return folder;
    }

    // Method to check storage permission
    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // No need to request permission for Android 10 and above
            return true;
        } else {
            int result = ContextCompat.checkSelfPermission(GenerateBill.this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
            return result == PackageManager.PERMISSION_GRANTED;
        }
    }

    // Method to request storage permission
    private void requestPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                Toast.makeText(this, "Storage permission is required to save the PDF.", Toast.LENGTH_LONG).show();
            }
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
        }
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
