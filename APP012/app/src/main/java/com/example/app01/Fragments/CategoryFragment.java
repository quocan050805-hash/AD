package com.example.app01.Fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app01.Activities.Categories.AddActivity;
import com.example.app01.Activities.Categories.EditActivity;
import com.example.app01.Adapters.CategoryAdapter;
import com.example.app01.R;
import com.example.app01.Repositories.CategoryRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryFragment extends Fragment {

    private static final int REQUEST_ADD_CATEGORY = 100;
    private static final int REQUEST_EDIT_CATEGORY = 101;

    private AutoCompleteTextView etSearchCategory;
    private Button btnCreate;
    private RecyclerView rvCategories;
    private TextView tvEmpty;

    private CategoryAdapter categoryAdapter;
    private CategoryRepository categoryRepository;

    private final String[] DEFAULT_SUGGESTIONS = {
        "AI", "Math", "Programming", "Security",
        "Java", "Python", "C#", "Cyber Security", "Lịch sử", "Văn học"
    };
    private ArrayList<String> suggestionList;
    private ArrayAdapter<String> searchAdapter;

    public CategoryFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        // Ánh xạ view
        etSearchCategory = view.findViewById(R.id.etSearchCategory);
        btnCreate        = view.findViewById(R.id.btnCreateCategory);
        rvCategories     = view.findViewById(R.id.rvCategories);
        tvEmpty          = view.findViewById(R.id.tvEmpty);

        // Khởi tạo repository
        categoryRepository = new CategoryRepository(getContext());

        // Thiết lập RecyclerView — 2 cột
        categoryAdapter = new CategoryAdapter(new ArrayList<>());
        rvCategories.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvCategories.setAdapter(categoryAdapter);

        // Nhấn vào category → mở EditActivity để chỉnh sửa
        categoryAdapter.setOnCategoryClickListener(category -> {
            Intent intent = new Intent(getActivity(), EditActivity.class);
            intent.putExtra("category_id",   category[0]);
            intent.putExtra("category_name", category[1]);
            intent.putExtra("category_desc", category[2] != null ? category[2] : "");
            startActivityForResult(intent, REQUEST_EDIT_CATEGORY);
        });

        // Load danh sách từ DB
        loadCategories();

        // Search suggestions
        initSearchData();
        setupSearchLogic();

        // Nút thêm category → mở AddActivity và chờ kết quả
        btnCreate.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddActivity.class);
            startActivityForResult(intent, REQUEST_ADD_CATEGORY);
        });

        return view;
    }

    // Nhận kết quả từ AddActivity / EditActivity
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == getActivity().RESULT_OK && data != null) {
            if (requestCode == REQUEST_ADD_CATEGORY && data.getBooleanExtra("added", false)) {
                loadCategories();
                Toast.makeText(getContext(), "Category mới đã được thêm!", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_EDIT_CATEGORY) {
                if (data.getBooleanExtra("updated", false)) {
                    loadCategories();
                    Toast.makeText(getContext(), "Đã cập nhật category!", Toast.LENGTH_SHORT).show();
                } else if (data.getBooleanExtra("deleted", false)) {
                    loadCategories();
                    Toast.makeText(getContext(), "Đã xóa category!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // Đọc toàn bộ category từ SQLite và cập nhật RecyclerView
    private void loadCategories() {
        List<String[]> list = categoryRepository.getAllCategories();
        categoryAdapter.updateData(list);

        // Hiện/ẩn thông báo rỗng
        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvCategories.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvCategories.setVisibility(View.VISIBLE);
        }
    }

    private void initSearchData() {
        suggestionList = new ArrayList<>(Arrays.asList(DEFAULT_SUGGESTIONS));

        SharedPreferences prefs = getActivity().getSharedPreferences("StudyAI_History", Context.MODE_PRIVATE);
        Set<String> historySet = prefs.getStringSet("search_history", new HashSet<>());
        for (String item : historySet) {
            if (!suggestionList.contains(item)) {
                suggestionList.add(0, item);
            }
        }
        searchAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_dropdown_item_1line, suggestionList);
        etSearchCategory.setAdapter(searchAdapter);
    }

    private void setupSearchLogic() {
        etSearchCategory.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            saveToHistory(selected);
        });
    }

    private void saveToHistory(String query) {
        SharedPreferences prefs = getActivity().getSharedPreferences("StudyAI_History", Context.MODE_PRIVATE);
        Set<String> historySet = new HashSet<>(prefs.getStringSet("search_history", new HashSet<>()));
        historySet.add(query);
        prefs.edit().putStringSet("search_history", historySet).apply();

        if (!suggestionList.contains(query)) {
            suggestionList.add(0, query);
            searchAdapter.notifyDataSetChanged();
        }
    }
}
