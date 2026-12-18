package com.nhom7.library.repository;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.nhom7.library.model.Book;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.model.User;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.DateUtils;
import com.nhom7.library.utils.ErrorUtils;
import com.nhom7.library.utils.FineCalculator;

import java.util.ArrayList;
import java.util.List;

/** Toàn bộ nghiệp vụ mượn trả. */
public class BorrowRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Độc giả gửi yêu cầu mượn sách -> phiếu "chờ duyệt". */
    public void requestBorrow(User user, Book book, DataCallback<Void> callback) {
        if (book.getAvailableQuantity() <= 0) {
            callback.onError("Sách này đã được mượn hết");
            return;
        }
        getBorrowsByUser(user.getUid(), new DataCallback<List<Borrow>>() {
            @Override
            public void onSuccess(List<Borrow> borrows) {
                int active = 0;
                for (Borrow b : borrows) {
                    boolean isActive = Constants.STATUS_PENDING.equals(b.getStatus())
                            || Constants.STATUS_BORROWING.equals(b.getStatus());
                    if (!isActive) continue;
                    if (b.getBookId().equals(book.getId())) {
                        callback.onError("Bạn đang mượn hoặc đang chờ duyệt cuốn này rồi");
                        return;
                    }
                    if (b.isOverdue()) {
                        callback.onError("Bạn có sách quá hạn, hãy trả trước khi mượn thêm");
                        return;
                    }
                    active++;
                }
                if (active >= Constants.MAX_BORROW_BOOKS) {
                    callback.onError("Mỗi độc giả chỉ được mượn tối đa " + Constants.MAX_BORROW_BOOKS + " cuốn");
                    return;
                }
                Borrow borrow = new Borrow();
                borrow.setUserId(user.getUid());
                borrow.setUserName(user.getName());
                borrow.setBookId(book.getId());
                borrow.setBookTitle(book.getTitle());
                borrow.setBookCoverUrl(book.getCoverUrl());
                borrow.setRequestDate(System.currentTimeMillis());
                borrow.setStatus(Constants.STATUS_PENDING);
                db.collection(Constants.COLLECTION_BORROWS).add(borrow)
                        .addOnSuccessListener(ref -> callback.onSuccess(null))
                        .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /** Phiếu mượn của một độc giả, mới nhất trước. */
    public void getBorrowsByUser(String userId, DataCallback<List<Borrow>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BORROWS).whereEqualTo("userId", userId), callback);
    }

    /** Phiếu theo trạng thái (dành cho thủ thư). */
    public void getBorrowsByStatus(String status, DataCallback<List<Borrow>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BORROWS).whereEqualTo("status", status), callback);
    }

    public void getAllBorrows(DataCallback<List<Borrow>> callback) {
        runQuery(db.collection(Constants.COLLECTION_BORROWS), callback);
    }

    /**
     * Thủ thư duyệt phiếu: trừ 1 cuốn còn lại, tăng lượt mượn, đặt hạn trả.
     * Dùng transaction để hai thủ thư cùng duyệt không làm số lượng bị sai.
     */
    public void approve(Borrow borrow, DataCallback<Void> callback) {
        DocumentReference bookRef = db.collection(Constants.COLLECTION_BOOKS).document(borrow.getBookId());
        DocumentReference borrowRef = db.collection(Constants.COLLECTION_BORROWS).document(borrow.getId());
        db.runTransaction(transaction -> {
                    DocumentSnapshot bookSnap = transaction.get(bookRef);
                    DocumentSnapshot borrowSnap = transaction.get(borrowRef);
                    if (!Constants.STATUS_PENDING.equals(borrowSnap.getString("status"))) {
                        throw new IllegalStateException("Phiếu này đã được xử lý");
                    }
                    Long available = bookSnap.getLong("availableQuantity");
                    if (!bookSnap.exists() || available == null || available <= 0) {
                        throw new IllegalStateException("Sách đã hết, không thể duyệt");
                    }
                    long now = System.currentTimeMillis();
                    transaction.update(bookRef,
                            "availableQuantity", available - 1,
                            "borrowCount", FieldValue.increment(1));
                    transaction.update(borrowRef,
                            "status", Constants.STATUS_BORROWING,
                            "borrowDate", now,
                            "dueDate", DateUtils.addDays(now, Constants.BORROW_DAYS));
                    return null;
                })
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    public void reject(Borrow borrow, DataCallback<Void> callback) {
        db.collection(Constants.COLLECTION_BORROWS).document(borrow.getId())
                .update("status", Constants.STATUS_REJECTED)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Thủ thư xác nhận trả sách: tính phạt nếu trễ, cộng lại 1 cuốn vào kho. */
    public void returnBook(Borrow borrow, DataCallback<Long> callback) {
        long now = System.currentTimeMillis();
        long fine = FineCalculator.calculateFine(borrow.getDueDate(), now);
        WriteBatch batch = db.batch();
        batch.update(db.collection(Constants.COLLECTION_BORROWS).document(borrow.getId()),
                "status", Constants.STATUS_RETURNED,
                "returnDate", now,
                "fine", fine);
        batch.update(db.collection(Constants.COLLECTION_BOOKS).document(borrow.getBookId()),
                "availableQuantity", FieldValue.increment(1));
        batch.commit()
                .addOnSuccessListener(v -> callback.onSuccess(fine))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    // TODO (Người 4): gia hạn mượn (cộng thêm dueDate, giới hạn số lần gia hạn),
    //                 báo mất/hỏng sách (phạt theo giá sách), đặt trước sách đang hết.

    private void runQuery(Query query, DataCallback<List<Borrow>> callback) {
        query.get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(toSortedList(snapshot)))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Sắp xếp trên máy (mới nhất trước) để khỏi phải tạo index trên Firestore. */
    private static List<Borrow> toSortedList(QuerySnapshot snapshot) {
        List<Borrow> list = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Borrow b = doc.toObject(Borrow.class);
            if (b != null) list.add(b);
        }
        list.sort((a, b) -> Long.compare(b.getRequestDate(), a.getRequestDate()));
        return list;
    }
}
