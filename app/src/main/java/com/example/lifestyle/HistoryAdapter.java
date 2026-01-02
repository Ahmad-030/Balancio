package com.balancio.lifestyle.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.balancio.lifestyle.R;
import com.balancio.lifestyle.models.HistoryEntry;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private Context context;
    private List<HistoryEntry> entries;
    private OnDeleteListener deleteListener;

    public interface OnDeleteListener {
        void onDelete(int position);
    }

    public HistoryAdapter(Context context, List<HistoryEntry> entries, OnDeleteListener deleteListener) {
        this.context = context;
        this.entries = entries;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryEntry entry = entries.get(position);

        holder.tvType.setText(entry.getType());
        holder.tvDescription.setText(entry.getDescription());
        holder.tvTimestamp.setText(formatTimestamp(entry.getTimestamp()));

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private String formatTimestamp(String timestamp) {
        try {
            String[] parts = timestamp.split(" ");
            if (parts.length == 2) {
                return parts[0] + " at " + parts[1].substring(0, 5);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return timestamp;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDescription, tvTimestamp;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvHistoryType);
            tvDescription = itemView.findViewById(R.id.tvHistoryDescription);
            tvTimestamp = itemView.findViewById(R.id.tvHistoryTimestamp);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }
    }
}