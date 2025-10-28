package com.example.dash;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.model.BloodRequest;

import java.util.List;

public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.ViewHolder> {

    private Context context;
    private List<BloodRequest> bloodRequests;
    private OnItemClickListener listener;

    // Interface để xử lý click
    public interface OnItemClickListener {
        void onItemClick(BloodRequest request);
    }

    public BloodRequestAdapter(Context context, List<BloodRequest> bloodRequests) {
        this.context = context;
        this.bloodRequests = bloodRequests;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodRequest request = bloodRequests.get(position);

        holder.txtPatientName.setText(request.getPatientName());
        holder.txtBloodType.setText("Nhóm máu: " + request.getBloodType());
        holder.txtQuantity.setText("Số lượng: " + request.getQuantity() + " túi");

        // Hiển thị trạng thái ưu tiên với màu sắc
        String priority = request.getPriorityStatus();
        holder.txtPriorityStatus.setText("Mức độ: " + priority);

        if (priority != null) {
            if (priority.equals("Cực kỳ khẩn cấp")) {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#D32F2F")); // Đỏ đậm
            } else if (priority.equals("Khẩn cấp")) {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#FF5722")); // Cam đỏ
            } else {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#4CAF50")); // Xanh lá
            }
        }

        // Hiển thị trạng thái xử lý
        String process = request.getProcessStatus();
        holder.txtProcessStatus.setText("Trạng thái: " + process);

        // Hiển thị ngày tạo
        String date = request.getCreatedDate();
        if (date != null && !date.isEmpty()) {
            holder.txtCreatedDate.setText("Ngày tạo: " + date);
            holder.txtCreatedDate.setVisibility(View.VISIBLE);
        } else {
            holder.txtCreatedDate.setVisibility(View.GONE);
        }

        // Xử lý click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bloodRequests.size();
    }

    // Cập nhật danh sách
    public void updateList(List<BloodRequest> newList) {
        this.bloodRequests = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtPatientName, txtBloodType, txtQuantity;
        TextView txtPriorityStatus, txtProcessStatus, txtCreatedDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPatientName = itemView.findViewById(R.id.txtPatientName);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtPriorityStatus = itemView.findViewById(R.id.txtPriorityStatus);
            txtProcessStatus = itemView.findViewById(R.id.txtProcessStatus);
            txtCreatedDate = itemView.findViewById(R.id.txtCreatedDate);
        }
    }
}