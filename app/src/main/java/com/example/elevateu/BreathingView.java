package com.example.elevateu;

import android.content.Context;
import android.util.AttributeSet;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.view.View;
import androidx.annotation.Nullable;
import android.widget.ImageView;

public class BreathingView extends FrameLayout {

    private ImageView circle;
    private ScaleAnimation currentAnimation;
    private boolean isAnimating = false;

    public BreathingView(Context c) { this(c, null); }
    public BreathingView(Context c, @Nullable AttributeSet a) { super(c, a); init(c); }

    private void init(Context c) {
        circle = new ImageView(c);
        circle.setImageResource(android.R.drawable.btn_radio); // simple circle-like drawable
        circle.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int size = (int)(200 * c.getResources().getDisplayMetrics().density);
        LayoutParams lp = new LayoutParams(size, size);
        lp.gravity = android.view.Gravity.CENTER;
        circle.setLayoutParams(lp);
        addView(circle);
        circle.setVisibility(View.INVISIBLE);
    }

    public void startPulsing() {
        circle.setVisibility(View.VISIBLE);
        isAnimating = true;

        // Stop any existing animation first
        if (currentAnimation != null) {
            circle.clearAnimation();
            currentAnimation.cancel();
        }

        currentAnimation = new ScaleAnimation(
                1f, 1.6f, 1f, 1.6f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        currentAnimation.setDuration(4500);
        currentAnimation.setRepeatMode(Animation.REVERSE);
        currentAnimation.setRepeatCount(Animation.INFINITE);

        // Add animation listener
        currentAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                isAnimating = true;
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                isAnimating = false;
                circle.setVisibility(View.INVISIBLE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
                // Optional: add logic here if needed
            }
        });

        circle.startAnimation(currentAnimation);
    }

    public void stopPulsing() {
        isAnimating = false;

        if (circle != null) {
            circle.clearAnimation();
            circle.setVisibility(View.INVISIBLE);
        }

        if (currentAnimation != null) {
            currentAnimation.cancel();
            currentAnimation = null;
        }
    }

    public boolean isAnimating() {
        return isAnimating;
    }

    // Optional: Restart the animation from beginning
    public void restartPulsing() {
        stopPulsing();
        startPulsing();
    }
}