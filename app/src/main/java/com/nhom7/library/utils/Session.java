package com.nhom7.library.utils;

import android.app.Activity;
import android.content.Intent;

import com.nhom7.library.model.User;
import com.nhom7.library.ui.auth.SplashActivity;

/** Giữ thông tin người dùng đang đăng nhập trong bộ nhớ để các màn hình dùng chung. */
public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }

    /**
     * Gọi đầu onCreate của các màn hình cần đăng nhập. Nếu app bị Android đóng rồi mở lại,
     * Session sẽ trống: khi đó quay về Splash để tải lại người dùng. Trả về false nếu đã chuyển màn hình.
     */
    public static boolean ensureLoggedIn(Activity activity) {
        if (currentUser != null) return true;
        Intent intent = new Intent(activity, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return false;
    }
}
