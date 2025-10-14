package com.example.ventefacile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ClientViewHolder> {
    private final List<ClientManagementActivity.Client> clients;
    private final OnClientActionListener listener;

    public interface OnClientActionListener {
        void onEdit(ClientManagementActivity.Client client);
        void onDelete(ClientManagementActivity.Client client);
    }

    public ClientAdapter(List<ClientManagementActivity.Client> clients, OnClientActionListener listener) {
        this.clients = clients;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ClientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClientViewHolder holder, int position) {
        ClientManagementActivity.Client client = clients.get(position);
        ((TextView) holder.itemView.findViewById(android.R.id.text1)).setText(client.nom);
        ((TextView) holder.itemView.findViewById(android.R.id.text2)).setText(client.telephone);

        holder.itemView.setOnLongClickListener(v -> {
            showPopupMenu(v, client);
            return true;
        });
    }

    private void showPopupMenu(View view, ClientManagementActivity.Client client) {
        PopupMenu popup = new PopupMenu(view.getContext(), view);
        popup.getMenu().add("Modifier");
        popup.getMenu().add("Supprimer");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Modifier")) {
                listener.onEdit(client);
            } else if (item.getTitle().equals("Supprimer")) {
                listener.onDelete(client);
            }
            return true;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return clients.size();
    }

    static class ClientViewHolder extends RecyclerView.ViewHolder {
        public ClientViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
