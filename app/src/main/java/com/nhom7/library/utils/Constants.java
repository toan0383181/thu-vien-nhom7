package com.nhom7.library.utils;

/** Hằng số dùng chung. Đổi quy định thư viện (số ngày mượn, tiền phạt...) ở đây. */
public final class Constants {
    private Constants() {
    }

    // Tên collection trên Firestore
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_BOOKS = "books";
    public static final String COLLECTION_BORROWS = "borrows";
    public static final String COLLECTION_CATEGORIES = "categories";

    // Vai trò
    public static final String ROLE_READER = "reader";
    public static final String ROLE_LIBRARIAN = "librarian";

    // Trạng thái tài khoản
    public static final String USER_ACTIVE = "active";
    public static final String USER_LOCKED = "locked";

    // Trạng thái phiếu mượn
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_BORROWING = "borrowing";
    public static final String STATUS_RETURNED = "returned";
    public static final String STATUS_REJECTED = "rejected";

    // Quy định mượn trả
    public static final int BORROW_DAYS = 14;          // số ngày được mượn
    public static final long FINE_PER_DAY = 5000;      // tiền phạt mỗi ngày trễ (VNĐ)
    public static final int MAX_BORROW_BOOKS = 5;      // số sách tối đa mượn cùng lúc

    // Key truyền dữ liệu giữa các màn hình
    public static final String EXTRA_BOOK_ID = "extra_book_id";
}
