package com.example.app01.Fragments;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;

public class MainActivity extends AppCompatActivity {

    EditText subjectInput;
    TextView questionCountText, timerInput;
    SeekBar questionCountSeekBar, timerSeekBar;
    Button generateBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ
        subjectInput = findViewById(R.id.subjectInput);
        questionCountText = findViewById(R.id.questionCountText);
        questionCountSeekBar = findViewById(R.id.questionCountSeekBar);
        timerInput = findViewById(R.id.timerInput);
        timerSeekBar = findViewById(R.id.timerSeekBar);
        generateBtn = findViewById(R.id.generateBtn);

        // Thiết lập SeekBar cho số câu hỏi
        questionCountSeekBar.setMax(27); // từ 3 đến 30 → max = 30 - 3
        questionCountSeekBar.setProgress(7); // 10
        questionCountText.setText("10 câu hỏi");

        questionCountSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int questionCount = progress + 3;
                questionCountText.setText(questionCount + " câu hỏi");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Thiết lập SeekBar cho thời gian
        timerSeekBar.setMax(60);
        timerSeekBar.setProgress(30);
        timerInput.setText("30 giây");

        timerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int seconds = Math.max(progress, 5);
                timerInput.setText(seconds + " giây");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Xử lý khi nhấn nút "TẠO QUIZ"
        generateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String subject = subjectInput.getText().toString().trim();

                if (subject.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập chủ đề", Toast.LENGTH_SHORT).show();
                    return;
                }

                int count = questionCountSeekBar.getProgress() + 3;
                int time = Math.max(timerSeekBar.getProgress(), 5);

                // Chuyển sang màn hình Loading
                Intent intent = new Intent(MainActivity.this, LoadingActivity.class);
                intent.putExtra("subject", subject);
                intent.putExtra("count", count);
                intent.putExtra("time", time);
                startActivity(intent);
            }
        });
    }
}
