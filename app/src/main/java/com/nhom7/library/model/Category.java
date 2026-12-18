package com.nhom7.library.model;

import com.google.firebase.firestore.DocumentId;

/** Thể loại sách. Lưu ở collection "categories". */
public class Category {
    @DocumentId
    private String id;
    private String name;

    public Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /** Spinner dùng toString() để hiển thị. */
    @Override
    public String toString() {
        return name;
    }
}
