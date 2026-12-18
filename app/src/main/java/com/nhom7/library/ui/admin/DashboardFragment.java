package com.nhom7.library.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nhom7.library.R;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.BorrowRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.repository.UserRepository;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.FineCalculator;
import com.nhom7.library.utils.SeedData;
import com.nhom7.library.utils.Session;

/**
 * Thống kê nhanh cho thủ thư.
 * TODO (Người 5): biểu đồ lượt mượn theo tháng (thư viện MPAndroidChart), top 5 sách mượn nhiều.
 */
public class DashboardFragment extends Fragment {
    private TextView tvTotalBooks, tvTotalReaders, tvBorrowing, tvOverdue, tvPending, tvFines;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ((TextView) view.findViewById(R.id.tvGreeting))
                .setText("Xin chào thủ thư " + Session.getCurrentUser().getName());
        tvTotalBooks = view.findViewById(R.id.tvTotalBooks);
        tvTotalReaders = view.findViewById(R.id.tvTotalReaders);
        tvBorrowing = view.findViewById(R.id.tvBorrowing);
        tvOverdue = view.findViewById(R.id.tvOverdue);
        tvPending = view.findViewById(R.id.tvPending);
        tvFines = view.findViewById(R.id.tvFines);

        view.findViewById(R.id.btnSeed).setOnClickListener(v -> SeedData.seed(DataCallback.of(count -> {
            toast("Đã tạo " + count + " cuốn sách mẫu");
            loadStats();
        }, this::toast)));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        new BookRepository().getAllBooks(DataCallback.of(books -> {
            if (isAdded()) tvTotalBooks.setText(String.valueOf(books.size()));
        }, this::toast));
        new UserRepository().getAllReaders(DataCallback.of(users -> {
            if (isAdded()) tvTotalReaders.setText(String.valueOf(users.size()));
        }, this::toast));
        new BorrowRepository().getAllBorrows(DataCallback.of(borrows -> {
            if (!isAdded()) return;
            int borrowing = 0, overdue = 0, pending = 0;
            long fines = 0;
            for (Borrow b : borrows) {
                if (Constants.STATUS_BORROWING.equals(b.getStatus())) borrowing++;
                if (b.isOverdue()) overdue++;
                if (Constants.STATUS_PENDING.equals(b.getStatus())) pending++;
                fines += b.getFine();
            }
            tvBorrowing.setText(String.valueOf(borrowing));
            tvOverdue.setText(String.valueOf(overdue));
            tvPending.setText(String.valueOf(pending));
            tvFines.setText(FineCalculator.formatMoney(fines));
        }, this::toast));
    }

    private void toast(String message) {
        if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
