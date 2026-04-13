package com.example.app01.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.app01.R;

public class QuestionFragment extends Fragment {

    EditText subjectInput;
    TextView questionCountText, timerInput;
    SeekBar questionCountSeekBar, timerSeekBar;
    Button generateBtn;

    public QuestionFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_question, container, false);

        // Ánh xạ view
        subjectInput        = view.findViewById(R.id.subjectInput);
        questionCountText   = view.findViewById(R.id.questionCountText);
        questionCountSeekBar = view.findViewById(R.id.questionCountSeekBar);
        timerInput          = view.findViewById(R.id.timerInput);
        timerSeekBar        = view.findViewById(R.id.timerSeekBar);
        generateBtn         = view.findViewById(R.id.generateBtn);

        // Thiết lập SeekBar số câu hỏi (3 → 30)
        questionCountSeekBar.setMax(27);
        questionCountSeekBar.setProgress(7); // mặc định 10 câu
        questionCountText.setText("10 câu hỏi");

        questionCountSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int questionCount = progress + 3;
                questionCountText.setText(questionCount + " câu hỏi");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Thiết lập SeekBar thời gian (5 → 60 giây)
        timerSeekBar.setMax(60);
        timerSeekBar.setProgress(30); // mặc định 30 giây
        timerInput.setText("30 giây");

        timerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int seconds = Math.max(progress, 5);
                timerInput.setText(seconds + " giây");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Nút TẠO QUIZ → sang LoadingActivity
        generateBtn.setOnClickListener(v -> {
            String subject = subjectInput.getText().toString().trim();

            if (subject.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập chủ đề", Toast.LENGTH_SHORT).show();
                return;
            }

            int count = questionCountSeekBar.getProgress() + 3;
            int time  = Math.max(timerSeekBar.getProgress(), 5);

            Intent intent = new Intent(getActivity(), LoadingActivity.class);
            intent.putExtra("subject", subject);
            intent.putExtra("count", count);
            intent.putExtra("time", time);
            startActivity(intent);
        });

        return view;
    }
}