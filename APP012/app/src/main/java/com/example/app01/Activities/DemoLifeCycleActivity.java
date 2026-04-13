package com.example.app01.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app01.R;

public class DemoLifeCycleActivity extends AppCompatActivity {
    private final String LOG_ACTIVITY = "LOG_ACTIVITY";
    Button btnOtherActivity;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_life_cycle_the_first);
        Log.i(LOG_ACTIVITY, "*** onCreate is running ***");

        btnOtherActivity = findViewById(R.id.btnOtherActivity);
        btnOtherActivity.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent otherActivity = new Intent(DemoLifeCycleActivity.this, DemoLifeCycleActivity.class);
                startActivity(otherActivity);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.i(LOG_ACTIVITY, "*** onStart is running ***");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.i(LOG_ACTIVITY, "*** onResume is running ***");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.i(LOG_ACTIVITY, "*** onPause is running ***");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.i(LOG_ACTIVITY, "*** onStop is running ***");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.i(LOG_ACTIVITY, "*** onRestart is running ***");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.i(LOG_ACTIVITY, "*** onDestroy is running ***");
    }
}
