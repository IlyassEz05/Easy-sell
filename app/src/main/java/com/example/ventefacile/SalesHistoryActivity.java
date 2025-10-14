package com.example.ventefacile;

import android.os.Bundle;
import android.view.ViewGroup;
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
import java.util.List;

public class SalesHistoryActivity extends AppCompatActivity {
    private RecyclerView historyRecyclerView;
    private SaleAdapter saleAdapter;
    private List<NewSaleActivity.Sale> saleList = new ArrayList<>();
    private DatabaseReference salesRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_history);
        setTitle("Historique des ventes");

        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        saleAdapter = new SaleAdapter(saleList);
        historyRecyclerView.setAdapter(saleAdapter);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        salesRef = FirebaseDatabase.getInstance().getReference()
                .child("ventes").child(currentUser.getUid());

        findViewById(R.id.backToHomeButton).setOnClickListener(v -> finish());
        listenForSales();
    }

    private void listenForSales() {
        salesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                saleList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    NewSaleActivity.Sale sale = child.getValue(NewSaleActivity.Sale.class);
                    if (sale != null) saleList.add(sale);
                }
                saleAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SalesHistoryActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Réutilisation de l'adaptateur de NewSaleActivity
    public static class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {
        private final List<NewSaleActivity.Sale> sales;
        public SaleAdapter(List<NewSaleActivity.Sale> sales) { this.sales = sales; }
        @NonNull
        @Override
        public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new SaleViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
            NewSaleActivity.Sale sale = sales.get(position);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text1)).setText(sale.client_nom + " - " + sale.produit);
            ((android.widget.TextView) holder.itemView.findViewById(android.R.id.text2)).setText("Qté: " + sale.quantite + " | Total: " + sale.total);
        }
        @Override
        public int getItemCount() { return sales.size(); }
        static class SaleViewHolder extends RecyclerView.ViewHolder {
            public SaleViewHolder(@NonNull android.view.View itemView) { super(itemView); }
        }
    }
} 