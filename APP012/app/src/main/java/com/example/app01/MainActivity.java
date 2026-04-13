package com.example.app01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.Activities.MenuActivity;
import com.example.app01.Activities.SignUpActivity;
import com.example.app01.Models.UserModel;
import com.example.app01.Repositories.UserRepository;

public class MainActivity extends AppCompatActivity {
    UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_relative_layout);

        userRepository = new UserRepository(MainActivity.this);
        EditText edtUsername = findViewById(R.id.edtUsername);
        EditText edtPassword = findViewById(R.id.password);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnCancel = findViewById(R.id.btnCancel);
        TextView tvRegister = findViewById(R.id.tvRegister);

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentSignup = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intentSignup);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = edtUsername.getText().toString().trim();
                String password = edtPassword.getText().toString().trim();

                // Validate username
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

                // Validate password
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

                // Gọi login — kiểm tra null an toàn
                UserModel user = userRepository.loginUser(username, password);
                if (user == null) {
                    Toast.makeText(MainActivity.this, "Đã xảy ra lỗi, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (user.getId() > 0 && !TextUtils.isEmpty(user.getUsername())) {
                    SharedPreferences sharedPf = getSharedPreferences("USER_INFO", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPf.edit();
                    editor.putInt("ID_USER", user.getId());
                    editor.putString("USERNAME_USER", user.getUsername());
                    editor.putString("EMAIL_USER", user.getEmail());
                    editor.putInt("ROLE_USER", user.getRole());
                    editor.apply();

                    Toast.makeText(MainActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                    Bundle bundle = new Bundle();
                    bundle.putInt("ID_ACCOUNT", user.getId());
                    bundle.putString("USERNAME_ACCOUNT", user.getUsername());
                    bundle.putString("EMAIL_ACCOUNT", user.getEmail());
                    intent.putExtras(bundle);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Tên đăng nhập hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
                    edtPassword.setText("");
                    edtPassword.requestFocus();
                }
            }
        });
    }
}