package com.nhom7.library.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.nhom7.library.model.User;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.ErrorUtils;

import java.util.ArrayList;
import java.util.List;

/** Đăng nhập, đăng ký và quản lý người dùng. */
public class UserRepository {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public FirebaseUser getFirebaseUser() {
        return auth.getCurrentUser();
    }

    public void login(String email, String password, DataCallback<User> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadUserAfterLogin(result.getUser().getUid(), callback))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Đăng ký luôn tạo tài khoản độc giả. Muốn có thủ thư: sửa role = "librarian" trên Firebase Console. */
    public void register(String name, String email, String phone, String password, DataCallback<User> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    User user = new User(uid, name, email, phone, Constants.ROLE_READER);
                    db.collection(Constants.COLLECTION_USERS).document(uid).set(user)
                            .addOnSuccessListener(v -> callback.onSuccess(user))
                            .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Tải thông tin người đang đăng nhập (dùng ở Splash khi mở lại app). */
    public void loadCurrentUser(DataCallback<User> callback) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            callback.onError("Chưa đăng nhập");
            return;
        }
        loadUserAfterLogin(firebaseUser.getUid(), callback);
    }

    private void loadUserAfterLogin(String uid, DataCallback<User> callback) {
        getUser(uid, new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user.isLocked()) {
                    auth.signOut();
                    callback.onError("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ thủ thư.");
                } else {
                    callback.onSuccess(user);
                }
            }

            @Override
            public void onError(String message) {
                auth.signOut();
                callback.onError(message);
            }
        });
    }

    public void getUser(String uid, DataCallback<User> callback) {
        db.collection(Constants.COLLECTION_USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    User user = doc.toObject(User.class);
                    if (user == null) {
                        callback.onError("Không tìm thấy thông tin tài khoản");
                    } else {
                        callback.onSuccess(user);
                    }
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    public void logout() {
        auth.signOut();
    }

    /** Danh sách độc giả (dành cho thủ thư). */
    public void getAllReaders(DataCallback<List<User>> callback) {
        db.collection(Constants.COLLECTION_USERS)
                .whereEqualTo("role", Constants.ROLE_READER)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<User> users = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        User u = doc.toObject(User.class);
                        if (u != null) users.add(u);
                    }
                    callback.onSuccess(users);
                })
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    /** Khóa / mở khóa thẻ độc giả. */
    public void updateStatus(String uid, String status, DataCallback<Void> callback) {
        db.collection(Constants.COLLECTION_USERS).document(uid)
                .update("status", status)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorUtils.toMessage(e)));
    }

    // TODO (Người 5): cập nhật thông tin cá nhân, đổi mật khẩu (auth.getCurrentUser().updatePassword)
}
