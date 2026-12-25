package com.compx202.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * Shows the score that was just reached and asks for the name and avatar colour
 * before the result is written to the leaderboard (Appendix C and D).
 */
public class PlayerActivity extends AppCompatActivity {

    /** The score is passed in this extra by GameLogic when a game ends. */
    public static final String EXTRA_FINAL_SCORE = "com.compx202.whackamole.extra.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_label, finalScore));

        leaderboardInstance = Leaderboard.getInstance();
    }

    /** android:onClick handler of the "Submit" button. */
    public void onclickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (playerName.isEmpty()) {
            et_playername.setError(getString(R.string.error_name_required));
            return;
        }

        int checkedAvatar = rg_avatar.getCheckedRadioButtonId();
        if (checkedAvatar == View.NO_ID) {
            Toast.makeText(this, R.string.error_avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }

        Drawable avatar = ContextCompat.getDrawable(this, avatarFor(checkedAvatar));
        leaderboardInstance.updateLeaderboard(new Player(playerName, avatar, finalScore));

        startActivity(new Intent(this, LeaderboardActivity.class));
    }

    /** Maps the selected radio button onto the mole image of that colour. */
    private int avatarFor(int radioButtonId) {
        if (radioButtonId == R.id.rb_blue) {
            return R.drawable.img_blue_mole;
        } else if (radioButtonId == R.id.rb_orange) {
            return R.drawable.img_orange_mole;
        } else if (radioButtonId == R.id.rb_green) {
            return R.drawable.img_green_mole;
        } else if (radioButtonId == R.id.rb_purple) {
            return R.drawable.img_purple_mole;
        } else if (radioButtonId == R.id.rb_pink) {
            return R.drawable.img_pink_mole;
        }
        return R.drawable.img_grey_mole;
    }
}
