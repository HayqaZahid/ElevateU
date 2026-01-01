package com.example.elevateu;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

public class SplashActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.appLogo);
        TextView appName = findViewById(R.id.appName);
        TextView tagline = findViewById(R.id.appTagline);
        View glowCircle = findViewById(R.id.glowCircle);
        View decorativeLine = findViewById(R.id.decorativeLine);

        // Particles
        View particle1 = findViewById(R.id.particle1);
        View particle2 = findViewById(R.id.particle2);
        View particle3 = findViewById(R.id.particle3);
        View particle4 = findViewById(R.id.particle4);

        // ========== GLOW CIRCLE ANIMATION ==========
        // Fade in and pulse
        AlphaAnimation glowFadeIn = new AlphaAnimation(0f, 0.4f);
        glowFadeIn.setDuration(1500);
        glowFadeIn.setStartOffset(200);
        glowCircle.startAnimation(glowFadeIn);

        ScaleAnimation glowPulse = new ScaleAnimation(
                1f, 1.1f, 1f, 1.1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        glowPulse.setDuration(2000);
        glowPulse.setRepeatMode(Animation.REVERSE);
        glowPulse.setRepeatCount(Animation.INFINITE);
        glowPulse.setStartOffset(1700);
        glowCircle.startAnimation(glowPulse);

        // ========== LOGO ANIMATION ==========
        // Zoom + Fade In + Rotation
        AnimationSet logoAnimSet = new AnimationSet(true);

        ScaleAnimation scaleAnim = new ScaleAnimation(
                0f, 1f, 0f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        scaleAnim.setDuration(1200);

        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(1200);

        logoAnimSet.addAnimation(scaleAnim);
        logoAnimSet.addAnimation(fadeIn);
        logo.startAnimation(logoAnimSet);

        // Subtle float animation for logo
        TranslateAnimation logoFloat = new TranslateAnimation(0, 0, 0, -15);
        logoFloat.setDuration(2000);
        logoFloat.setRepeatMode(Animation.REVERSE);
        logoFloat.setRepeatCount(Animation.INFINITE);
        logoFloat.setStartOffset(1200);
        logo.startAnimation(logoFloat);

        // ========== APP NAME ANIMATION ==========
        // Slide up + Fade with glow effect
        TranslateAnimation slideUp = new TranslateAnimation(0, 0, 50, 0);
        slideUp.setDuration(1000);
        slideUp.setStartOffset(800);

        AlphaAnimation nameFade = new AlphaAnimation(0f, 1f);
        nameFade.setDuration(1000);
        nameFade.setStartOffset(800);

        AnimationSet nameAnimSet = new AnimationSet(false);
        nameAnimSet.addAnimation(slideUp);
        nameAnimSet.addAnimation(nameFade);
        appName.startAnimation(nameAnimSet);

        // ========== DECORATIVE LINE ANIMATION ==========
        // Expand from center
        ScaleAnimation lineExpand = new ScaleAnimation(
                0f, 1f, 1f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        lineExpand.setDuration(800);
        lineExpand.setStartOffset(1400);

        AlphaAnimation lineFade = new AlphaAnimation(0f, 1f);
        lineFade.setDuration(800);
        lineFade.setStartOffset(1400);

        AnimationSet lineAnimSet = new AnimationSet(false);
        lineAnimSet.addAnimation(lineExpand);
        lineAnimSet.addAnimation(lineFade);
        decorativeLine.startAnimation(lineAnimSet);

        // ========== TAGLINE ANIMATION ==========
        AlphaAnimation taglineFade = new AlphaAnimation(0f, 1f);
        taglineFade.setDuration(1000);
        taglineFade.setStartOffset(1800);
        tagline.startAnimation(taglineFade);

        // ========== FLOATING PARTICLES ANIMATION ==========
        animateParticle(particle1, 3000, 0);
        animateParticle(particle2, 4000, 500);
        animateParticle(particle3, 3500, 300);
        animateParticle(particle4, 4500, 700);

        // ========== NAVIGATE TO LOGIN ==========
        new Handler().postDelayed(() -> {
            View rootView = findViewById(android.R.id.content);
            AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
            fadeOut.setDuration(600);
            fadeOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            rootView.startAnimation(fadeOut);
        }, 3500);
    }

    // Helper method for particle animation
    private void animateParticle(View particle, int duration, int startOffset) {
        // Float up and down
        TranslateAnimation floatAnim = new TranslateAnimation(
                0, 0, 0, -40
        );
        floatAnim.setDuration(duration);
        floatAnim.setRepeatMode(Animation.REVERSE);
        floatAnim.setRepeatCount(Animation.INFINITE);
        floatAnim.setStartOffset(startOffset);

        // Fade in and out
        AlphaAnimation fadeAnim = new AlphaAnimation(0.3f, 1f);
        fadeAnim.setDuration(duration);
        fadeAnim.setRepeatMode(Animation.REVERSE);
        fadeAnim.setRepeatCount(Animation.INFINITE);
        fadeAnim.setStartOffset(startOffset);

        particle.startAnimation(floatAnim);
        particle.startAnimation(fadeAnim);
    }
}