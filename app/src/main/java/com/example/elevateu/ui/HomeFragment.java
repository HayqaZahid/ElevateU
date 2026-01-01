package com.example.elevateu.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.elevateu.BreathingView;
import com.example.elevateu.LoginActivity;
import com.example.elevateu.R;
import com.example.elevateu.db.DBHelper;

public class HomeFragment extends Fragment {

    private static final String ARG_EMAIL = "email";
    private String userEmail;

    // Timer variables
    private Handler breathingTimerHandler = new Handler();
    private Runnable breathingTimerRunnable;
    private int remainingSeconds = 23;
    private boolean isTimerRunning = false;
    private TextView timerDisplay;
    private BreathingView breathingView;
    private Button startBtn;

    public static HomeFragment newInstance(String email) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userEmail = getArguments().getString(ARG_EMAIL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        TextView greeting = view.findViewById(R.id.homeGreeting);
        TextView quote = view.findViewById(R.id.homeQuote);
        breathingView = view.findViewById(R.id.breathingView);
        startBtn = view.findViewById(R.id.btnStartBreath);
        Button logoutBtn = view.findViewById(R.id.btnLogoutHome);

        // Find the timer display TextView
        timerDisplay = view.findViewById(R.id.tvTimerDisplay);

        // Initialize timer display
        if (timerDisplay != null) {
            timerDisplay.setText(remainingSeconds + "s");
        }

        // Set greeting with user email
        if (userEmail != null && !userEmail.isEmpty()) {
            String name = userEmail.split("@")[0];
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            greeting.setText("Welcome back, " + name + " 🌙");
        }

        // Motivational quotes
        String[] quotes = {
                "Peace begins with a single breath. Find your center.",
                "Your mind is a garden. Nourish it with calm thoughts.",
                "In the silence between breaths, find your true self.",
                "Every inhale is an opportunity, every exhale a release.",
                "The present moment is where serenity resides."
        };
        int randomIndex = (int) (Math.random() * quotes.length);
        quote.setText(quotes[randomIndex]);

        // Initialize the timer runnable
        breathingTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (remainingSeconds > 0 && isTimerRunning) {
                    remainingSeconds--;

                    // Update the timer display
                    if (timerDisplay != null) {
                        timerDisplay.setText(remainingSeconds + "s");
                    }

                    // Schedule the next update in 1 second
                    breathingTimerHandler.postDelayed(this, 1000);
                } else if (remainingSeconds == 0 && isTimerRunning) {
                    // Timer finished naturally
                    isTimerRunning = false;
                    startBtn.setEnabled(true);
                    startBtn.setText("BEGIN SESSION");

                    if (breathingView != null) {
                        breathingView.stopPulsing();
                    }

                    // ✅ SAVE BREATHING SESSION TO DATABASE
                    if (userEmail != null && getContext() != null) {
                        DBHelper db = new DBHelper(getContext());
                        db.saveBreathingSession(userEmail, 23);
                        db.close();

                        Toast.makeText(getActivity(), "Session saved!", Toast.LENGTH_SHORT).show();
                    }

                    Toast.makeText(getActivity(), "Session Complete!", Toast.LENGTH_SHORT).show();
                }
            }
        };

        // Start/Stop breathing exercise
        startBtn.setOnClickListener(v -> {
            if (!isTimerRunning) {
                // START the session
                isTimerRunning = true;
                if (breathingView != null) {
                    breathingView.startPulsing();
                }
                startBtn.setText("STOP SESSION");
                startBtn.setEnabled(true);

                // Reset timer if it was 0
                if (remainingSeconds == 0) {
                    remainingSeconds = 23;
                    if (timerDisplay != null) {
                        timerDisplay.setText(remainingSeconds + "s");
                    }
                }

                // Start the countdown timer
                breathingTimerHandler.post(breathingTimerRunnable);

            } else {
                // STOP the session
                isTimerRunning = false;
                breathingTimerHandler.removeCallbacks(breathingTimerRunnable);
                startBtn.setText("BEGIN SESSION");
                if (breathingView != null) {
                    breathingView.stopPulsing();
                }
                Toast.makeText(getActivity(), "Session Stopped", Toast.LENGTH_SHORT).show();
            }
        });

        // Logout button
        logoutBtn.setOnClickListener(v -> {
            // Stop timer if running
            if (isTimerRunning) {
                breathingTimerHandler.removeCallbacks(breathingTimerRunnable);
                if (breathingView != null) {
                    breathingView.stopPulsing();
                }
            }

            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        // YouTube Link
        TextView zenFlowText = view.findViewById(R.id.zenFlowText);
        if (zenFlowText != null) {
            zenFlowText.setOnClickListener(v -> {
                try {
                    String videoUrl = "https://www.youtube.com/watch?v=yzIR0l0rGfM";
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(videoUrl));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(getActivity(), "Cannot open video", Toast.LENGTH_SHORT).show();
                }
            });
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isTimerRunning && remainingSeconds != 23) {
            remainingSeconds = 23;
            if (timerDisplay != null) {
                timerDisplay.setText(remainingSeconds + "s");
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (breathingTimerHandler != null) {
            breathingTimerHandler.removeCallbacks(breathingTimerRunnable);
        }
    }
}