package com.nhom7.library.ui.reader;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom7.library.R;
import com.nhom7.library.adapter.BookAdapter;
import com.nhom7.library.model.Book;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.Session;

/**
 * Trang chủ độc giả: sách mới, sách mượn nhiều, tất cả sách.
 * TODO (Người 3): thêm banner giới thiệu, lọc nhanh theo thể loại, kéo xuống để tải lại.
 */
public class HomeFragment extends Fragment {
    private final BookRepository bookRepository = new BookRepository();
    private BookAdapter newAdapter, popularAdapter, allAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        tvGreeting.setText("Xin chào, " + Session.getCurrentUser().getName() + " 👋");

        newAdapter = new BookAdapter(true, this::openDetail);
        popularAdapter = new BookAdapter(true, this::openDetail);
        allAdapter = new BookAdapter(false, this::openDetail);

        setupHorizontal(view.findViewById(R.id.rvNewBooks), newAdapter);
        setupHorizontal(view.findViewById(R.id.rvPopularBooks), popularAdapter);
        RecyclerView rvAll = view.findViewById(R.id.rvAllBooks);
        rvAll.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAll.setAdapter(allAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData(); // tải lại mỗi lần quay về, để số lượng sách luôn mới
    }

    private void loadData() {
        bookRepository.getNewBooks(10, DataCallback.of(books -> {
            if (isAdded()) newAdapter.setData(books);
        }, this::showError));
        bookRepository.getPopularBooks(10, DataCallback.of(books -> {
            if (isAdded()) popularAdapter.setData(books);
        }, this::showError));
        bookRepository.getAllBooks(DataCallback.of(books -> {
            if (isAdded()) allAdapter.setData(books);
        }, this::showError));
    }

    private void setupHorizontal(RecyclerView rv, BookAdapter adapter) {
        rv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
    }

    private void openDetail(Book book) {
        Intent intent = new Intent(requireContext(), BookDetailActivity.class);
        intent.putExtra(Constants.EXTRA_BOOK_ID, book.getId());
        startActivity(intent);
    }

    private void showError(String message) {
        if (isAdded()) Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
