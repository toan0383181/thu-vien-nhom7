package com.nhom7.library.utils;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Đổi lỗi Firebase sang câu tiếng Việt dễ hiểu. */
public final class ErrorUtils {
    private ErrorUtils() {
    }

    public static String toMessage(Exception e) {
        if (e == null) return "Đã có lỗi xảy ra";
        if (e instanceof FirebaseAuthWeakPasswordException) return "Mật khẩu phải có ít nhất 6 ký tự";
        if (e instanceof FirebaseAuthUserCollisionException) return "Email này đã được đăng ký";
        if (e instanceof FirebaseAuthInvalidUserException) return "Tài khoản không tồn tại hoặc đã bị vô hiệu hóa";
        if (e instanceof FirebaseAuthInvalidCredentialsException) return "Email hoặc mật khẩu không đúng";
        if (e instanceof FirebaseNetworkException) return "Không có kết nối mạng";
        if (e instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            return "Bạn không có quyền thực hiện thao tác này";
        }
        String raw = String.valueOf(e.getMessage());
        if (raw.contains("CONFIGURATION_NOT_FOUND") || raw.contains("OPERATION_NOT_ALLOWED")) {
            return "Firebase chưa bật đăng nhập Email/Mật khẩu (Authentication > Sign-in method)";
        }
        if (raw.contains("database (default) does not exist")) {
            return "Chưa tạo Firestore Database trên Firebase";
        }
        Throwable t = e;
        while (t.getCause() != null && t.getMessage() == null) t = t.getCause();
        return t.getMessage() != null ? t.getMessage() : "Đã có lỗi xảy ra";
    }
}
