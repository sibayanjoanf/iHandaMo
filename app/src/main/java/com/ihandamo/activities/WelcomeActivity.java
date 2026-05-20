package com.ihandamo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.ihandamo.R;
import com.ihandamo.adapters.OnboardingAdapter;

public class WelcomeActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNext;
    private LinearLayout dotsLayout;
    private ImageView[] dots;
    private final int totalSlides = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        viewPager  = findViewById(R.id.viewPager);
        btnNext    = findViewById(R.id.btnNext);
        dotsLayout = findViewById(R.id.dotsLayout);

        viewPager.setAdapter(new OnboardingAdapter());
        setupDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setupDots(position);
                btnNext.setVisibility(position == totalSlides - 1 ? View.VISIBLE : View.GONE);
            }
        });

        btnNext.setOnClickListener(v -> goToRegistration());
    }

    private void setupDots(int currentPage) {
        dotsLayout.removeAllViews();
        dots = new ImageView[totalSlides];
        for (int i = 0; i < totalSlides; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageResource(
                    i == currentPage ? R.drawable.dot_active : R.drawable.dot_inactive
            );
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    i == currentPage ? dpToPx(24) : dpToPx(8),
                    dpToPx(8)
            );
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            dots[i].setLayoutParams(params);
            dotsLayout.addView(dots[i]);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void goToRegistration() {
        startActivity(new Intent(this, RegistrationActivity.class));
        finish();
    }
}
