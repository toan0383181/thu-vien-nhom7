package com.nhom7.library.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.nhom7.library.R;
import com.nhom7.library.adapter.UserAdapter;
import com.nhom7.library.model.User;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.repository.UserRepository;
import com.nhom7.library.ui.ListUi;
import com.nhom7.library.utils.Constants;

/**
 * Danh sách độc giả, khóa / mở khóa thẻ.
 * TODO (Người 5): bấm vào độc giả để xem lịch sử mượn của người đó, tìm kiếm độc giả.
 */
public class ReadersFragment extends Fragment {
    private final UserRepository userRepository = new UserRepository();
    private UserAdapter adapter;
    private ListUi listUi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list_fab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new UserAdapter(this::confirmToggleLock);
        listUi = new ListUi(view, adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReaders();
    }

    private void loadReaders() {
        listUi.showLoading();
        userRepository.getAllReaders(DataCallback.of(users -> {
            if (!isAdded()) return;
            adapter.setData(users);
            listUi.showResult(users.size());
        }, this::toast));
    }

    private void confirmToggleLock(User user) {
        boolean lock = !user.isLocked();
        new AlertDialog.Builder(requireContext())
                .setMessage((lock ? "Khóa thẻ của " : "Mở khóa thẻ của ") + user.getName() + "?")
                .setPositiveButton("Đồng ý", (d, w) -> userRepository.updateStatus(user.getUid(),
                        lock ? Constants.USER_LOCKED : Constants.USER_ACTIVE,
                        DataCallback.of(v -> loadReaders(), this::toast)))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void toast(String message) {
        if (!isAdded()) return;
        listUi.showResult(adapter.getItemCount());
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
