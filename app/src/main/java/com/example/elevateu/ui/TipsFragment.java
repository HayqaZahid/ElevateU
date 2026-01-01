package com.example.elevateu.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.elevateu.R;
import com.example.elevateu.db.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class TipsFragment extends Fragment {

    private static final String ARG_MOOD = "mood";
    private String selectedMood;
    private DBHelper db;

    public static TipsFragment newInstance(String mood) {
        TipsFragment fragment = new TipsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MOOD, mood);
        fragment.setArguments(args);
        return fragment;
    }

    // Default constructor for general tips
    public static TipsFragment newInstance() {
        return new TipsFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            selectedMood = getArguments().getString(ARG_MOOD);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tips, container, false);

        TextView title = view.findViewById(R.id.tipsTitle);
        TextView subtitle = view.findViewById(R.id.tipsSubtitle);
        ListView listView = view.findViewById(R.id.tipsList);

        db = new DBHelper(getContext());

        // Check if we have a mood
        if (selectedMood != null && !selectedMood.isEmpty()) {
            // Show mood-specific tips
            title.setText("Tips for " + selectedMood + " Mood 💡");
            subtitle.setText("Personalized wellness practices");

            // Load tips from database
            List<String> tips = db.getTipsByMood(selectedMood);

            // Use CUSTOM layout instead of simple_list_item_1
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                    getContext(),
                    R.layout.tip_item,  // CUSTOM LAYOUT
                    android.R.id.text1,
                    tips
            );
            listView.setAdapter(adapter);

            Toast.makeText(getContext(), "Showing " + selectedMood + " tips", Toast.LENGTH_SHORT).show();
        } else {
            // Show general tips
            title.setText("General Wellness Tips 💡");
            subtitle.setText("Daily practices for mental health");

            List<String> generalTips = new ArrayList<>();
            generalTips.add("💧 Drink water regularly throughout the day");
            generalTips.add("🌞 Get some sunlight every morning");
            generalTips.add("🚶 Take a 10-minute walk daily");
            generalTips.add("📝 Write down 3 things you're grateful for");
            generalTips.add("😴 Maintain a consistent sleep schedule");
            generalTips.add("📱 Take breaks from screens every hour");
            generalTips.add("🧘 Practice deep breathing for 5 minutes");
            generalTips.add("👥 Connect with a friend or loved one");
            generalTips.add("🎵 Listen to calming music");
            generalTips.add("🌱 Spend time in nature");
            generalTips.add("📖 Read something inspiring");
            generalTips.add("🍎 Eat nutritious meals");

            // Use CUSTOM layout instead of simple_list_item_1
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                    getContext(),
                    R.layout.tip_item,  // CUSTOM LAYOUT
                    android.R.id.text1,
                    generalTips
            );
            listView.setAdapter(adapter);

            Toast.makeText(getContext(), "General wellness tips", Toast.LENGTH_SHORT).show();
        }

        return view;
    }
}