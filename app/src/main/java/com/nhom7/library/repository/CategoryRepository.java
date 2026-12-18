package com.nhom7.library.repository;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.nhom7.library.model.Category;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.ErrorUtils;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getAll(DataCallback<List<Category>> callback) {
        db.collection(Constants.COLLECTION_CATEGORIES).orderBy("name").get()
                .addOnSuccessListener(snapshot -> {
                    List<Category> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Category c = doc.toObject(Category.class);
                        if (c != null) list.add(c);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    public void add(String name, DataCallback<Void> callback) {
        db.collection(Constants.COLLECTION_CATEGORIES).add(new Category(name))
                .addOnSuccessListener(ref -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    // TODO (Người 2): sửa / xóa thể loại
}
