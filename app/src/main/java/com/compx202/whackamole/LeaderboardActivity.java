package com.compx202.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Shows the five best games of the session (Appendix C and D). The five rows
 * are fixed in the layout, so the activity only has to fill the ones that have
 * a player and hide the rest.
 */
public class LeaderboardActivity extends AppCompatActivity {

    private static final int ROW_COUNT = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3, R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };
        int[] nameIds = {
                R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3, R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };
        int[] scoreIds = {
                R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3, R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        for (int row = 0; row < ROW_COUNT; row++) {
            ImageView avatar = findViewById(avatarIds[row]);
            TextView name = findViewById(nameIds[row]);
            TextView score = findViewById(scoreIds[row]);

            if (row < players.size()) {
                Player player = players.get(row);
                avatar.setImageDrawable(player.getPlayerAvatar());
                name.setText(getString(R.string.leaderboard_row_name, player.getPlayerName()));
                score.setText(String.valueOf(player.getPlayerScore()));
            } else {
                // No score for this row yet, so hide the whole line.
                View rowLayout = (View) avatar.getParent();
                rowLayout.setVisibility(View.GONE);
            }
        }
    }
}
