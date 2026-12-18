package com.nhom7.library.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.nhom7.library.R;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.DateUtils;
import com.nhom7.library.utils.FineCalculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Hiển thị phiếu mượn.
 * - Độc giả (adminMode = false): chỉ xem.
 * - Thủ thư (adminMode = true): có nút Duyệt / Từ chối / Xác nhận trả.
 */
public class BorrowAdapter extends RecyclerView.Adapter<BorrowAdapter.ViewHolder> {

    public interface OnBorrowActionListener {
        void onApprove(Borrow borrow);

        void onReject(Borrow borrow);

        void onReturn(Borrow borrow);
    }

    private final List<Borrow> borrows = new ArrayList<>();
    private final boolean adminMode;
    private final OnBorrowActionListener listener;

    public BorrowAdapter(boolean adminMode, OnBorrowActionListener listener) {
        this.adminMode = adminMode;
        this.listener = listener;
    }

    public void setData(List<Borrow> data) {
        borrows.clear();
        borrows.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_borrow, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Borrow b = borrows.get(position);
        h.tvBookTitle.setText(b.getBookTitle());
        h.tvReader.setVisibility(adminMode ? View.VISIBLE : View.GONE);
        h.tvReader.setText("Độc giả: " + b.getUserName());
        h.tvDates.setText(buildDates(b));

        h.tvStatus.setText(b.getStatusText());
        h.tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(h.itemView.getContext(), statusColor(b))));

        long fine = Constants.STATUS_RETURNED.equals(b.getStatus())
                ? b.getFine()
                : (b.isOverdue() ? FineCalculator.calculateFine(b.getDueDate(), System.currentTimeMillis()) : 0);
        h.tvFine.setVisibility(fine > 0 ? View.VISIBLE : View.GONE);
        h.tvFine.setText((b.isOverdue() ? "Phạt dự kiến: " : "Đã phạt: ") + FineCalculator.formatMoney(fine));

        Glide.with(h.itemView)
                .load(b.getBookCoverUrl())
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .into(h.imgCover);

        bindActions(h, b);
    }

    private void bindActions(ViewHolder h, Borrow b) {
        h.layoutActions.setVisibility(View.GONE);
        if (!adminMode || listener == null) return;

        if (Constants.STATUS_PENDING.equals(b.getStatus())) {
            h.layoutActions.setVisibility(View.VISIBLE);
            h.btnPrimary.setText(R.string.btn_approve);
            h.btnPrimary.setOnClickListener(v -> listener.onApprove(b));
            h.btnSecondary.setVisibility(View.VISIBLE);
            h.btnSecondary.setText(R.string.btn_reject);
            h.btnSecondary.setOnClickListener(v -> listener.onReject(b));
        } else if (Constants.STATUS_BORROWING.equals(b.getStatus())) {
            h.layoutActions.setVisibility(View.VISIBLE);
            h.btnPrimary.setText(R.string.btn_confirm_return);
            h.btnPrimary.setOnClickListener(v -> listener.onReturn(b));
            h.btnSecondary.setVisibility(View.GONE);
        }
    }

    private static String buildDates(Borrow b) {
        if (Constants.STATUS_PENDING.equals(b.getStatus()) || Constants.STATUS_REJECTED.equals(b.getStatus())) {
            return "Ngày yêu cầu: " + DateUtils.format(b.getRequestDate());
        }
        String s = "Mượn: " + DateUtils.format(b.getBorrowDate()) + "  •  Hạn trả: " + DateUtils.format(b.getDueDate());
        if (b.getReturnDate() > 0) s += "\nĐã trả: " + DateUtils.format(b.getReturnDate());
        return s;
    }

    private static int statusColor(Borrow b) {
        if (b.isOverdue()) return R.color.status_overdue;
        String status = b.getStatus() == null ? "" : b.getStatus();
        switch (status) {
            case Constants.STATUS_PENDING:
                return R.color.status_pending;
            case Constants.STATUS_RETURNED:
                return R.color.status_returned;
            case Constants.STATUS_REJECTED:
                return R.color.status_rejected;
            default:
                return R.color.status_borrowing;
        }
    }

    @Override
    public int getItemCount() {
        return borrows.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgCover;
        final TextView tvBookTitle, tvReader, tvDates, tvFine, tvStatus;
        final View layoutActions;
        final Button btnPrimary, btnSecondary;

        ViewHolder(View v) {
            super(v);
            imgCover = v.findViewById(R.id.imgCover);
            tvBookTitle = v.findViewById(R.id.tvBookTitle);
            tvReader = v.findViewById(R.id.tvReader);
            tvDates = v.findViewById(R.id.tvDates);
            tvFine = v.findViewById(R.id.tvFine);
            tvStatus = v.findViewById(R.id.tvStatus);
            layoutActions = v.findViewById(R.id.layoutActions);
            btnPrimary = v.findViewById(R.id.btnPrimary);
            btnSecondary = v.findViewById(R.id.btnSecondary);
        }
    }
}
