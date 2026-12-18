package com.nhom7.library.ui.reader;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.nhom7.library.R;
import com.nhom7.library.model.Borrow;
import com.nhom7.library.model.User;
import com.nhom7.library.repository.BorrowRepository;
import com.nhom7.library.repository.DataCallback;
import com.nhom7.library.repository.UserRepository;
import com.nhom7.library.ui.auth.HomeRouter;
import com.nhom7.library.utils.Constants;
import com.nhom7.library.utils.FineCalculator;
import com.nhom7.library.utils.Session;

/**
 * Thông tin cá nhân, tổng số sách đã mượn và tiền phạt.
 * TODO (Người 5): sửa thông tin cá nhân, đổi mật khẩu.
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = Session.getCurrentUser();
        ((TextView) view.findViewById(R.id.tvName)).setText(user.getName());
        ((TextView) view.findViewById(R.id.tvRole)).setText(user.isLibrarian() ? "Thủ thư" : "Độc giả");
        ((TextView) view.findViewById(R.id.tvEmail)).setText("Email: " + user.getEmail());
        ((TextView) view.findViewById(R.id.tvPhone)).setText("Số điện thoại: " + user.getPhone());
        TextView tvStats = view.findViewById(R.id.tvBorrowStats);
        TextView tvFine = view.findViewById(R.id.tvFine);

        new BorrowRepository().getBorrowsByUser(user.getUid(), DataCallback.of(borrows -> {
            if (!isAdded()) return;
            int total = 0;
            long fine = 0;
            for (Borrow b : borrows) {
                if (Constants.STATUS_BORROWING.equals(b.getStatus())
                        || Constants.STATUS_RETURNED.equals(b.getStatus())) total++;
                fine += b.getFine();
            }
            tvStats.setText("Đã mượn: " + total + " lượt");
            tvFine.setText("Tổng tiền phạt: " + FineCalculator.formatMoney(fine));
        }, message -> tvStats.setText(message)));

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton(R.string.btn_logout, (d, w) -> {
                    new UserRepository().logout();
                    HomeRouter.openLogin(requireActivity());
                })
                .setNegativeButton("Hủy", null)
                .show());
    }
}
