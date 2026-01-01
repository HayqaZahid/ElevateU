package com.example.elevateu.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.elevateu.LoginActivity;
import com.example.elevateu.R;
import com.example.elevateu.db.DBHelper;

import java.util.List;

public class ProfileFragment extends Fragment {

    private static final String ARG_EMAIL = "email";
    private String userEmail;

    public static ProfileFragment newInstance(String email) {
        ProfileFragment fragment = new ProfileFragment();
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
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView nameView = view.findViewById(R.id.profileName);
        TextView emailView = view.findViewById(R.id.profileEmail);
        Button logoutBtn = view.findViewById(R.id.btnLogout);

        // Display user info
        if (userEmail != null && !userEmail.isEmpty()) {
            String name = userEmail.split("@")[0];
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            nameView.setText(name);
            emailView.setText(userEmail);
        }

        // Load profile data
        loadProfileData(view);

        // Logout button
        logoutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        return view;
    }

    private void loadProfileData(View view) {
        if (userEmail == null || getContext() == null) return;

        try {
            DBHelper db = new DBHelper(getContext());

            // Get statistics
            int moodEntries = db.getTotalMoodEntries(userEmail);
            int breathingSessions = db.getTotalBreathingSessions(userEmail);
            int totalBreathingTime = db.getTotalBreathingTime(userEmail);
            String frequentMood = db.getMostFrequentMood(userEmail);

            // Get history
            List<String> moodHistory = db.getUserMoodHistory(userEmail);
            List<String> sessionHistory = db.getBreathingSessionHistory(userEmail);

            db.close();

            // Update statistics views
            TextView sessionsCount = view.findViewById(R.id.sessionsCount);
            TextView moodEntriesCount = view.findViewById(R.id.moodEntriesCount);
            TextView totalTime = view.findViewById(R.id.totalTime);
            TextView frequentMoodView = view.findViewById(R.id.frequentMood);

            if (sessionsCount != null) sessionsCount.setText(String.valueOf(breathingSessions));
            if (moodEntriesCount != null) moodEntriesCount.setText(String.valueOf(moodEntries));
            if (totalTime != null) {
                int minutes = totalBreathingTime / 60;
                if (minutes > 0) {
                    totalTime.setText(minutes + " min");
                } else {
                    totalTime.setText(totalBreathingTime + " sec");
                }
            }
            if (frequentMoodView != null) frequentMoodView.setText(frequentMood);

            // Update mood history
            LinearLayout moodHistoryContainer = view.findViewById(R.id.moodHistoryContainer);
            if (moodHistoryContainer != null) {
                moodHistoryContainer.removeAllViews();

                if (moodHistory.isEmpty()) {
                    TextView noData = new TextView(getContext());
                    noData.setText("No mood entries yet");
                    noData.setTextSize(14);
                    noData.setTextColor(0xFF808080);
                    noData.setPadding(16, 8, 16, 8);
                    moodHistoryContainer.addView(noData);
                } else {
                    for (String moodEntry : moodHistory) {
                        TextView moodItem = new TextView(getContext());
                        moodItem.setText("• " + moodEntry);
                        moodItem.setTextSize(14);
                        moodItem.setTextColor(0xFF4DF5E7);
                        moodItem.setPadding(16, 8, 16, 8);
                        moodHistoryContainer.addView(moodItem);
                    }
                }
            }

            // Update session history
            LinearLayout sessionHistoryContainer = view.findViewById(R.id.sessionHistoryContainer);
            if (sessionHistoryContainer != null) {
                sessionHistoryContainer.removeAllViews();

                if (sessionHistory.isEmpty()) {
                    TextView noData = new TextView(getContext());
                    noData.setText("No breathing sessions yet");
                    noData.setTextSize(14);
                    noData.setTextColor(0xFF808080);
                    noData.setPadding(16, 8, 16, 8);
                    sessionHistoryContainer.addView(noData);
                } else {
                    for (String session : sessionHistory) {
                        TextView sessionItem = new TextView(getContext());
                        sessionItem.setText("• " + session);
                        sessionItem.setTextSize(14);
                        sessionItem.setTextColor(0xFF4DF5E7);
                        sessionItem.setPadding(16, 8, 16, 8);
                        sessionHistoryContainer.addView(sessionItem);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to profile
        if (getView() != null && userEmail != null) {
            loadProfileData(getView());
        }
    }
}