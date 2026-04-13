package com.example.app01.Activities.Categories;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;
import com.example.app01.Repositories.CategoryRepository;

public class AddActivity extends AppCompatActivity {

    EditText edtName, edtDesc;
    Button btnAdd;
    CategoryRepository categoryRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        categoryRepository = new CategoryRepository(this);

        edtName = findViewById(R.id.edtName);
        edtDesc = findViewById(R.id.edtDesc);
        btnAdd  = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên category", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lưu vào SQLite
            long result = categoryRepository.saveNewCategory(name, desc);

            if (result != -1) {
                Toast.makeText(this, "Đã thêm: " + name, Toast.LENGTH_SHORT).show();
                // Báo về CategoryFragment biết đã thêm thành công
                Intent resultIntent = new Intent();
                resultIntent.putExtra("added", true);
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Thêm thất bại, thử lại!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
