package com.nhom7.library.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.nhom7.library.R;
import com.nhom7.library.model.Book;

import java.util.ArrayList;
import java.util.List;

/** Hiển thị danh sách sách. horizontal = true: dạng thẻ ngang (trang chủ); false: dạng dòng. */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    public interface OnBookClickListener {
        void onClick(Book book);

        /** Nhấn giữ (thủ thư dùng để xóa). Không cần thì để trống. */
        default void onLongClick(Book book) {
        }
    }

    private final List<Book> books = new ArrayList<>();
    private final boolean horizontal;
    private final OnBookClickListener listener;

    public BookAdapter(boolean horizontal, OnBookClickListener listener) {
        this.horizontal = horizontal;
        this.listener = listener;
    }

    public void setData(List<Book> data) {
        books.clear();
        books.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = horizontal ? R.layout.item_book_card : R.layout.item_book;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Book book = books.get(position);
        h.tvTitle.setText(book.getTitle());
        h.tvAuthor.setText(book.getAuthor());
        if (h.tvCategory != null) h.tvCategory.setText(book.getCategoryName());
        if (h.tvQuantity != null) {
            h.tvQuantity.setText(book.getAvailableQuantity() > 0
                    ? "Còn " + book.getAvailableQuantity() + "/" + book.getTotalQuantity() + " cuốn"
                    : "Đã mượn hết");
        }
        Glide.with(h.itemView)
                .load(book.getCoverUrl())
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .into(h.imgCover);
        h.itemView.setOnClickListener(v -> listener.onClick(book));
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(book);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgCover;
        final TextView tvTitle, tvAuthor, tvCategory, tvQuantity;

        ViewHolder(View v) {
            super(v);
            imgCover = v.findViewById(R.id.imgCover);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvAuthor = v.findViewById(R.id.tvAuthor);
            tvCategory = v.findViewById(R.id.tvCategory);   // null ở dạng thẻ ngang
            tvQuantity = v.findViewById(R.id.tvQuantity);   // null ở dạng thẻ ngang
        }
    }
}
