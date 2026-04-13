package com.example.app01.Activities.Categories;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;
import com.example.app01.Repositories.CategoryRepository;

public class EditActivity extends AppCompatActivity {

    EditText edtName, edtDesc;
    Button btnSave, btnDelete;
    CategoryRepository categoryRepository;

    String categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_category);

        categoryRepository = new CategoryRepository(this);

        edtName   = findViewById(R.id.edtEditName);
        edtDesc   = findViewById(R.id.edtEditDesc);
        btnSave   = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        // Nhận dữ liệu từ CategoryFragment
        categoryId = getIntent().getStringExtra("category_id");
        String name = getIntent().getStringExtra("category_name");
        String desc = getIntent().getStringExtra("category_desc");

        edtName.setText(name);
        edtDesc.setText(desc);

        // Lưu thay đổi
        btnSave.setOnClickListener(v -> {
            String newName = edtName.getText().toString().trim();
            String newDesc = edtDesc.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên category", Toast.LENGTH_SHORT).show();
                return;
            }

            int rows = categoryRepository.updateCategory(categoryId, newName, newDesc);
            if (rows > 0) {
                Intent result = new Intent();
                result.putExtra("updated", true);
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại, thử lại!", Toast.LENGTH_SHORT).show();
            }
        });

        // Xóa category (có xác nhận)
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Xóa category")
                .setMessage("Bạn có chắc muốn xóa category này không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int rows = categoryRepository.deleteCategory(categoryId);
                    if (rows > 0) {
                        Intent result = new Intent();
                        result.putExtra("deleted", true);
                        setResult(RESULT_OK, result);
                        finish();
                    } else {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
        });
    }
}
