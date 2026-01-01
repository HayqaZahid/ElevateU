package com.example.elevateu.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.elevateu.R;
import com.example.elevateu.db.DBHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MoodFragment extends Fragment {

    private static final String ARG_EMAIL = "email";
    private String userEmail;

    public static MoodFragment newInstance(String email) {
        MoodFragment fragment = new MoodFragment();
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
        View view = inflater.inflate(R.layout.fragment_mood, container, false);

        Button happyBtn = view.findViewById(R.id.moodHappy);
        Button calmBtn = view.findViewById(R.id.moodCalm);
        Button sadBtn = view.findViewById(R.id.moodSad);
        Button anxiousBtn = view.findViewById(R.id.moodAnxious);

        happyBtn.setOnClickListener(v -> saveMoodAndNavigate("Happy"));
        calmBtn.setOnClickListener(v -> saveMoodAndNavigate("Calm"));
        sadBtn.setOnClickListener(v -> saveMoodAndNavigate("Sad"));
        anxiousBtn.setOnClickListener(v -> saveMoodAndNavigate("Anxious"));

        return view;
    }

    private void saveMoodAndNavigate(String mood) {
        // Create timestamp
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        // Save to database
        if (userEmail != null && getContext() != null) {
            DBHelper db = new DBHelper(getContext());
            db.saveMood(userEmail, mood, currentDate);
            db.close();

            Toast.makeText(getContext(), mood + " mood saved!", Toast.LENGTH_SHORT).show();
        }

        // Navigate to TipsFragment
        TipsFragment tipsFragment = TipsFragment.newInstance(mood);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, tipsFragment)
                .addToBackStack("mood_to_tips")
                .commit();
    }
}