package com.fixitcampus;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Simple RecyclerView adapter for managing users in the Admin panel.
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserActionListener {
        void onChangeRole(User user);
        void onToggleActive(User user);
    }

    private final Context context;
    private List<User> users;
    private final OnUserActionListener listener;

    public UserAdapter(Context context, List<User> users, OnUserActionListener listener) {
        this.context = context;
        this.users = users;
        this.listener = listener;
    }

    public void updateList(List<User> newList) {
        this.users = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User u = users.get(position);
        holder.tvName.setText(u.getFullName());
        holder.tvEmail.setText(u.getEmail());
        holder.tvRole.setText(u.getRole());

        if (u.isActive()) {
            holder.tvActive.setText("Compte actif");
            holder.tvActive.setTextColor(ContextCompat.getColor(context, R.color.status_resolu));
            holder.btnToggleActive.setText("Désactiver");
        } else {
            holder.tvActive.setText("Compte désactivé");
            holder.tvActive.setTextColor(ContextCompat.getColor(context, R.color.status_rejete));
            holder.btnToggleActive.setText("Activer");
        }

        holder.btnChangeRole.setOnClickListener(v -> {
            if (listener != null) listener.onChangeRole(u);
        });

        holder.btnToggleActive.setOnClickListener(v -> {
            if (listener != null) listener.onToggleActive(u);
        });
    }

    @Override
    public int getItemCount() {
        return users != null ? users.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole, tvActive;
        Button btnChangeRole, btnToggleActive;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvEmail = itemView.findViewById(R.id.tvUserEmail);
            tvRole = itemView.findViewById(R.id.tvUserRole);
            tvActive = itemView.findViewById(R.id.tvUserActive);
            btnChangeRole = itemView.findViewById(R.id.btnChangeRole);
            btnToggleActive = itemView.findViewById(R.id.btnToggleActive);
        }
    }
}
