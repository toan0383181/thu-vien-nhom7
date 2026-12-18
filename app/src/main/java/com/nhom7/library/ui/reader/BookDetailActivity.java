package com.nhom7.library.ui.reader;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.nhom7.library.R;
import com.nhom7.library.model.Book;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.BorrowRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.Session;

/**
 * Chi tiết sách + nút gửi yêu cầu mượn.
 * TODO (Người 3): đánh giá / bình luận sách, sách cùng thể loại.
 */
public class BookDetailActivity extends AppCompatActivity {
    private final BookRepository bookRepository = new BookRepository();
    private final BorrowRepository borrowRepository = new BorrowRepository();
    private Book book;
    private ImageView imgCover;
    private TextView tvTitle, tvAuthor, tvInfo, tvQuantity, tvDescription;
    private Button btnBorrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.ensureLoggedIn(this)) return;
        setContentView(R.layout.activity_book_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.book_detail);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        imgCover = findViewById(R.id.imgCover);
        tvTitle = findViewById(R.id.tvTitle);
        tvAuthor = findViewById(R.id.tvAuthor);
        tvInfo = findViewById(R.id.tvInfo);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvDescription = findViewById(R.id.tvDescription);
        btnBorrow = findViewById(R.id.btnBorrow);
        btnBorrow.setEnabled(false);
        btnBorrow.setOnClickListener(v -> confirmBorrow());

        loadBook(getIntent().getStringExtra(Constants.EXTRA_BOOK_ID));
    }

    private void loadBook(String bookId) {
        bookRepository.getBook(bookId, DataCallback.of(data -> {
            book = data;
            tvTitle.setText(book.getTitle());
            tvAuthor.setText(book.getAuthor());
            tvInfo.setText("Thể loại: " + book.getCategoryName()
                    + "\nNhà xuất bản: " + book.getPublisher()
                    + "\nNăm xuất bản: " + book.getYear()
                    + "\nLượt mượn: " + book.getBorrowCount());
            tvQuantity.setText("Còn " + book.getAvailableQuantity() + "/" + book.getTotalQuantity() + " cuốn");
            tvDescription.setText(book.getDescription());
            Glide.with(this).load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(imgCover);

            boolean canBorrow = book.getAvailableQuantity() > 0 && !Session.getCurrentUser().isLibrarian();
            btnBorrow.setEnabled(canBorrow);
            if (book.getAvailableQuantity() <= 0) btnBorrow.setText("Đã mượn hết");
        }, message -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            finish();
        }));
    }

    private void confirmBorrow() {
        new AlertDialog.Builder(this)
                .setTitle("Mượn sách")
                .setMessage("Gửi yêu cầu mượn \"" + book.getTitle() + "\"?\nThời hạn mượn: "
                        + Constants.BORROW_DAYS + " ngày kể từ khi thủ thư duyệt.")
                .setPositiveButton("Gửi yêu cầu", (d, w) -> sendRequest())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void sendRequest() {
        btnBorrow.setEnabled(false);
        borrowRepository.requestBorrow(Session.getCurrentUser(), book, DataCallback.of(v -> {
            Toast.makeText(this, "Đã gửi yêu cầu. Vui lòng chờ thủ thư duyệt.", Toast.LENGTH_LONG).show();
            finish();
        }, message -> {
            btnBorrow.setEnabled(true);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }));
    }
}
