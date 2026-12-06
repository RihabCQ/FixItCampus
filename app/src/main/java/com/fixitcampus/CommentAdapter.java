package com.fixitcampus;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Simple RecyclerView adapter for report comments.
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {

    private final Context context;
    private List<Comment> comments;

    public CommentAdapter(Context context, List<Comment> comments) {
        this.context = context;
        this.comments = comments;
    }

    public void updateList(List<Comment> newList) {
        this.comments = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment cm = comments.get(position);
        String authorLabel = cm.getUserName();
        if ("TECHNICIAN".equals(cm.getUserRole())) {
            authorLabel += " (Technicien)";
        } else if ("ADMIN".equals(cm.getUserRole())) {
            authorLabel += " (Admin)";
        }
        holder.tvAuthor.setText(authorLabel);
        holder.tvDate.setText(cm.getCreatedAt());
        holder.tvText.setText(cm.getText());
    }

    @Override
    public int getItemCount() {
        return comments != null ? comments.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvDate, tvText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthor = itemView.findViewById(R.id.tvCommentAuthor);
            tvDate = itemView.findViewById(R.id.tvCommentDate);
            tvText = itemView.findViewById(R.id.tvCommentText);
        }
    }
}
