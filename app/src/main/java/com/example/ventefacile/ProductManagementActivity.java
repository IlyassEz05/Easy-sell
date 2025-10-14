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

public class ProductManagementActivity extends AppCompatActivity {
    private RecyclerView productsRecyclerView;
    private ProductAdapter productAdapter;
    private List<Product> productList = new ArrayList<>();
    private DatabaseReference productsRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_management);
        setTitle("Gestion des produits");

        productsRecyclerView = findViewById(R.id.productsRecyclerView);
        productsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(productList);
        productsRecyclerView.setAdapter(productAdapter);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        productsRef = FirebaseDatabase.getInstance().getReference()
                .child("produits").child(currentUser.getUid());

        findViewById(R.id.addProductButton).setOnClickListener(v -> showAddProductDialog());
        findViewById(R.id.backToHomeButton).setOnClickListener(v -> finish());
        listenForProducts();
    }

    private void listenForProducts() {
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) productList.add(product);
                }
                productAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductManagementActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddProductDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null);
        EditText nameInput = dialogView.findViewById(R.id.productNameInput);
        EditText priceInput = dialogView.findViewById(R.id.productPriceInput);
        EditText stockInput = dialogView.findViewById(R.id.productStockInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajouter un produit")
                .setView(dialogView)
                .setPositiveButton("Ajouter", null)
                .setNegativeButton("Annuler", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = nameInput.getText().toString().trim();
                String priceStr = priceInput.getText().toString().trim();
                String stockStr = stockInput.getText().toString().trim();
                if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr)) {
                    nameInput.setError("Nom obligatoire");
                    priceInput.setError("Prix obligatoire");
                    return;
                }
                double price = Double.parseDouble(priceStr);
                int stock = TextUtils.isEmpty(stockStr) ? 0 : Integer.parseInt(stockStr);
                addProductToFirebase(name, price, stock);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void addProductToFirebase(String name, double price, int stock) {
        String productId = productsRef.push().getKey();
        if (productId == null) return;
        Map<String, Object> product = new HashMap<>();
        product.put("id", productId);
        product.put("nom", name);
        product.put("prix_unitaire", price);
        product.put("stock", stock);
        productsRef.child(productId).setValue(product)
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Produit ajouté", Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(this, "Erreur d'ajout", Toast.LENGTH_SHORT).show());
    }

    // Classe modèle Produit
    public static class Product {
        public String id;
        public String nom;
        public double prix_unitaire;
        public int stock;
        public Product() {}
    }

    // Adaptateur RecyclerView pour afficher les produits
    public static class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
        private final List<Product> products;
        public ProductAdapter(List<Product> products) { this.products = products; }
        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ProductViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            Product product = products.get(position);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text1)).setText(product.nom);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text2)).setText("Prix: " + product.prix_unitaire + " | Stock: " + product.stock);
        }
        @Override
        public int getItemCount() { return products.size(); }
        static class ProductViewHolder extends RecyclerView.ViewHolder {
            public ProductViewHolder(@NonNull View itemView) { super(itemView); }
        }
    }
} 