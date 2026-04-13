package com.example.app01.Fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.app01.R;
import com.example.app01.Repositories.UserRepository;

import static android.content.Context.MODE_PRIVATE;

public class SettingsFragment extends Fragment {

    private EditText edtUsername, edtEmail, edtPhone;
    private EditText edtCurrentPassword, edtNewPassword, edtConfirmPassword;
    private Button btnUpdateProfile, btnChangePassword;

    private UserRepository userRepository;
    private SharedPreferences spf;
    private int userId;
    private String currentUsername;

    public SettingsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ view
        edtUsername       = view.findViewById(R.id.edtSettingUsername);
        edtEmail          = view.findViewById(R.id.edtSettingEmail);
        edtPhone          = view.findViewById(R.id.edtSettingPhone);
        edtCurrentPassword = view.findViewById(R.id.edtCurrentPassword);
        edtNewPassword    = view.findViewById(R.id.edtNewPassword);
        edtConfirmPassword = view.findViewById(R.id.edtConfirmPassword);
        btnUpdateProfile  = view.findViewById(R.id.btnUpdateProfile);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);

        userRepository = new UserRepository(requireContext());
        spf = requireActivity().getSharedPreferences("USER_INFO", MODE_PRIVATE);

        userId = spf.getInt("ID_USER", 0);
        currentUsername = spf.getString("USERNAME_USER", "");

        // Hiển thị thông tin hiện tại
        loadCurrentInfo();

        // Nút cập nhật thông tin
        btnUpdateProfile.setOnClickListener(v -> handleUpdateProfile());

        // Nút đổi mật khẩu
        btnChangePassword.setOnClickListener(v -> handleChangePassword());
    }

    // Điền thông tin hiện tại vào form
    private void loadCurrentInfo() {
        edtUsername.setText(currentUsername);
        edtEmail.setText(spf.getString("EMAIL_USER", ""));
        // Phone không lưu trong SharedPrefs => để trống, user tự điền
    }

    // === Cập nhật Email & Số điện thoại ===
    private void handleUpdateProfile() {
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Vui lòng nhập email");
            edtEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không đúng định dạng");
            edtEmail.requestFocus();
            return;
        }

        // Validate phone (tùy chọn, nếu nhập thì phải đúng)
        if (!TextUtils.isEmpty(phone)) {
            if (!phone.matches("^(0|\\+84)[0-9]{9}$")) {
                edtPhone.setError("Số điện thoại không hợp lệ (VD: 0912345678)");
                edtPhone.requestFocus();
                return;
            }
        }

        boolean success = userRepository.updateProfile(userId, email, phone);
        if (success) {
            // Cập nhật email mới vào SharedPreferences
            SharedPreferences.Editor editor = spf.edit();
            editor.putString("EMAIL_USER", email);
            editor.apply();

            Toast.makeText(requireContext(), "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Cập nhật thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }

    // === Đổi mật khẩu ===
    private void handleChangePassword() {
        String currentPw  = edtCurrentPassword.getText().toString().trim();
        String newPw      = edtNewPassword.getText().toString().trim();
        String confirmPw  = edtConfirmPassword.getText().toString().trim();

        // Validate mật khẩu hiện tại
        if (TextUtils.isEmpty(currentPw)) {
            edtCurrentPassword.setError("Vui lòng nhập mật khẩu hiện tại");
            edtCurrentPassword.requestFocus();
            return;
        }

        // Kiểm tra mật khẩu hiện tại có đúng không
        boolean isCurrentCorrect = userRepository.checkPassword(userId, currentPw);
        if (!isCurrentCorrect) {
            edtCurrentPassword.setError("Mật khẩu hiện tại không đúng");
            edtCurrentPassword.requestFocus();
            edtCurrentPassword.setText("");
            return;
        }

        // Validate mật khẩu mới
        if (TextUtils.isEmpty(newPw)) {
            edtNewPassword.setError("Vui lòng nhập mật khẩu mới");
            edtNewPassword.requestFocus();
            return;
        }
        if (newPw.length() < 6) {
            edtNewPassword.setError("Mật khẩu mới tối thiểu 6 ký tự");
            edtNewPassword.requestFocus();
            return;
        }
        if (newPw.equals(currentPw)) {
            edtNewPassword.setError("Mật khẩu mới phải khác mật khẩu hiện tại");
            edtNewPassword.requestFocus();
            return;
        }

        // Validate xác nhận mật khẩu
        if (TextUtils.isEmpty(confirmPw)) {
            edtConfirmPassword.setError("Vui lòng xác nhận mật khẩu mới");
            edtConfirmPassword.requestFocus();
            return;
        }
        if (!newPw.equals(confirmPw)) {
            edtConfirmPassword.setError("Xác nhận mật khẩu không khớp");
            edtConfirmPassword.requestFocus();
            return;
        }

        // Thực hiện đổi mật khẩu
        boolean success = userRepository.updatePassword(userId, newPw);
        if (success) {
            Toast.makeText(requireContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
            // Xóa các trường sau khi đổi thành công
            edtCurrentPassword.setText("");
            edtNewPassword.setText("");
            edtConfirmPassword.setText("");
        } else {
            Toast.makeText(requireContext(), "Đổi mật khẩu thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}