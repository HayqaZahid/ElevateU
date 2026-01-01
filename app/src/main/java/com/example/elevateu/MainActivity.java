package com.example.elevateu;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.elevateu.ui.HomeFragment;
import com.example.elevateu.ui.MoodFragment;
import com.example.elevateu.ui.ProfileFragment;
import com.example.elevateu.ui.TipsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String USER_EMAIL_KEY = "user_email";
    private String userEmail;
    private long backPressedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userEmail = getIntent().getStringExtra(USER_EMAIL_KEY);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Load home fragment by default
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, HomeFragment.newInstance(userEmail))
                    .commit();
        }

        // Set up bottom navigation - SIMPLIFIED
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String fragmentName = "";

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = HomeFragment.newInstance(userEmail);
                fragmentName = "Home";
            } else if (itemId == R.id.nav_mood) {
                selectedFragment = MoodFragment.newInstance(userEmail);
                fragmentName = "Mood";
            } else if (itemId == R.id.nav_tips) {
                // Always show general tips when clicking Tips tab
                selectedFragment = TipsFragment.newInstance("");
                fragmentName = "Tips";
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = ProfileFragment.newInstance(userEmail);
                fragmentName = "Profile";
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.container, selectedFragment)
                        .addToBackStack(null)
                        .commit();
                Toast.makeText(this, fragmentName, Toast.LENGTH_SHORT).show();
                return true;
            }

            return false;
        });
    }

    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                new AlertDialog.Builder(this)
                        .setTitle("Exit App")
                        .setMessage("Are you sure you want to exit?")
                        .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                        .setNegativeButton("No", null)
                        .show();
            } else {
                Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show();
            }
            backPressedTime = System.currentTimeMillis();
        }
    }
}