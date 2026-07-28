package com.example.stopwatch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Bundle keys for state restoration
    private static final String KEY_IS_RUNNING = "key_is_running";
    private static final String KEY_START_TIME = "key_start_time";
    private static final String KEY_ACCUMULATED_TIME = "key_accumulated_time";
    private static final String KEY_LAST_LAP_TIME = "key_last_lap_time";
    private static final String KEY_LAP_LIST = "key_lap_list";

    // UI Components
    private TextView tvStatusBadge;
    private TextView tvMainTime;
    private TextView tvMilliseconds;
    private MaterialButton btnReset;
    private MaterialButton btnStartPause;
    private MaterialButton btnLap;
    private TextView tvLapCount;
    private TextView tvEmptyLaps;
    private RecyclerView rvLaps;

    // Timer Logic Fields
    private boolean isRunning = false;
    private long startTime = 0L;
    private long accumulatedTime = 0L;
    private long lastLapTime = 0L;

    // Lap List & Adapter
    private final ArrayList<LapItem> lapList = new ArrayList<>();
    private LapAdapter lapAdapter;

    // Handler for UI update loop
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                long now = SystemClock.elapsedRealtime();
                long totalElapsedMs = accumulatedTime + (now - startTime);
                updateTimerDisplay(totalElapsedMs);
                handler.postDelayed(this, 30); // ~33 FPS refresh
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            updateUIState();
            updateTimerDisplay(0L);
        }

        setupClickListeners();
    }

    private void initViews() {
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvMainTime = findViewById(R.id.tvMainTime);
        tvMilliseconds = findViewById(R.id.tvMilliseconds);
        btnReset = findViewById(R.id.btnReset);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnLap = findViewById(R.id.btnLap);
        tvLapCount = findViewById(R.id.tvLapCount);
        tvEmptyLaps = findViewById(R.id.tvEmptyLaps);
        rvLaps = findViewById(R.id.rvLaps);
    }

    private void setupRecyclerView() {
        lapAdapter = new LapAdapter(lapList);
        rvLaps.setLayoutManager(new LinearLayoutManager(this));
        rvLaps.setAdapter(lapAdapter);
    }

    private void setupClickListeners() {
        btnStartPause.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetTimer());

        btnLap.setOnClickListener(v -> recordLap());
    }

    private void startTimer() {
        isRunning = true;
        startTime = SystemClock.elapsedRealtime();
        handler.post(timerRunnable);
        updateUIState();
    }

    private void pauseTimer() {
        if (isRunning) {
            long now = SystemClock.elapsedRealtime();
            accumulatedTime += (now - startTime);
            isRunning = false;
            handler.removeCallbacks(timerRunnable);
            updateTimerDisplay(accumulatedTime);
            updateUIState();
        }
    }

    private void resetTimer() {
        isRunning = false;
        handler.removeCallbacks(timerRunnable);
        startTime = 0L;
        accumulatedTime = 0L;
        lastLapTime = 0L;

        int size = lapList.size();
        lapList.clear();
        lapAdapter.notifyItemRangeRemoved(0, size);

        updateTimerDisplay(0L);
        updateUIState();
    }

    private void recordLap() {
        long currentTotalMs = accumulatedTime + (isRunning ? (SystemClock.elapsedRealtime() - startTime) : 0L);
        long lapTimeMs = currentTotalMs - lastLapTime;
        int lapNumber = lapList.size() + 1;

        LapItem newLap = new LapItem(lapNumber, lapTimeMs, currentTotalMs);
        lapList.add(0, newLap); // Newest lap at the top
        lastLapTime = currentTotalMs;

        lapAdapter.notifyItemInserted(0);
        rvLaps.scrollToPosition(0);

        updateLapListVisibility();
    }

    private void updateTimerDisplay(long totalTimeMs) {
        long hundredths = (totalTimeMs % 1000) / 10;
        long seconds = (totalTimeMs / 1000) % 60;
        long minutes = (totalTimeMs / (1000 * 60)) % 60;
        long hours = (totalTimeMs / (1000 * 60 * 60));

        String mainTimeString;
        if (hours > 0) {
            mainTimeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            mainTimeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        }

        tvMainTime.setText(mainTimeString);
        tvMilliseconds.setText(String.format(Locale.getDefault(), "%02d", hundredths));
    }

    private void updateUIState() {
        if (isRunning) {
            // Status Badge
            tvStatusBadge.setText(R.string.status_running);
            tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.neon_green));

            // Start/Pause Button -> PAUSE
            btnStartPause.setText(R.string.btn_pause);
            btnStartPause.setIconResource(R.drawable.ic_pause);
            btnStartPause.setBackgroundResource(R.drawable.btn_pause_bg);
            btnStartPause.setEnabled(true);

            // Reset Button -> ENABLED
            btnReset.setEnabled(true);

            // Lap Button -> ENABLED
            btnLap.setEnabled(true);

        } else if (accumulatedTime > 0) {
            // Status Badge -> PAUSED
            tvStatusBadge.setText(R.string.status_paused);
            tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.amber_warning));

            // Start/Pause Button -> RESUME
            btnStartPause.setText(R.string.btn_resume);
            btnStartPause.setIconResource(R.drawable.ic_play);
            btnStartPause.setBackgroundResource(R.drawable.btn_start_bg);
            btnStartPause.setEnabled(true);

            // Reset Button -> ENABLED
            btnReset.setEnabled(true);

            // Lap Button -> DISABLED while paused
            btnLap.setEnabled(false);

        } else {
            // Status Badge -> READY / STOPPED
            tvStatusBadge.setText(R.string.status_ready);
            tvStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

            // Start/Pause Button -> START
            btnStartPause.setText(R.string.btn_start);
            btnStartPause.setIconResource(R.drawable.ic_play);
            btnStartPause.setBackgroundResource(R.drawable.btn_start_bg);
            btnStartPause.setEnabled(true);

            // Reset Button -> DISABLED
            btnReset.setEnabled(false);

            // Lap Button -> DISABLED
            btnLap.setEnabled(false);
        }

        updateLapListVisibility();
    }

    private void updateLapListVisibility() {
        int count = lapList.size();
        tvLapCount.setText(String.format(Locale.getDefault(), "%d Laps", count));
        if (count == 0) {
            tvEmptyLaps.setVisibility(View.VISIBLE);
            rvLaps.setVisibility(View.GONE);
        } else {
            tvEmptyLaps.setVisibility(View.GONE);
            rvLaps.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isRunning) {
            handler.post(timerRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_IS_RUNNING, isRunning);
        outState.putLong(KEY_START_TIME, startTime);
        outState.putLong(KEY_ACCUMULATED_TIME, accumulatedTime);
        outState.putLong(KEY_LAST_LAP_TIME, lastLapTime);
        outState.putParcelableArrayList(KEY_LAP_LIST, lapList);
    }

    private void restoreState(Bundle savedInstanceState) {
        isRunning = savedInstanceState.getBoolean(KEY_IS_RUNNING, false);
        startTime = savedInstanceState.getLong(KEY_START_TIME, 0L);
        accumulatedTime = savedInstanceState.getLong(KEY_ACCUMULATED_TIME, 0L);
        lastLapTime = savedInstanceState.getLong(KEY_LAST_LAP_TIME, 0L);

        ArrayList<LapItem> savedLaps;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            savedLaps = savedInstanceState.getParcelableArrayList(KEY_LAP_LIST, LapItem.class);
        } else {
            @SuppressWarnings("deprecation")
            ArrayList<LapItem> legacyLaps = savedInstanceState.getParcelableArrayList(KEY_LAP_LIST);
            savedLaps = legacyLaps;
        }
        if (savedLaps != null) {
            lapList.clear();
            lapList.addAll(savedLaps);
            lapAdapter.notifyDataSetChanged();
        }

        long currentElapsed = accumulatedTime + (isRunning ? (SystemClock.elapsedRealtime() - startTime) : 0L);
        updateTimerDisplay(currentElapsed);
        updateUIState();

        if (isRunning) {
            handler.post(timerRunnable);
        }
    }
}
