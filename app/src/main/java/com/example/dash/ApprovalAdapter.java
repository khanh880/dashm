package com.example.dash;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dash.database.SQLiteHelper;
import com.example.dash.model.ApprovalRequest;

import java.util.List;

public class ApprovalAdapter extends RecyclerView.Adapter<ApprovalAdapter.ViewHolder> {

    private Context context;
    private List<ApprovalRequest> approvalRequests;
    private SQLiteHelper dbHelper;
    private OnApprovalActionListener listener;

    public interface OnApprovalActionListener {
        void onActionCompleted();
    }

    public ApprovalAdapter(Context context, List<ApprovalRequest> approvalRequests) {
        this.context = context;
        this.approvalRequests = approvalRequests;
        this.dbHelper = new SQLiteHelper(context);
    }

    public void setOnApprovalActionListener(OnApprovalActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_approval_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ApprovalRequest request = approvalRequests.get(position);

        holder.txtPatientName.setText(request.getPatientName());
        holder.txtBloodType.setText("Nhóm máu: " + request.getBloodType());
        holder.txtQuantity.setText("Số lượng: " + request.getQuantity() + " túi");

        String priority = request.getPriorityStatus();
        holder.txtPriorityBadge.setText(priority != null ? priority.toUpperCase() : "BÌNH THƯỜNG");

        if (priority != null) {
            if (priority.equals("Cực kỳ khẩn cấp")) {
                holder.txtPriorityBadge.setBackgroundColor(Color.parseColor("#D32F2F"));
            } else if (priority.equals("Khẩn cấp")) {
                holder.txtPriorityBadge.setBackgroundColor(Color.parseColor("#FF5722"));
            } else {
                holder.txtPriorityBadge.setBackgroundColor(Color.parseColor("#4CAF50"));
            }
        }

        String date = request.getCreatedDate();
        if (date != null && !date.isEmpty()) {
            holder.txtCreatedDate.setText("Ngày tạo: " + date);
        }

        holder.btnApprove.setOnClickListener(v -> showApproveDialog(request));
        holder.btnReject.setOnClickListener(v -> showRejectDialog(request));
    }

    @Override
    public int getItemCount() {
        return approvalRequests.size();
    }

    private void showApproveDialog(ApprovalRequest request) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Phê duyệt yêu cầu");
        builder.setMessage("Bạn có chắc chắn muốn phê duyệt yêu cầu của bệnh nhân " +
                request.getPatientName() + "?");

        final EditText input = new EditText(context);
        input.setHint("Ghi chú (không bắt buộc)");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        builder.setPositiveButton("Phê duyệt", (dialog, which) -> {
            String note = input.getText().toString().trim();
            if (note.isEmpty()) {
                note = "Đã phê duyệt";
            }

            int result = dbHelper.approveBloodRequest(request.getId(), note);

            if (result > 0) {
                Toast.makeText(context, "Đã phê duyệt yêu cầu!", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onActionCompleted();
                }
            } else {
                Toast.makeText(context, "Phê duyệt thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showRejectDialog(ApprovalRequest request) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Từ chối yêu cầu");
        builder.setMessage("Vui lòng nhập lý do từ chối:");

        final EditText input = new EditText(context);
        input.setHint("Lý do từ chối (bắt buộc)");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        builder.setView(input);

        builder.setPositiveButton("Từ chối", (dialog, which) -> {
            String reason = input.getText().toString().trim();

            if (reason.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập lý do từ chối!", Toast.LENGTH_SHORT).show();
                return;
            }

            int result = dbHelper.rejectBloodRequest(request.getId(), reason);

            if (result > 0) {
                Toast.makeText(context, "Đã từ chối yêu cầu!", Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onActionCompleted();
                }
            } else {
                Toast.makeText(context, "Từ chối thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    public void updateList(List<ApprovalRequest> newList) {
        this.approvalRequests = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtPatientName, txtBloodType, txtQuantity;
        TextView txtPriorityBadge, txtCreatedDate;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPatientName = itemView.findViewById(R.id.txtPatientName);
            txtBloodType = itemView.findViewById(R.id.txtBloodType);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtPriorityBadge = itemView.findViewById(R.id.txtPriorityBadge);
            txtCreatedDate = itemView.findViewById(R.id.txtCreatedDate);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}