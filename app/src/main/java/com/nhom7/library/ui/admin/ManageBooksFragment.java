package com.nhom7.library.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.nhom7.library.R;
import com.nhom7.library.adapter.BookAdapter;
import com.nhom7.library.model.Book;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.ui.ListUi;
import com.nhom7.library.utils.Constants;

/**
 * Quản lý sách: bấm để sửa, nhấn giữ để xóa, nút "+" để thêm.
 * TODO (Người 2): ô tìm kiếm sách, quản lý thể loại (thêm/sửa/xóa).
 */
public class ManageBooksFragment extends Fragment {
    private final BookRepository bookRepository = new BookRepository();
    private BookAdapter adapter;
    private ListUi listUi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list_fab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new BookAdapter(false, new BookAdapter.OnBookClickListener() {
            @Override
            public void onClick(Book book) {
                Intent intent = new Intent(requireContext(), AddEditBookActivity.class);
                intent.putExtra(Constants.EXTRA_BOOK_ID, book.getId());
                startActivity(intent);
            }

            @Override
            public void onLongClick(Book book) {
                confirmDelete(book);
            }
        });
        listUi = new ListUi(view, adapter);

        View fab = view.findViewById(R.id.fabAdd);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> startActivity(new Intent(requireContext(), AddEditBookActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        listUi.showLoading();
        bookRepository.getAllBooks(DataCallback.of(books -> {
            if (!isAdded()) return;
            adapter.setData(books);
            listUi.showResult(books.size());
        }, this::showError));
    }

    private void confirmDelete(Book book) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa sách")
                .setMessage("Xóa \"" + book.getTitle() + "\" khỏi thư viện?")
                .setPositiveButton("Xóa", (d, w) -> bookRepository.deleteBook(book.getId(), DataCallback.of(v -> {
                    if (!isAdded()) return;
                    Toast.makeText(requireContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                    loadBooks();
                }, this::showError)))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showError(String message) {
        if (!isAdded()) return;
        listUi.showResult(adapter.getItemCount());
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
