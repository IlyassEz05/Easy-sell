package com.example.ventefacile;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeFirebase();
        checkUserAuthentication();

        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> showLogoutDialog());

        Button newSaleButton = findViewById(R.id.newSaleButton);
        Button historyButton = findViewById(R.id.historyButton);
        Button productsButton = findViewById(R.id.productsButton);
        Button clientsButton = findViewById(R.id.clientsButton);

        newSaleButton.setOnClickListener(v -> navigateToNewSale());
        historyButton.setOnClickListener(v -> navigateToHistory());
        productsButton.setOnClickListener(v -> navigateToProducts());
        clientsButton.setOnClickListener(v -> navigateToClients());
    }

    private void initializeFirebase() {
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        currentUser = mAuth.getCurrentUser();
    }

    private void checkUserAuthentication() {
        if (currentUser == null) {
            navigateToLogin();
            return;
        }
        setupUI();
    }

    private void setupUI() {
        setTitle("VenteFacile");
        TextView welcomeText = findViewById(R.id.welcomeText);
        if (currentUser != null) {
            mDatabase.child("users").child(currentUser.getUid()).get().addOnSuccessListener(dataSnapshot -> {
                String name = "";
                if (dataSnapshot.child("name").getValue() != null) {
                    name = dataSnapshot.child("name").getValue().toString();
                }
                welcomeText.setText("Bienvenue, " + name + " !");
            }).addOnFailureListener(e -> {
                welcomeText.setText("Bienvenue !");
            });
        } else {
            welcomeText.setText("Bienvenue !");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        mAuth.signOut();
        navigateToLogin();
    }

    private void navigateToLogin() {
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Vérifier si l'utilisateur est toujours connecté
        if (mAuth.getCurrentUser() == null) {
            navigateToLogin();
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Déconnexion")
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setPositiveButton("Oui", (dialog, which) -> logout())
            .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
            .show();
    }

    private void navigateToNewSale() {
        startActivity(new Intent(this, NewSaleActivity.class));
    }

    private void navigateToHistory() {
        startActivity(new Intent(this, SalesHistoryActivity.class));
    }

    private void navigateToProducts() {
        startActivity(new Intent(this, ProductManagementActivity.class));
    }

    private void navigateToClients() {
        startActivity(new Intent(this, ClientManagementActivity.class));
    }
}