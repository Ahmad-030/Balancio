package com.balancio.lifestyle.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.balancio.lifestyle.R;
import com.balancio.lifestyle.models.LifestyleItem;
import java.util.List;

public class LifestyleAdapter extends RecyclerView.Adapter<LifestyleAdapter.ViewHolder> {

    private Context context;
    private List<LifestyleItem> items;
    private OnItemActionListener completeListener;
    private OnItemActionListener deleteListener;

    public interface OnItemActionListener {
        void onAction(int position);
    }

    public LifestyleAdapter(Context context, List<LifestyleItem> items,
                            OnItemActionListener completeListener,
                            OnItemActionListener deleteListener) {
        this.context = context;
        this.items = items;
        this.completeListener = completeListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lifestyle, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LifestyleItem item = items.get(position);

        holder.tvType.setText(item.getType());
        holder.tvName.setText(item.getName());

        if (item.getDetails() != null && !item.getDetails().isEmpty()) {
            holder.tvDetails.setVisibility(View.VISIBLE);
            holder.tvDetails.setText(item.getDetails());
        } else {
            holder.tvDetails.setVisibility(View.GONE);
        }

        holder.btnComplete.setOnClickListener(v -> {
            if (completeListener != null) {
                completeListener.onAction(holder.getAdapterPosition());
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onAction(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvName, tvDetails;
        Button btnComplete, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvItemType);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}