package com.nhom7.library.ui.reader;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.nhom7.library.R;
import com.nhom7.library.adapter.BookAdapter;
import com.nhom7.library.model.Book;
import com.nhom7.library.model.Category;
import com.nhom7.library.repository.BookRepository;
import com.nhom7.library.repository.CategoryRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.ui.ListUi;
import com.nhom7.library.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Tìm sách theo tên/tác giả (không cần gõ dấu) và lọc theo thể loại.
 * TODO (Người 3): sắp xếp kết quả (mới nhất, mượn nhiều), lọc "chỉ sách còn".
 */
public class SearchFragment extends Fragment {
    private final BookRepository bookRepository = new BookRepository();
    private final CategoryRepository categoryRepository = new CategoryRepository();
    private final List<Book> allBooks = new ArrayList<>();
    private BookAdapter adapter;
    private ListUi listUi;
    private EditText edtSearch;
    private ChipGroup chipCategories;
    private String selectedCategoryId = null; // null = tất cả

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new BookAdapter(false, book -> {
            Intent intent = new Intent(requireContext(), BookDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ID, book.getId());
            startActivity(intent);
        });
        listUi = new ListUi(view, adapter);
        edtSearch = view.findViewById(R.id.edtSearch);
        chipCategories = view.findViewById(R.id.chipCategories);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });

        loadCategories();
        loadBooks();
    }

    private void loadCategories() {
        categoryRepository.getAll(DataCallback.of(categories -> {
            if (!isAdded()) return;
            chipCategories.removeAllViews();
            addChip(getString(R.string.all_categories), null).setChecked(true);
            for (Category c : categories) addChip(c.getName(), c.getId());
            chipCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) return;
                Chip chip = group.findViewById(checkedIds.get(0));
                selectedCategoryId = (String) chip.getTag();
                applyFilter();
            });
        }, this::showError));
    }

    private Chip addChip(String text, String categoryId) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(text);
        chip.setTag(categoryId);
        chip.setCheckable(true);
        chipCategories.addView(chip);
        return chip;
    }

    private void loadBooks() {
        listUi.showLoading();
        bookRepository.getAllBooks(DataCallback.of(books -> {
            if (!isAdded()) return;
            allBooks.clear();
            allBooks.addAll(books);
            applyFilter();
        }, this::showError));
    }

    private void applyFilter() {
        List<Book> result = BookRepository.filter(allBooks, edtSearch.getText().toString(), selectedCategoryId);
        adapter.setData(result);
        listUi.showResult(result.size());
    }

    private void showError(String message) {
        if (!isAdded()) return;
        listUi.showResult(0);
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
