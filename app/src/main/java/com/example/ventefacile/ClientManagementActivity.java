
package com.example.ventefacile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.util.*;

public class ClientManagementActivity extends AppCompatActivity {
    private RecyclerView clientsRecyclerView;
    private ClientAdapter clientAdapter;
    private List<Client> clientList = new ArrayList<>();
    private DatabaseReference clientsRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_management);
        setTitle("Gestion des clients");

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        clientsRef = FirebaseDatabase.getInstance().getReference("clients").child(currentUser.getUid());

        clientsRecyclerView = findViewById(R.id.clientsRecyclerView);
        clientsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        clientAdapter = new ClientAdapter(clientList, new ClientAdapter.OnClientActionListener() {
            @Override
            public void onEdit(Client client) {
                showEditClientDialog(client);
            }

            @Override
            public void onDelete(Client client) {
                showDeleteClientDialog(client);
            }
        });
        clientsRecyclerView.setAdapter(clientAdapter);

        findViewById(R.id.addClientButton).setOnClickListener(v -> showAddClientDialog());
        findViewById(R.id.backToHomeButton).setOnClickListener(v -> finish());

        listenForClients();
    }

    private void listenForClients() {
        clientsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                clientList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Client client = child.getValue(Client.class);
                    if (client != null) clientList.add(client);
                }
                clientAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ClientManagementActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddClientDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_client, null);
        EditText nameInput = dialogView.findViewById(R.id.clientNameInput);
        EditText phoneInput = dialogView.findViewById(R.id.clientPhoneInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter un client")
                .setView(dialogView)
                .setPositiveButton("Ajouter", null)
                .setNegativeButton("Annuler", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = nameInput.getText().toString().trim();
                String phone = phoneInput.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    nameInput.setError("Le nom est obligatoire");
                    return;
                }

                addClientToFirebase(name, phone);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void addClientToFirebase(String name, String phone) {
        String clientId = clientsRef.push().getKey();
        if (clientId == null) return;
        Map<String, Object> client = new HashMap<>();
        client.put("id", clientId);
        client.put("nom", name);
        client.put("telephone", phone);
        clientsRef.child(clientId).setValue(client)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Client ajouté", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur d'ajout", Toast.LENGTH_SHORT).show());
    }

    private void showEditClientDialog(Client client) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_client, null);
        EditText nameInput = dialogView.findViewById(R.id.clientNameInput);
        EditText phoneInput = dialogView.findViewById(R.id.clientPhoneInput);
        nameInput.setText(client.nom);
        phoneInput.setText(client.telephone);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Modifier le client")
                .setView(dialogView)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = nameInput.getText().toString().trim();
                String phone = phoneInput.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    nameInput.setError("Le nom est obligatoire");
                    return;
                }

                updateClientInFirebase(client.id, name, phone);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void updateClientInFirebase(String clientId, String name, String phone) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("nom", name);
        updates.put("telephone", phone);
        clientsRef.child(clientId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Client modifié", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur de modification", Toast.LENGTH_SHORT).show());
    }

    private void showDeleteClientDialog(Client client) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le client")
                .setMessage("Voulez-vous vraiment supprimer ce client ?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteClientFromFirebase(client.id))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteClientFromFirebase(String clientId) {
        clientsRef.child(clientId).removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Client supprimé", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur de suppression", Toast.LENGTH_SHORT).show());
    }

    public static class Client {
        public String id;
        public String nom;
        public String telephone;
        public Client() {}
    }
}
