package com.nhom7.library.ui.reader;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.nhom7.library.R;
import com.nhom7.library.utils.Session;

/** Màn hình chính của độc giả: 4 tab Trang chủ / Tìm kiếm / Sách của tôi / Cá nhân. */
public class ReaderMainActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.ensureLoggedIn(this)) return;
        setContentView(R.layout.activity_main_nav);

        toolbar = findViewById(R.id.toolbar);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(R.menu.menu_reader_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            openTab(item);
            return true;
        });

        if (savedInstanceState == null) {
            openTab(bottomNav.getMenu().findItem(R.id.nav_home));
        } else {
            toolbar.setTitle(bottomNav.getMenu().findItem(bottomNav.getSelectedItemId()).getTitle());
        }
    }

    private void openTab(MenuItem item) {
        int id = item.getItemId();
        Fragment fragment;
        if (id == R.id.nav_search) {
            fragment = new SearchFragment();
        } else if (id == R.id.nav_my_books) {
            fragment = new MyBooksFragment();
        } else if (id == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else {
            fragment = new HomeFragment();
        }
        toolbar.setTitle(item.getTitle());
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }
}
