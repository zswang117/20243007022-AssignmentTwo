package com.compx202.whackamole;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Start screen: the banner plus the "Play Game" and "Leaderboard" buttons
 * (Appendix C: MainActivity active).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    /** android:onClick handler of the "Play Game" button. */
    public void onClickPlay(View view) {
        startActivity(new Intent(this, GameActivity.class));
    }

    /** android:onClick handler of the "Leaderboard" button. */
    public void onClickLeaderboard(View view) {
        startActivity(new Intent(this, LeaderboardActivity.class));
    }
}
