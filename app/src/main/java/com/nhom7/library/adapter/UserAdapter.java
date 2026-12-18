package com.nhom7.library.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom7.library.R;
import com.nhom7.library.model.User;

import java.util.ArrayList;
import java.util.List;

/** Danh sách độc giả cho thủ thư, có nút khóa / mở khóa thẻ. */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnToggleLockListener {
        void onToggleLock(User user);
    }

    private final List<User> users = new ArrayList<>();
    private final OnToggleLockListener listener;

    public UserAdapter(OnToggleLockListener listener) {
        this.listener = listener;
    }

    public void setData(List<User> data) {
        users.clear();
        users.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        User u = users.get(position);
        h.tvName.setText(u.isLocked() ? u.getName() + " (đã khóa)" : u.getName());
        h.tvEmail.setText(u.getEmail());
        h.tvPhone.setText(u.getPhone());
        h.btnToggleLock.setText(u.isLocked() ? R.string.btn_unlock : R.string.btn_lock);
        h.btnToggleLock.setOnClickListener(v -> listener.onToggleLock(u));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvEmail, tvPhone;
        final Button btnToggleLock;

        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvPhone = v.findViewById(R.id.tvPhone);
            btnToggleLock = v.findViewById(R.id.btnToggleLock);
        }
    }
}
