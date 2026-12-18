package com.nhom7.library.ui.reader;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;
import com.nhom7.library.R;
import com.nhom7.library.adapter.BorrowAdapter;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.repository.BorrowRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.ui.ListUi;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Sách của tôi: Đang mượn / Chờ duyệt / Lịch sử.
 * TODO (Người 5): nút "Gia hạn" cho sách đang mượn, hủy yêu cầu đang chờ duyệt.
 */
public class MyBooksFragment extends Fragment {
    private static final int TAB_BORROWING = 0, TAB_PENDING = 1, TAB_HISTORY = 2;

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
        adapter = new BorrowAdapter(false, null);
        listUi = new ListUi(view, adapter);

        tabLayout = view.findViewById(R.id.tabLayout);
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_borrowing));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_pending));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_history));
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
        listUi.showLoading();
        borrowRepository.getBorrowsByUser(Session.getCurrentUser().getUid(), DataCallback.of(borrows -> {
            if (!isAdded()) return;
            allBorrows.clear();
            allBorrows.addAll(borrows);
            showTab();
        }, message -> {
            if (!isAdded()) return;
            listUi.showResult(0);
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }));
    }

    private void showTab() {
        int tab = tabLayout.getSelectedTabPosition();
        List<Borrow> result = new ArrayList<>();
        for (Borrow b : allBorrows) {
            String s = b.getStatus();
            boolean match;
            if (tab == TAB_BORROWING) match = Constants.STATUS_BORROWING.equals(s);
            else if (tab == TAB_PENDING) match = Constants.STATUS_PENDING.equals(s);
            else match = Constants.STATUS_RETURNED.equals(s) || Constants.STATUS_REJECTED.equals(s);
            if (match) result.add(b);
        }
        adapter.setData(result);
        listUi.showResult(result.size());
    }
}
