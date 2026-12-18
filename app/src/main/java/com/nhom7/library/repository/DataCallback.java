package com.nhom7.library.repository;

import java.util.function.Consumer;

/** Kết quả trả về từ Firebase (bất đồng bộ). */
public interface DataCallback<T> {
    void onSuccess(T data);

    void onError(String message);

    /**
     * Viết gọn bằng lambda, ví dụ:
     * repo.getAllBooks(DataCallback.of(books -> adapter.setData(books), error -> showToast(error)));
     */
    static <T> DataCallback<T> of(Consumer<T> onSuccess, Consumer<String> onError) {
        return new DataCallback<T>() {
            @Override
            public void onSuccess(T data) {
                onSuccess.accept(data);
            }

            @Override
            public void onError(String message) {
                onError.accept(message);
            }
        };
    }
}
