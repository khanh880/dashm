package com.example.dash;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.BloodRequest;

import java.util.List;

public class BloodTrackingAdapter extends RecyclerView.Adapter<BloodTrackingAdapter.ViewHolder> {

    private Context context;
    private List<BloodRequest> bloodRequests;
    private SQLiteHelper dbHelper;
    private OnStatusUpdateListener listener;

    public interface OnStatusUpdateListener {
        void onStatusUpdated();
    }

    public BloodTrackingAdapter(Context context, List<BloodRequest> bloodRequests) {
        this.context = context;
        this.bloodRequests = bloodRequests;
        this.dbHelper = new SQLiteHelper(context);
    }

    public void setOnStatusUpdateListener(OnStatusUpdateListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_tracking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodRequest request = bloodRequests.get(position);

        holder.txtPatientName.setText(request.getPatientName());
        holder.txtBloodType.setText("Nhóm máu: " + request.getBloodType());
        holder.txtQuantity.setText("Số lượng: " + request.getQuantity() + " túi");

        // Hiển thị mức độ ưu tiên với màu sắc
        String priority = request.getPriorityStatus();
        holder.txtPriorityStatus.setText("Mức độ: " + priority);
        if (priority != null) {
            if (priority.equals("Cực kỳ khẩn cấp")) {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#D32F2F"));
            } else if (priority.equals("Khẩn cấp")) {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#FF5722"));
            } else {
                holder.txtPriorityStatus.setTextColor(Color.parseColor("#4CAF50"));
            }
        }

        // Hiển thị trạng thái xử lý với màu sắc
        String process = request.getProcessStatus();
        holder.txtProcessStatus.setText("Trạng thái: " + process);
        if (process != null) {
            if (process.equals("Hoàn thành")) {
                holder.txtProcessStatus.setTextColor(Color.parseColor("#4CAF50")); // Xanh
            } else if (process.equals("Đang xử lý")) {
                holder.txtProcessStatus.setTextColor(Color.parseColor("#FF9800")); // Cam
            } else if (process.equals("Đã tìm được người hiến")) {
                holder.txtProcessStatus.setTextColor(Color.parseColor("#2196F3")); // Xanh dương
            } else {
                holder.txtProcessStatus.setTextColor(Color.parseColor("#757575")); // Xám
            }
        }

        // Hiển thị ngày tạo
        String date = request.getCreatedDate();
        if (date != null && !date.isEmpty()) {
            holder.txtCreatedDate.setText("Ngày tạo: " + date);
        }

        // Xử lý nút cập nhật trạng thái
        holder.btnUpdateStatus.setOnClickListener(v -> {
            showStatusUpdateDialog(request);
        });
    }

    @Override
    public int getItemCount() {
        return bloodRequests.size();
    }

    // Hiển thị dialog chọn trạng thái mới
    private void showStatusUpdateDialog(BloodRequest request) {
        String[] statuses = {
                "Đang chờ",
                "Đang xử lý",
                "Đã tìm được người hiến",
                "Hoàn thành",
                "Đã hủy"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Cập nhật trạng thái cho: " + request.getPatientName());
        builder.setItems(statuses, (dialog, which) -> {
            String newStatus = statuses[which];

            // Cập nhật vào database
            int result = dbHelper.updateProcessStatus(request.getId(), newStatus);

            if (result > 0) {
                Toast.makeText(context, "Đã cập nhật trạng thái thành: " + newStatus, Toast.LENGTH_SHORT).show();

                // Thông báo cho Activity load lại dữ liệu
                if (listener != null) {
                    listener.onStatusUpdated();
                }
            } else {
                Toast.makeText(context, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    public void updateList(List<BloodRequest> newList) {
        this.bloodRequests = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtPatientName, txtBloodType, txtQuantity;
        TextView txtPriorityStatus, txtProcessStatus, txtCreatedDate;
        Button btnUpdateStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPatientName = itemView.findViewById(R.id.txtPatientName);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtPriorityStatus = itemView.findViewById(R.id.txtPriorityStatus);
            txtProcessStatus = itemView.findViewById(R.id.txtProcessStatus);
            txtCreatedDate = itemView.findViewById(R.id.txtCreatedDate);
            btnUpdateStatus = itemView.findViewById(R.id.btnUpdateStatus);
        }
    }
}