package com.nhom7.library.ui;

import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom7.library.R;

/** Gom 3 view của layout view_list.xml (danh sách, chữ trống, vòng tải) cho gọn code fragment. */
public class ListUi {
    public final RecyclerView recyclerView;
    private final TextView tvEmpty;
    private final ProgressBar progress;

    public ListUi(View root, RecyclerView.Adapter<?> adapter) {
        recyclerView = root.findViewById(R.id.recyclerView);
        tvEmpty = root.findViewById(R.id.tvEmpty);
        progress = root.findViewById(R.id.progress);
        recyclerView.setLayoutManager(new LinearLayoutManager(root.getContext()));
        recyclerView.setAdapter(adapter);
    }

    public void showLoading() {
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
    }

    public void showResult(int itemCount) {
        progress.setVisibility(View.GONE);
        tvEmpty.setVisibility(itemCount == 0 ? View.VISIBLE : View.GONE);
    }
}
