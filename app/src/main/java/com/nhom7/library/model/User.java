package com.nhom7.library.model;

import com.google.firebase.firestore.Exclude;
import com.nhom7.library.utils.Constants;

/** Người dùng: độc giả (reader) hoặc thủ thư (librarian). Lưu ở collection "users", id = uid Firebase Auth. */
public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String status;
    private long createdAt;

    /** Firestore cần constructor rỗng để đọc dữ liệu. */
    public User() {
    }

    public User(String uid, String name, String email, String phone, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = Constants.USER_ACTIVE;
        this.createdAt = System.currentTimeMillis();
    }

    @Exclude
    public boolean isLibrarian() {
        return Constants.ROLE_LIBRARIAN.equals(role);
    }

    @Exclude
    public boolean isLocked() {
        return Constants.USER_LOCKED.equals(status);
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
