package com.nhom7.library.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;
import com.nhom7.library.R;
import com.nhom7.library.adapter.BorrowAdapter;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.repository.BorrowRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.ui.ListUi;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.FineCalculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý mượn trả: Chờ duyệt / Đang mượn / Quá hạn / Đã trả.
 * TODO (Người 4): tìm phiếu theo tên độc giả, gia hạn, báo mất sách.
 */
public class BorrowManageFragment extends Fragment {
    private static final int TAB_PENDING = 0, TAB_BORROWING = 1, TAB_OVERDUE = 2, TAB_RETURNED = 3;

    private final BorrowRepository borrowRepository = new BorrowRepository();
    private final List<Borrow> allBorrows = new ArrayList<>();
    private BorrowAdapter adapter;
    private ListUi listUi;
    private TabLayout tabLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tab_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new BorrowAdapter(true, new BorrowAdapter.OnBorrowActionListener() {
            @Override
            public void onApprove(Borrow borrow) {
                borrowRepository.approve(borrow, resultCallback("Đã duyệt. Hạn trả: "
                        + Constants.BORROW_DAYS + " ngày"));
            }

            @Override
            public void onReject(Borrow borrow) {
                confirm("Từ chối yêu cầu mượn \"" + borrow.getBookTitle() + "\" của " + borrow.getUserName() + "?",
                        () -> borrowRepository.reject(borrow, resultCallback("Đã từ chối")));
            }

            @Override
            public void onReturn(Borrow borrow) {
                confirmReturn(borrow);
            }
        });
        listUi = new ListUi(view, adapter);

        tabLayout = view.findViewById(R.id.tabLayout);
        tabLayout.setTabMode(TabLayout.MODE_SCROLLABLE);
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_pending));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_borrowing));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_overdue));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_returned));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBorrows();
    }

    private void loadBorrows() {
        listUi.showLoading();
        borrowRepository.getAllBorrows(DataCallback.of(borrows -> {
            if (!isAdded()) return;
            allBorrows.clear();
            allBorrows.addAll(borrows);
            showTab();
        }, this::toast));
    }

    private void showTab() {
        int tab = tabLayout.getSelectedTabPosition();
        List<Borrow> result = new ArrayList<>();
        for (Borrow b : allBorrows) {
            boolean match;
            if (tab == TAB_PENDING) match = Constants.STATUS_PENDING.equals(b.getStatus());
            else if (tab == TAB_BORROWING) match = Constants.STATUS_BORROWING.equals(b.getStatus()) && !b.isOverdue();
            else if (tab == TAB_OVERDUE) match = b.isOverdue();
            else match = Constants.STATUS_RETURNED.equals(b.getStatus());
            if (match) result.add(b);
        }
        adapter.setData(result);
        listUi.showResult(result.size());
    }

    private void confirmReturn(Borrow borrow) {
        long now = System.currentTimeMillis();
        long lateDays = FineCalculator.lateDays(borrow.getDueDate(), now);
        String message = "Xác nhận " + borrow.getUserName() + " đã trả \"" + borrow.getBookTitle() + "\"?";
        if (lateDays > 0) {
            message += "\n\nTrễ " + lateDays + " ngày, tiền phạt: "
                    + FineCalculator.formatMoney(FineCalculator.calculateFine(borrow.getDueDate(), now));
        }
        confirm(message, () -> borrowRepository.returnBook(borrow, DataCallback.of(fine -> {
            toast(fine > 0 ? "Đã trả sách. Thu phạt " + FineCalculator.formatMoney(fine) : "Đã trả sách");
            loadBorrows();
        }, this::toast)));
    }

    private <T> DataCallback<T> resultCallback(String successMessage) {
        return DataCallback.of(v -> {
            toast(successMessage);
            loadBorrows();
        }, message -> {
            toast(message);
            loadBorrows();
        });
    }

    private void confirm(String message, Runnable onYes) {
        new AlertDialog.Builder(requireContext())
                .setMessage(message)
                .setPositiveButton("Đồng ý", (d, w) -> onYes.run())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void toast(String message) {
        if (!isAdded()) return;
        listUi.showResult(adapter.getItemCount());
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
