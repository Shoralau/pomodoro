package com.cindyvalencia.pomodoro;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private long startTimeMillis = 25 * 60 * 1000;
    private long timeLeftMillis = startTimeMillis;
    private CountDownTimer countDownTimer;
    private boolean isTimerRunning;

    private TextView tvTimer;
    private ProgressBar progressBar;
    private Button btnStart, btnResume, btnReset;
    private Button btnPomodoro, btnShort, btnLong, btnTask;
    private LinearLayout layoutPause;

    private static final String CHANNEL_ID = "PomodoroAlarmChannel";
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        createNotificationChannel();
        checkNotificationPermission(); // Minta izin notifikasi untuk Android 13+

        tvTimer = findViewById(R.id.tv_timer);
        progressBar = findViewById(R.id.circular_timer);
        btnStart = findViewById(R.id.btnStart);
        btnResume = findViewById(R.id.btnResume);
        btnReset = findViewById(R.id.btnReset);
        btnPomodoro = findViewById(R.id.btnPomodoro);
        btnShort = findViewById(R.id.btnShort);
        btnLong = findViewById(R.id.btnLong);
        btnTask = findViewById(R.id.btnTask);
        layoutPause = findViewById(R.id.layout_pause);

        btnStart.setOnClickListener(v -> startTimer());
        btnResume.setOnClickListener(v -> startTimer());
        btnReset.setOnClickListener(v -> resetTimer());

        btnPomodoro.setOnClickListener(v -> setTimer(25));
        btnShort.setOnClickListener(v -> setTimer(5));
        btnLong.setOnClickListener(v -> setTimer(15));

        btnTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TaskActivity.class);
            startActivity(intent);
        });

        updateCountDownText();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Pomodoro Alarm";
            String description = "Notifikasi suara alarm saat timer selesai";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            // Mengatur suara alarm untuk channel
            Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();
            channel.setSound(alarmSound, audioAttributes);
            
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void sendNotification() {
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Pomodoro")
                .setContentText("Waktu habis! Ayo kembali fokus!")
                .setSound(alarmSound)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(1, builder.build());
        }
    }

    private void setTimer(int minutes) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        startTimeMillis = (long) minutes * 60 * 1000;
        timeLeftMillis = startTimeMillis;
        updateCountDownText();
        showStartButton();
    }

    private void startTimer() {
        progressBar.setMax((int) (startTimeMillis / 1000));
        countDownTimer = new CountDownTimer(timeLeftMillis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timeLeftMillis = 0;
                updateCountDownText();
                sendNotification();
                
                // Ubah tombol menjadi Reset ketika selesai
                btnStart.setText("Reset");
                btnStart.setOnClickListener(v -> resetTimer());
            }
        }.start();

        isTimerRunning = true;
        showPauseButton();
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        showResumeResetButtons();
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftMillis = startTimeMillis;
        updateCountDownText();
        showStartButton();
    }

    private void showStartButton() {
        btnStart.setVisibility(View.VISIBLE);
        btnStart.setText("Start");
        btnStart.setOnClickListener(v -> startTimer());
        layoutPause.setVisibility(View.GONE);
    }

    private void showPauseButton() {
        btnStart.setVisibility(View.VISIBLE);
        btnStart.setText("Pause");
        btnStart.setOnClickListener(v -> pauseTimer());
        layoutPause.setVisibility(View.GONE);
    }

    private void showResumeResetButtons() {
        btnStart.setVisibility(View.GONE);
        layoutPause.setVisibility(View.VISIBLE);
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftMillis / 1000) / 60;
        int seconds = (int) (timeLeftMillis / 1000) % 60;

        String timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeLeftFormatted);

        int progress = (int) (timeLeftMillis / 1000);
        progressBar.setProgress(progress);
    }
}