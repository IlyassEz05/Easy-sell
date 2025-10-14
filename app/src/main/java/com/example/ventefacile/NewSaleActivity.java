package com.example.ventefacile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewSaleActivity extends AppCompatActivity {
    private RecyclerView salesRecyclerView;
    private SaleAdapter saleAdapter;
    private List<Sale> saleList = new ArrayList<>();
    private DatabaseReference salesRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_sale);
        setTitle("Nouvelle vente");

        salesRecyclerView = findViewById(R.id.salesRecyclerView);
        salesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        saleAdapter = new SaleAdapter(saleList);
        salesRecyclerView.setAdapter(saleAdapter);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        salesRef = FirebaseDatabase.getInstance().getReference()
                .child("ventes").child(currentUser.getUid());

        findViewById(R.id.addSaleButton).setOnClickListener(v -> showAddSaleDialog());
        findViewById(R.id.backToHomeButton).setOnClickListener(v -> {
            finish();
        });
        listenForSales();
    }

    private void listenForSales() {
        salesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                saleList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Sale sale = child.getValue(Sale.class);
                    if (sale != null) saleList.add(sale);
                }
                saleAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(NewSaleActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddSaleDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_sale, null);
        EditText clientNameInput = dialogView.findViewById(R.id.clientNameInput);
        EditText productInput = dialogView.findViewById(R.id.productInput);
        EditText quantityInput = dialogView.findViewById(R.id.quantityInput);
        EditText priceInput = dialogView.findViewById(R.id.priceInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Nouvelle vente")
                .setView(dialogView)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String clientName = clientNameInput.getText().toString().trim();
                String product = productInput.getText().toString().trim();
                String quantityStr = quantityInput.getText().toString().trim();
                String priceStr = priceInput.getText().toString().trim();
                boolean valid = true;
                if (TextUtils.isEmpty(clientName)) {
                    clientNameInput.setError("Obligatoire");
                    valid = false;
                }
                if (TextUtils.isEmpty(product)) {
                    productInput.setError("Obligatoire");
                    valid = false;
                }
                if (TextUtils.isEmpty(quantityStr)) {
                    quantityInput.setError("Obligatoire");
                    valid = false;
                }
                if (TextUtils.isEmpty(priceStr)) {
                    priceInput.setError("Obligatoire");
                    valid = false;
                }
                if (!valid) return;
                int quantity = Integer.parseInt(quantityStr);
                double price = Double.parseDouble(priceStr);
                addSaleToFirebase(clientName, product, quantity, price);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void addSaleToFirebase(String clientName, String product, int quantity, double price) {
        String saleId = salesRef.push().getKey();
        if (saleId == null) return;
        Map<String, Object> sale = new HashMap<>();
        sale.put("id", saleId);
        sale.put("client_nom", clientName);
        sale.put("produit", product);
        sale.put("quantite", quantity);
        sale.put("prix_unitaire", price);
        sale.put("total", quantity * price);
        sale.put("date", System.currentTimeMillis());
        salesRef.child(saleId).setValue(sale)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Vente ajoutée", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur d'ajout", Toast.LENGTH_SHORT).show());
    }

    // Classe modèle Vente
    public static class Sale {
        public String id;
        public String client_nom;
        public String produit;
        public int quantite;
        public double prix_unitaire;
        public double total;
        public long date;
        public Sale() {}
    }

    // Adaptateur RecyclerView pour afficher les ventes
    public static class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {
        private final List<Sale> sales;
        public SaleAdapter(List<Sale> sales) { this.sales = sales; }
        @NonNull
        @Override
        public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new SaleViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
            Sale sale = sales.get(position);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text1)).setText(sale.client_nom + " - " + sale.produit);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text2)).setText("Qté: " + sale.quantite + " | Total: " + sale.total);
        }
        @Override
        public int getItemCount() { return sales.size(); }
        static class SaleViewHolder extends RecyclerView.ViewHolder {
            public SaleViewHolder(@NonNull View itemView) { super(itemView); }
        }
    }
} 