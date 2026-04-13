package com.example.app01.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.MainActivity;
import com.example.app01.R;
import com.example.app01.Repositories.UserRepository;

public class SignUpActivity extends AppCompatActivity {
    EditText edtUsername, edtPassword, edtEmail, edtPhone;
    Button btnSignup;
    TextView tvLogin;
    UserRepository userRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_linear_layout);

        userRepository = new UserRepository(SignUpActivity.this);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtpassword);
        edtEmail    = findViewById(R.id.edtEmail);
        edtPhone    = findViewById(R.id.edtPhoneNumber);
        btnSignup   = findViewById(R.id.btnSignUp);
        tvLogin     = findViewById(R.id.tvLogin);

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String username = edtUsername.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();
                String email    = edtEmail.getText().toString().trim();
                String phone    = edtPhone.getText().toString().trim();

                // --- Validate Username ---
                if (TextUtils.isEmpty(username)) {
                    edtUsername.setError("Vui lòng nhập tên đăng nhập");
                    edtUsername.requestFocus();
                    return;
                }
                if (username.length() < 4) {
                    edtUsername.setError("Tên đăng nhập tối thiểu 4 ký tự");
                    edtUsername.requestFocus();
                    return;
                }
                if (!username.matches("^[a-zA-Z0-9_]+$")) {
                    edtUsername.setError("Tên đăng nhập chỉ được chứa chữ, số và dấu _");
                    edtUsername.requestFocus();
                    return;
                }

                // --- Validate Password ---
                if (TextUtils.isEmpty(password)) {
                    edtPassword.setError("Vui lòng nhập mật khẩu");
                    edtPassword.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    edtPassword.setError("Mật khẩu tối thiểu 6 ký tự");
                    edtPassword.requestFocus();
                    return;
                }

                // --- Validate Email ---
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

                // --- Validate Phone (tuỳ chọn nhưng nếu nhập thì phải đúng) ---
                if (!TextUtils.isEmpty(phone)) {
                    if (!phone.matches("^(0|\\+84)[0-9]{9}$")) {
                        edtPhone.setError("Số điện thoại không hợp lệ (VD: 0912345678)");
                        edtPhone.requestFocus();
                        return;
                    }
                }

                // --- Kiểm tra username đã tồn tại chưa ---
                if (userRepository.checkExistsUsername(username)) {
                    edtUsername.setError("Tên đăng nhập đã tồn tại");
                    edtUsername.requestFocus();
                    Toast.makeText(SignUpActivity.this, "Tên đăng nhập đã được sử dụng", Toast.LENGTH_SHORT).show();
                    return;
                }

                // --- Lưu tài khoản ---
                long insert = userRepository.saveUserAccount(username, password, email, phone);
                if (insert == -1) {
                    Toast.makeText(SignUpActivity.this, "Đăng ký thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(SignUpActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                Intent intentLogin = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intentLogin);
                finish();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}