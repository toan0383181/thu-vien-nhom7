package com.nhom7.library.ui.admin;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.nhom7.library.R;
import com.nhom7.library.repository.UserRepository;
import com.nhom7.library.ui.auth.HomeRouter;
import com.nhom7.library.utils.Session;

/** Màn hình chính của thủ thư: Thống kê / Sách / Mượn trả / Độc giả. */
public class AdminMainActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.ensureLoggedIn(this)) return;
        setContentView(R.layout.activity_main_nav);

        toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_toolbar_admin);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                confirmLogout();
                return true;
            }
            return false;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(R.menu.menu_admin_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            openTab(item);
            return true;
        });

        if (savedInstanceState == null) {
            openTab(bottomNav.getMenu().findItem(R.id.nav_dashboard));
        } else {
            toolbar.setTitle(bottomNav.getMenu().findItem(bottomNav.getSelectedItemId()).getTitle());
        }
    }

    private void openTab(MenuItem item) {
        int id = item.getItemId();
        Fragment fragment;
        if (id == R.id.nav_books) {
            fragment = new ManageBooksFragment();
        } else if (id == R.id.nav_borrows) {
            fragment = new BorrowManageFragment();
        } else if (id == R.id.nav_readers) {
            fragment = new ReadersFragment();
        } else {
            fragment = new DashboardFragment();
        }
        toolbar.setTitle(item.getTitle());
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton(R.string.btn_logout, (d, w) -> {
                    new UserRepository().logout();
                    HomeRouter.openLogin(this);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
