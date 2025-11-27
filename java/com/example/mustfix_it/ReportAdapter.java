package com.example.mustfix_it;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private final Context context;
    private final List<Report> reportList;

    public ReportAdapter(Context context, List<Report> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report report = reportList.get(position);

        holder.textViewCategory.setText(report.getCategory());
        holder.textViewLocation.setText(report.getLocation());
        holder.textViewTimestamp.setText(report.getTimestamp());
        holder.textViewStatus.setText(report.getStatus());
        holder.textViewUsername.setText("by " + report.getUsername()); // SET THE USERNAME

        Picasso.get()
                .load(report.getPhotoUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.mipmap.ic_launcher)
                .into(holder.imageViewReportPhoto);

        GradientDrawable statusBackground = (GradientDrawable) holder.textViewStatus.getBackground();
        switch (report.getStatus().toLowerCase()) {
            case "in progress":
                statusBackground.setColor(Color.parseColor("#FFC107"));
                break;
            case "resolved":
                statusBackground.setColor(Color.parseColor("#28A745"));
                break;
            case "new":
            default:
                statusBackground.setColor(Color.parseColor("#007BFF"));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewReportPhoto;
        TextView textViewCategory, textViewLocation, textViewTimestamp, textViewStatus, textViewUsername; // ADD USERNAME TEXTVIEW

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewReportPhoto = itemView.findViewById(R.id.imageViewReportPhoto);
            textViewCategory = itemView.findViewById(R.id.textViewCategory);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            textViewUsername = itemView.findViewById(R.id.textViewUsername); // FIND THE USERNAME TEXTVIEW
        }
    }
}