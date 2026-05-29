
package com.droid.stopwatch;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private TextView timeDisplay;
    private Button startBtn, lapBtn, resetBtn;
    private boolean running = false;
    private long startTime = 0;
    private final Handler handler = new Handler();
    private ArrayList<String> laps = new ArrayList<>();

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long elapsed = System.currentTimeMillis() - startTime;
            int ms = (int)(elapsed % 1000);
            int sec = (int)(elapsed / 1000) % 60;
            int min = (int)(elapsed / 60000) % 60;
            int hr = (int)(elapsed / 3600000);
            timeDisplay.setText(String.format("%02d:%02d:%02d.%03d", hr, min, sec, ms));
            handler.postDelayed(this, 10);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("StopWatch");
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(30,40,30,30);
        ll.setBackgroundColor(0xFF0D1117);

        timeDisplay = new TextView(this);
        timeDisplay.setText("00:00:00.000");
        timeDisplay.setTextSize(40);
        timeDisplay.setTextColor(0xFF58A6FF);
        timeDisplay.setGravity(android.view.Gravity.CENTER);
        timeDisplay.setTypeface(null, android.graphics.Typeface.BOLD);
        ll.addView(timeDisplay);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setPadding(0,30,0,20);

        startBtn = new Button(this); startBtn.setText("开始");
        startBtn.setBackgroundColor(0xFF00E676); startBtn.setTextColor(0xFF000000);
        btnRow.addView(startBtn);

        lapBtn = new Button(this); lapBtn.setText("计次");
        lapBtn.setBackgroundColor(0xFF21262D); lapBtn.setTextColor(0xFF58A6FF);
        btnRow.addView(lapBtn);

        resetBtn = new Button(this); resetBtn.setText("重置");
        resetBtn.setBackgroundColor(0xFFFF5252); resetBtn.setTextColor(0xFFFFFFFF);
        btnRow.addView(resetBtn);

        ll.addView(btnRow);

        final ListView lapList = new ListView(this);
        lapList.setBackgroundColor(0xFF161B22);
        ll.addView(lapList);

        setContentView(ll);

        startBtn.setOnClickListener(v -> {
            if (running) {
                handler.removeCallbacks(tick);
                startBtn.setText("继续");
                lapBtn.setEnabled(false);
            } else {
                if (startTime == 0) startTime = System.currentTimeMillis();
                else startTime = System.currentTimeMillis() - (System.currentTimeMillis() - startTime);
                handler.post(tick);
                startBtn.setText("暂停");
                lapBtn.setEnabled(true);
            }
            running = !running;
        });

        lapBtn.setOnClickListener(v -> {
            long elapsed = System.currentTimeMillis() - startTime;
            int ms = (int)(elapsed % 1000);
            int sec = (int)(elapsed / 1000) % 60;
            int min = (int)(elapsed / 60000) % 60;
            int hr = (int)(elapsed / 3600000);
            laps.add(String.format("#%d %02d:%02d:%02d.%03d", laps.size()+1, hr, min, sec, ms));
            lapList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, laps));
        });

        resetBtn.setOnClickListener(v -> {
            handler.removeCallbacks(tick);
            running = false;
            startTime = 0;
            timeDisplay.setText("00:00:00.000");
            startBtn.setText("开始");
            lapBtn.setEnabled(false);
            laps.clear();
            lapList.setAdapter(null);
        });
    }
}
