package com.nhom7.library.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;
import com.nhom7.library.utils.Constants;

/**
 * Phiếu mượn. Lưu ở collection "borrows".
 * Vòng đời: pending (chờ duyệt) -> borrowing (đang mượn) -> returned (đã trả)
 *                              \-> rejected (bị từ chối)
 * "Quá hạn" không lưu riêng mà tính ra: đang mượn và đã qua dueDate.
 */
public class Borrow {
    @DocumentId
    private String id;
    private String userId;
    private String userName;
    private String bookId;
    private String bookTitle;
    private String bookCoverUrl;
    private long requestDate;
    private long borrowDate;  // 0 = chưa duyệt
    private long dueDate;     // 0 = chưa duyệt
    private long returnDate;  // 0 = chưa trả
    private String status;
    private long fine;        // tiền phạt (VNĐ)

    public Borrow() {
    }

    @Exclude
    public boolean isOverdue() {
        return Constants.STATUS_BORROWING.equals(status)
                && dueDate > 0
                && System.currentTimeMillis() > dueDate;
    }

    /** Trạng thái hiển thị bằng tiếng Việt. */
    @Exclude
    public String getStatusText() {
        if (isOverdue()) return "Quá hạn";
        if (Constants.STATUS_PENDING.equals(status)) return "Chờ duyệt";
        if (Constants.STATUS_BORROWING.equals(status)) return "Đang mượn";
        if (Constants.STATUS_RETURNED.equals(status)) return "Đã trả";
        if (Constants.STATUS_REJECTED.equals(status)) return "Bị từ chối";
        return status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getBookCoverUrl() { return bookCoverUrl; }
    public void setBookCoverUrl(String bookCoverUrl) { this.bookCoverUrl = bookCoverUrl; }
    public long getRequestDate() { return requestDate; }
    public void setRequestDate(long requestDate) { this.requestDate = requestDate; }
    public long getBorrowDate() { return borrowDate; }
    public void setBorrowDate(long borrowDate) { this.borrowDate = borrowDate; }
    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }
    public long getReturnDate() { return returnDate; }
    public void setReturnDate(long returnDate) { this.returnDate = returnDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getFine() { return fine; }
    public void setFine(long fine) { this.fine = fine; }
}
