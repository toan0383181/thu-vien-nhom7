package com.nhom7.library.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.nhom7.library.R;
import com.nhom7.library.model.User;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.repository.UserRepository;

/** Màn hình mở app: đã đăng nhập thì vào thẳng trang chủ theo vai trò, chưa thì sang Đăng nhập. */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (FirebaseApp.getApps(this).isEmpty()) {
            findViewById(R.id.progress).setVisibility(View.GONE);
            TextView tvMessage = findViewById(R.id.tvMessage);
            tvMessage.setText(R.string.firebase_missing);
            tvMessage.setVisibility(View.VISIBLE);
            return;
        }

        UserRepository userRepository = new UserRepository();
        if (userRepository.getFirebaseUser() == null) {
            HomeRouter.openLogin(this);
            return;
        }
        userRepository.loadCurrentUser(new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                HomeRouter.openHome(SplashActivity.this, user);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SplashActivity.this, message, Toast.LENGTH_LONG).show();
                HomeRouter.openLogin(SplashActivity.this);
            }
        });
    }
}
