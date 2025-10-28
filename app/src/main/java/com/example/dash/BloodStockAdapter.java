package com.example.dash;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dash.model.BloodStock;
import java.util.List;

public class BloodStockAdapter extends RecyclerView.Adapter<BloodStockAdapter.ViewHolder> {

    private Context context;
    private List<BloodStock> stockList;
    private OnStockUpdateListener listener;

    public interface OnStockUpdateListener {
        void onUpdateStock(String bloodType, int quantityToAdd);
    }

    public BloodStockAdapter(Context context, List<BloodStock> stockList) {
        this.context = context;
        this.stockList = stockList;
    }

    public void setOnStockUpdateListener(OnStockUpdateListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodStock stock = stockList.get(position);

        holder.txtBloodType.setText(stock.getBloodType());
        holder.txtQuantity.setText(String.valueOf(stock.getQuantity()));

        // Xử lý nút tăng
        holder.btnIncrease.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUpdateStock(stock.getBloodType(), 1);
            }
        });

        // Xử lý nút giảm
        holder.btnDecrease.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUpdateStock(stock.getBloodType(), -1);
            }
        });
    }

    @Override
    public int getItemCount() {
        return stockList.size();
    }

    public void updateList(List<BloodStock> newList) {
        this.stockList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBloodType, txtQuantity;
        Button btnIncrease, btnDecrease;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
        }
    }
}