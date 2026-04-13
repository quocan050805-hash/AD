package com.example.app01.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;

import java.util.ArrayList;
import java.util.List;

public class LoadingActivity extends AppCompatActivity {
    ProgressBar progressBar;
    TextView loadingText;
    String subject;
    int count, time;
    boolean isGeneratingFeedback = false;
    int score, total;
    ArrayList<Question> questions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        progressBar = findViewById(R.id.progressBar);
        loadingText = findViewById(R.id.loadingText);

        isGeneratingFeedback = getIntent().getBooleanExtra("isGeneratingFeedback", false);

        if (isGeneratingFeedback) {
            // ── Chế độ tạo feedback sau khi làm xong quiz ──
            score     = getIntent().getIntExtra("score", 0);
            total     = getIntent().getIntExtra("total", 0);
            questions = getIntent().getParcelableArrayListExtra("questions");

            loadingText.setText("Đang phân tích kết quả bài kiểm tra...");

            GeminiApi.generateFeedback(questions, new GeminiApi.OnFeedbackReady() {
                @Override
                public void onReady(String feedback) {
                    Intent intent = new Intent(LoadingActivity.this, ResultActivity.class);
                    intent.putExtra("score", score);
                    intent.putExtra("total", total);
                    intent.putParcelableArrayListExtra("questions", questions);
                    intent.putExtra("feedback", feedback != null ? feedback : "Không thể tạo phản hồi.");
                    startActivity(intent);
                    finish();
                }
            });

        } else {
            // ── Chế độ tạo câu hỏi quiz ──
            subject = getIntent().getStringExtra("subject");
            count   = getIntent().getIntExtra("count", 5);
            time    = getIntent().getIntExtra("time", 10);

            loadingText.setText("Đang tạo câu hỏi cho bạn...");

            GeminiApi.generateQuestions(subject, count, new GeminiApi.OnQuestionsReady() {
                @Override
                public void onReady(List<Question> questions) {
                    // ✅ FIX: Kiểm tra null trước khi chuyển màn hình
                    if (questions == null || questions.isEmpty()) {
                        Toast.makeText(LoadingActivity.this,
                                "Không thể tạo câu hỏi. Kiểm tra kết nối mạng và thử lại.",
                                Toast.LENGTH_LONG).show();
                        finish(); // Quay lại màn hình trước
                        return;
                    }

                    // ✅ Có câu hỏi → chuyển sang QuizActivity
                    QuizDataHolder.questions = questions;
                    Intent intent = new Intent(LoadingActivity.this, QuizActivity.class);
                    intent.putExtra("subject", subject);
                    intent.putExtra("count", count);
                    intent.putExtra("time", time);
                    startActivity(intent);
                    finish();
                }
            });
        }
    }
}