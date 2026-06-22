package com.ecom.squarecomputers;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    // Declare the buttons
    Button buttonAddPC, buttonRemovePC, buttonAddComp, buttonRemoveComp, buttonEditPC, buttonGenerate, buttonAllBill, buttonEditComponent;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize the buttons by their ID
        buttonAddPC = findViewById(R.id.button_addPC);
        buttonRemovePC = findViewById(R.id.button_removePc);
        buttonAddComp = findViewById(R.id.button_addComp);
        buttonRemoveComp = findViewById(R.id.button_removeComp);
        buttonEditPC=findViewById(R.id.button_editPc);
        buttonGenerate=findViewById(R.id.button_generate);
        buttonAllBill=findViewById(R.id.button_viewBill);
        buttonEditComponent=findViewById(R.id.button_editComp);

        buttonAddComp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        // Set click listeners for the buttons to start corresponding activities
        buttonAllBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,ViewAllBills.class);
                startActivity(intent);
            }
        });
        buttonEditPC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this, editPc.class);
                startActivity(intent);
            }
        });
        buttonAddPC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start AddPCActivity
                Intent intent = new Intent(MainActivity.this, AddPCActivity.class);
                startActivity(intent);
            }
        });

        buttonRemovePC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start RemovePCActivity
                Intent intent = new Intent(MainActivity.this, RemovePCActivity.class);
                startActivity(intent);
            }
        });

        buttonAddComp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start AddComponentsActivity
                Intent intent=new Intent(MainActivity.this, Addcomponent.class);
                startActivity(intent);
            }
        });

        buttonRemoveComp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start RemoveComponentsActivity
                Intent intent = new Intent(MainActivity.this, RemoveComponentsActivity.class);
                startActivity(intent);
            }
        });
        buttonGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, GenerateBill.class);
                startActivity(intent);
            }
        });
    }
}
