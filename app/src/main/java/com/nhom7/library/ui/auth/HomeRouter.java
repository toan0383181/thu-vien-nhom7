package com.nhom7.library.ui.auth;

import android.app.Activity;
import android.content.Intent;

import com.nhom7.library.model.User;
import com.nhom7.library.ui.admin.AdminMainActivity;
import com.nhom7.library.ui.reader.ReaderMainActivity;
import com.nhom7.library.utils.Session;

/** Phân quyền: thủ thư vào màn hình quản lý, độc giả vào màn hình đọc sách. */
public final class HomeRouter {
    private HomeRouter() {
    }

    public static void openHome(Activity activity, User user) {
        Session.setCurrentUser(user);
        Class<?> target = user.isLibrarian() ? AdminMainActivity.class : ReaderMainActivity.class;
        Intent intent = new Intent(activity, target);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    public static void openLogin(Activity activity) {
        Session.clear();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
