package com.nhom7.library.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.nhom7.library.R;
import com.nhom7.library.model.Book;
import com.nhom7.library.model.Category;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.CategoryRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Thêm sách mới, hoặc sửa sách nếu được mở kèm EXTRA_BOOK_ID.
 * TODO (Người 2): chọn ảnh từ máy, xem trước ảnh bìa, kiểm tra trùng tên sách.
 */
public class AddEditBookActivity extends AppCompatActivity {
    private final BookRepository bookRepository = new BookRepository();
    private final List<Category> categories = new ArrayList<>();
    private EditText edtTitle, edtAuthor, edtPublisher, edtYear, edtQuantity, edtCoverUrl, edtDescription;
    private Spinner spCategory;
    private Button btnSave;
    private Book editingBook;   // null = thêm mới
    private int oldTotal, oldAvailable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.ensureLoggedIn(this)) return;
        setContentView(R.layout.activity_add_edit_book);

        String bookId = getIntent().getStringExtra(Constants.EXTRA_BOOK_ID);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(bookId == null ? R.string.add_book : R.string.edit_book);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        edtTitle = findViewById(R.id.edtTitle);
        edtAuthor = findViewById(R.id.edtAuthor);
        edtPublisher = findViewById(R.id.edtPublisher);
        edtYear = findViewById(R.id.edtYear);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtCoverUrl = findViewById(R.id.edtCoverUrl);
        edtDescription = findViewById(R.id.edtDescription);
        spCategory = findViewById(R.id.spCategory);
        btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());

        // Tải thể loại trước, rồi mới tải sách (để chọn đúng thể loại khi sửa)
        new CategoryRepository().getAll(DataCallback.of(data -> {
            categories.clear();
            categories.addAll(data);
            ArrayAdapter<Category> spinnerAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, categories);
            spCategory.setAdapter(spinnerAdapter);
            if (bookId != null) loadBook(bookId);
        }, this::toast));
    }

    private void loadBook(String bookId) {
        bookRepository.getBook(bookId, DataCallback.of(book -> {
            editingBook = book;
            oldTotal = book.getTotalQuantity();
            oldAvailable = book.getAvailableQuantity();
            edtTitle.setText(book.getTitle());
            edtAuthor.setText(book.getAuthor());
            edtPublisher.setText(book.getPublisher());
            edtYear.setText(String.valueOf(book.getYear()));
            edtQuantity.setText(String.valueOf(book.getTotalQuantity()));
            edtCoverUrl.setText(book.getCoverUrl());
            edtDescription.setText(book.getDescription());
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getId().equals(book.getCategoryId())) spCategory.setSelection(i);
            }
        }, this::toast));
    }

    private void save() {
        String title = edtTitle.getText().toString().trim();
        String author = edtAuthor.getText().toString().trim();
        String yearText = edtYear.getText().toString().trim();
        String quantityText = edtQuantity.getText().toString().trim();

        if (title.isEmpty()) {
            edtTitle.setError("Nhập tên sách");
            return;
        }
        if (author.isEmpty()) {
            edtAuthor.setError("Nhập tác giả");
            return;
        }
        int quantity = parseNumber(quantityText);
        int year = parseNumber(yearText);
        if (quantity <= 0 || quantity > 10000) {
            edtQuantity.setError("Số lượng từ 1 đến 10000");
            return;
        }
        if (year < 0 || year > 2100) {
            edtYear.setError("Năm không hợp lệ");
            return;
        }
        if (categories.isEmpty()) {
            toast("Chưa có thể loại nào. Hãy bấm \"Tạo dữ liệu mẫu\" ở tab Thống kê trước.");
            return;
        }

        Book book = editingBook != null ? editingBook : new Book();
        Category category = categories.get(spCategory.getSelectedItemPosition());
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(edtPublisher.getText().toString().trim());
        book.setYear(year);
        book.setTotalQuantity(quantity);
        book.setCategoryId(category.getId());
        book.setCategoryName(category.getName());
        book.setCoverUrl(edtCoverUrl.getText().toString().trim());
        book.setDescription(edtDescription.getText().toString().trim());

        btnSave.setEnabled(false);
        DataCallback<Void> callback = DataCallback.of(v -> {
            toast(editingBook != null ? "Đã cập nhật sách" : "Đã thêm sách");
            finish();
        }, message -> {
            btnSave.setEnabled(true);
            toast(message);
        });
        if (editingBook != null) {
            book.setAvailableQuantity(oldAvailable); // updateBook tự tính lại số cuốn còn
            bookRepository.updateBook(book, oldTotal, callback);
        }
        else bookRepository.addBook(book, callback);
    }

    /** Chuỗi rỗng -> 0, chuỗi sai hoặc quá lớn -> -1. */
    private static int parseNumber(String text) {
        if (text.isEmpty()) return 0;
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
