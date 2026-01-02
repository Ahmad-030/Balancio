package com.balancio.lifestyle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2500;
    private static final String PREFS_NAME = "BalancioPrefs";
    private static final String KEY_FIRST_TIME = "firstTime";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            boolean firstTime = prefs.getBoolean(KEY_FIRST_TIME, true);

            Intent intent;
            if (firstTime) {
                intent = new Intent(SplashActivity.this, GetStartedActivity.class);
                prefs.edit().putBoolean(KEY_FIRST_TIME, false).apply();
            } else {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            }

            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DELAY);
    }
}