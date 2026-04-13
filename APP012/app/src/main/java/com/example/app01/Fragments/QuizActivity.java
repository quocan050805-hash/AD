package com.example.app01.Fragments;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.view.View;

import com.example.app01.R;
import com.google.android.material.card.MaterialCardView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    TextView questionText, timerText, progressText;
    RadioButton[] optionButtons = new RadioButton[4];
    ProgressBar progressBar, circularProgress;
    Button nextButton;

    List<Question> questions;
    int currentIndex = 0, score = 0, timePerQuestion;
    int selectedAnswerIndex = -1;
    boolean answered = false;
    CountDownTimer timer;
    ImageView[] optionIcons = new ImageView[4];
    MaterialCardView[] optionCards = new MaterialCardView[4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Khởi tạo view
        questionText = findViewById(R.id.questionText);
        timerText = findViewById(R.id.timerText);
        progressText = findViewById(R.id.progressText);
        progressBar = findViewById(R.id.progressBar);
        circularProgress = findViewById(R.id.circularProgress);
        nextButton = findViewById(R.id.nextButton);

        ImageView closeButton = findViewById(R.id.closeButton);
        closeButton.setOnClickListener(v -> {
            Intent intent = new Intent(QuizActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        optionButtons[0] = findViewById(R.id.option1);
        optionButtons[1] = findViewById(R.id.option2);
        optionButtons[2] = findViewById(R.id.option3);
        optionButtons[3] = findViewById(R.id.option4);

        optionIcons[0] = findViewById(R.id.icon1);
        optionIcons[1] = findViewById(R.id.icon2);
        optionIcons[2] = findViewById(R.id.icon3);
        optionIcons[3] = findViewById(R.id.icon4);

        optionCards[0] = findViewById(R.id.card1);
        optionCards[1] = findViewById(R.id.card2);
        optionCards[2] = findViewById(R.id.card3);
        optionCards[3] = findViewById(R.id.card4);

        timePerQuestion = getIntent().getIntExtra("time", 10);
        questions = QuizDataHolder.questions;

        nextButton.setOnClickListener(v -> {
            if (!answered) return;

            if (selectedAnswerIndex == questions.get(currentIndex).answerIndex) {
                score++;
            }

            currentIndex++;
            showQuestion();
        });

        showQuestion();
    }

    void showQuestion() {
        if (currentIndex >= questions.size()) {
            // Lưu đáp án và người dùng chọn
            if (answered && selectedAnswerIndex != -1) {
                questions.get(currentIndex-1).userAnswer = selectedAnswerIndex;
            }

            // Đến màn hình loading đợi
            Intent intent = new Intent(QuizActivity.this, LoadingActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("total", questions.size());
            intent.putExtra("isGeneratingFeedback", true); // Tạo feedback
            intent.putParcelableArrayListExtra("questions", new ArrayList<>(questions));
            startActivity(intent);
            finish();
            return;
        }

        // Reset trạng thái
        answered = false;
        selectedAnswerIndex = -1;
        nextButton.setEnabled(false);
        nextButton.setAlpha(0.5f);

        Question q = questions.get(currentIndex);
        questionText.setText(q.question);

        // Reset tất cả option
        for (int i = 0; i < 4; i++) {
            int index = i;

            optionButtons[i].setText(q.options.get(i));
            optionButtons[i].setChecked(false);
            optionButtons[i].setEnabled(true);

            // Reset màu card và ẩn icon
            optionCards[i].setCardBackgroundColor(getResources().getColor(android.R.color.white));
            optionIcons[i].setVisibility(View.GONE);

            // Gán sự kiện chọn
            optionButtons[i].setOnClickListener(v -> {
                if (!answered) {
                    answered = true;
                    selectedAnswerIndex = index;

                    questions.get(currentIndex).userAnswer = index;

                    highlightAnswer(q.answerIndex, selectedAnswerIndex);
                    enableNextButton();
                    timer.cancel();
                }
            });
        }

        // Cập nhật progress
        int currentQuestionNumber = currentIndex + 1;
        progressBar.setMax(questions.size());
        progressBar.setProgress(currentQuestionNumber);
        progressText.setText(currentQuestionNumber + "/" + questions.size());

        nextButton.setText(currentIndex == questions.size() - 1 ? "Xem kết quả" : "Câu tiếp theo");

        startTimer();
    }

    void highlightAnswer(int correct, int selected) {
        for (int i = 0; i < 4; i++) {
            optionIcons[i].setVisibility(View.GONE); // Reset icon

            optionCards[i].setCardBackgroundColor(getResources().getColor(android.R.color.white));

            if (i == correct) {
                optionCards[i].setCardBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
                optionIcons[i].setImageResource(R.drawable.ic_true);
                optionIcons[i].setVisibility(View.VISIBLE);
            } else if (i == selected) {
                optionCards[i].setCardBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
                optionIcons[i].setImageResource(R.drawable.ic_false);
                optionIcons[i].setVisibility(View.VISIBLE);
            }
        }
    }

    void enableNextButton() {
        nextButton.setEnabled(true);
        nextButton.setAlpha(1.0f);
    }

    void startTimer() {
        circularProgress.setMax(timePerQuestion);
        circularProgress.setProgress(timePerQuestion);

        timer = new CountDownTimer(timePerQuestion * 1000, 1000) {
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                timerText.setText(String.valueOf(secondsLeft));
                circularProgress.setProgress(secondsLeft);
            }

            public void onFinish() {
                answered = true;
                highlightAnswer(questions.get(currentIndex).answerIndex, -1);
                enableNextButton();
            }

        }.start();


    }
}