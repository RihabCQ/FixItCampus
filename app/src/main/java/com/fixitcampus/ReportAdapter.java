package com.fixitcampus;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Simple RecyclerView adapter to display incident reports as rounded cards.
 */
public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    private final Context context;
    private List<Report> reports;
    private final OnReportClickListener listener;

    public ReportAdapter(Context context, List<Report> reports, OnReportClickListener listener) {
        this.context = context;
        this.reports = reports;
        this.listener = listener;
    }

    public void updateList(List<Report> newList) {
        this.reports = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report r = reports.get(position);
        holder.tvTitle.setText(r.getTitle());
        holder.tvLocation.setText(r.getBuilding() + " • " + r.getRoom());
        holder.tvCategory.setText(r.getCategory());
        holder.tvDate.setText(r.getCreatedAt());
        holder.tvSupport.setText("+1 (" + r.getSupportCount() + ")");

        UiHelper.styleStatusBadge(context, holder.tvStatus, r.getStatus());
        UiHelper.stylePriorityIndicator(context, holder.tvPriority, r.getPriority());
        UiHelper.loadReportImage(holder.ivThumb, r.getPhotoPath());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReportClick(r);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reports != null ? reports.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvStatus, tvPriority, tvTitle, tvLocation, tvCategory, tvDate, tvSupport;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivReportThumb);
            tvStatus = itemView.findViewById(R.id.tvReportStatus);
            tvPriority = itemView.findViewById(R.id.tvReportPriority);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvLocation = itemView.findViewById(R.id.tvReportLocation);
            tvCategory = itemView.findViewById(R.id.tvReportCategory);
            tvDate = itemView.findViewById(R.id.tvReportDate);
            tvSupport = itemView.findViewById(R.id.tvSupportCount);
        }
    }
}
