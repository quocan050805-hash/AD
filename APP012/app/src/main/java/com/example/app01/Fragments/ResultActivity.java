package com.example.app01.Fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;

import java.util.List;

public class ResultActivity extends AppCompatActivity {
    private ImageView star1, star2, star3;
    private TextView tvScore;
    private ImageButton closeButton;
    private List<Question> questions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        questions = getIntent().getParcelableArrayListExtra("questions");
        String feedback = getIntent().getStringExtra("feedback");

        tvScore = findViewById(R.id.tvScore);
        star1 = findViewById(R.id.star1);
        star2 = findViewById(R.id.star2);
        star3 = findViewById(R.id.star3);
        closeButton = findViewById(R.id.closeButton);

        // Cập nhật điểm
        tvScore.setText("Bạn đúng " + score + "/" + total + " câu!");

        // Hiển thị số sao tùy theo % đúng
        float percentage = (float) score / total;

        // Thêm vào onCreate sau khi cập nhật điểm
        TextView tvResult = findViewById(R.id.tvResult);

        questions = getIntent().getParcelableArrayListExtra("questions");

        if (percentage == 1f) {
            setStars(R.drawable.win_star, R.drawable.win_star, R.drawable.win_star);
            tvResult.setText("Tuyệt vời! 🌟🌟🌟");
        } else if (percentage >= 0.5f) {
            setStars(R.drawable.win_star, R.drawable.win_star, R.drawable.lose_star);
            tvResult.setText("Giỏi lắm! 🌟🌟");
        } else if (percentage >= 0.25f) {
            setStars(R.drawable.win_star, R.drawable.lose_star, R.drawable.lose_star);
            tvResult.setText("Tiếp tục cố gắng! 🌟");
        } else {
            setStars(R.drawable.lose_star, R.drawable.lose_star, R.drawable.lose_star);
            tvResult.setText("Đừng bỏ cuộc nhé! 💪");
        }

        // Nút Play Again
        findViewById(R.id.btnPlayAgain).setOnClickListener(v -> goToMain());

        // Nút Close
        closeButton.setOnClickListener(v -> goToMain());

        findViewById(R.id.viewFeedbackBtn).setOnClickListener(v -> {
            if (feedback != null && !feedback.isEmpty()) {
                showFeedbackDialog(feedback);
            } else {
                GeminiApi.generateFeedback(questions, generatedFeedback -> {
                    runOnUiThread(() -> showFeedbackDialog(generatedFeedback));
                });
            }
        });
    }

    private void setStars(int s1, int s2, int s3) {
        star1.setImageResource(s1);
        star2.setImageResource(s2);
        star3.setImageResource(s3);
    }

    private void goToMain() {
        Intent intent = new Intent(ResultActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showFeedbackDialog(String feedback) {
        new AlertDialog.Builder(this)
                .setTitle("Nhận xét của Dr. AI")
                .setMessage(feedback)
                .setPositiveButton("OK", null)
                .show();
    }
}
