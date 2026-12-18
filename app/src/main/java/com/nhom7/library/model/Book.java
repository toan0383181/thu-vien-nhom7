package com.nhom7.library.model;

import com.google.firebase.firestore.DocumentId;

/** Đầu sách. Lưu ở collection "books". */
public class Book {
    @DocumentId
    private String id;
    private String title;
    private String author;
    private String publisher;
    private int year;
    private String categoryId;
    private String categoryName;   // lưu kèm để hiển thị nhanh, khỏi phải đọc thêm categories
    private String description;
    private String coverUrl;       // link ảnh bìa (dán link ảnh trên mạng)
    private int totalQuantity;     // tổng số cuốn thư viện có
    private int availableQuantity; // số cuốn còn trên kệ
    private int borrowCount;       // số lượt đã mượn, dùng cho "sách mượn nhiều"
    private long createdAt;

    public Book() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public int getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public int getBorrowCount() { return borrowCount; }
    public void setBorrowCount(int borrowCount) { this.borrowCount = borrowCount; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
