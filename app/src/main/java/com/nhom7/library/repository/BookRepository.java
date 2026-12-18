package com.nhom7.library.repository;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.nhom7.library.model.Book;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.ErrorUtils;
import com.nhom7.library.utils.StringUtils;

import java.util.ArrayList;
import java.util.List;

/** Thêm, sửa, xóa, đọc và tìm kiếm sách. */
public class BookRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getAllBooks(DataCallback<List<Book>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BOOKS)
                .orderBy("createdAt", Query.Direction.DESCENDING), callback);
    }

    public void getNewBooks(int limit, DataCallback<List<Book>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BOOKS)
                .orderBy("createdAt", Query.Direction.DESCENDING).limit(limit), callback);
    }

    public void getPopularBooks(int limit, DataCallback<List<Book>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BOOKS)
                .orderBy("borrowCount", Query.Direction.DESCENDING).limit(limit), callback);
    }

    public void getBook(String id, DataCallback<Book> callback) {
        db.collection(Constants.COLLECTION_BOOKS).document(id).get()
                .addOnSuccessListener(doc -> {
                    Book book = doc.toObject(Book.class);
                    if (book == null) callback.onError("Không tìm thấy sách");
                    else callback.onSuccess(book);
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Sách mới: số cuốn còn = tổng số cuốn. */
    public void addBook(Book book, DataCallback<Void> callback) {
        book.setAvailableQuantity(book.getTotalQuantity());
        book.setBorrowCount(0);
        book.setCreatedAt(System.currentTimeMillis());
        db.collection(Constants.COLLECTION_BOOKS).add(book)
                .addOnSuccessListener(ref -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /**
     * Sửa sách. Nếu đổi tổng số cuốn thì số cuốn còn cũng tăng/giảm tương ứng.
     * @param oldTotal tổng số cuốn trước khi sửa
     */
    public void updateBook(Book book, int oldTotal, DataCallback<Void> callback) {
        int borrowedOut = oldTotal - book.getAvailableQuantity();
        if (book.getTotalQuantity() < borrowedOut) {
            callback.onError("Đang có " + borrowedOut + " cuốn được mượn, tổng số không thể nhỏ hơn");
            return;
        }
        book.setAvailableQuantity(book.getTotalQuantity() - borrowedOut);
        db.collection(Constants.COLLECTION_BOOKS).document(book.getId()).set(book)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    public void deleteBook(String id, DataCallback<Void> callback) {
        // TODO (Người 2): không cho xóa nếu sách đang có người mượn
        db.collection(Constants.COLLECTION_BOOKS).document(id).delete()
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /**
     * Lọc danh sách sách theo từ khóa (tên hoặc tác giả, không phân biệt dấu) và thể loại.
     * Firestore không hỗ trợ tìm kiếm chữ, nên tải danh sách về rồi lọc trên máy (phù hợp thư viện nhỏ).
     * @param categoryId null = mọi thể loại
     */
    public static List<Book> filter(List<Book> books, String keyword, String categoryId) {
        String key = StringUtils.normalize(keyword);
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            boolean matchCategory = categoryId == null || categoryId.equals(b.getCategoryId());
            boolean matchKeyword = key.isEmpty()
                    || StringUtils.normalize(b.getTitle()).contains(key)
                    || StringUtils.normalize(b.getAuthor()).contains(key);
            if (matchCategory && matchKeyword) result.add(b);
        }
        return result;
    }

    private void runQuery(Query query, DataCallback<List<Book>> callback) {
        query.get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(toList(snapshot)))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    private static List<Book> toList(QuerySnapshot snapshot) {
        List<Book> list = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Book b = doc.toObject(Book.class);
            if (b != null) list.add(b);
        }
        return list;
    }
}
