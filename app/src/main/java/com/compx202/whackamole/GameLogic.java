package com.compx202.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * All of the game rules live here so that GameActivity stays a thin view
 * (Appendix D: GameLogic). The class owns the nine moles, the score, the
 * countdown timer and the repeating handler loop that moves the mole around.
 */
public class GameLogic {

    /** How long a mole stays up before it disappears again. */
    private static final long MOLE_DISPLAY_TIME = 700L;
    /** Length of one game, in milliseconds. */
    private static final long GAME_DURATION = 30000L;
    /** The on-screen timer is refreshed once per second. */
    private static final long TIMER_TICK_INTERVAL = 1000L;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;
    private Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private Random random;
    private ArrayList<Mole> moles;
    private TextView scoreTextView;
    private TextView timerTextView;
    private boolean isGameRunning;
    private Context context;

    public GameLogic(Context context, ArrayList<ImageView> moleViews, TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        this.random = new Random();
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.moles = new ArrayList<>();
        this.currentMoleIndex = -1;
        this.currentScore = 0;
        this.timeRemaining = (int) (GAME_DURATION / TIMER_TICK_INTERVAL);

        // Wrap every hole in a Mole object and listen for taps on it.
        for (int index = 0; index < moleViews.size(); index++) {
            final Mole mole = new Mole(index, moleViews.get(index));
            moles.add(mole);

            mole.getImageView().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onMoleTapped(mole);
                }
            });
        }

        // The repeating loop: hide the old mole, show a new one, run again later.
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }

                int previousIndex = currentMoleIndex;
                hideMole();

                int nextIndex = random.nextInt(moles.size());
                while (moles.size() > 1 && nextIndex == previousIndex) {
                    nextIndex = random.nextInt(moles.size());
                }
                showMole(nextIndex);

                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
    }

    /** Resets the score and starts both the countdown and the mole loop. */
    public void startGame() {
        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / TIMER_TICK_INTERVAL);
        isGameRunning = true;

        updateScoreText();
        timerTextView.setText(context.getString(R.string.timer_label, timeRemaining));

        startTimer();
        startMoleLoop();
    }

    /** Runs the 30 second countdown; the game ends in onFinish(). */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, TIMER_TICK_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / (double) TIMER_TICK_INTERVAL);
                timerTextView.setText(context.getString(R.string.timer_label, timeRemaining));
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText(context.getString(R.string.timer_label, 0));

                isGameRunning = false;
                stopMoleLoop();
                hideMole();

                // The game screen may already be gone (back button, noHistory).
                if (context instanceof Activity) {
                    Activity activity = (Activity) context;
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                }

                Intent intent = new Intent(context, PlayerActivity.class);
                intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
                context.startActivity(intent);
            }
        }.start();
    }

    private void startMoleLoop() {
        stopMoleLoop();
        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    /** Puts a mole into the hole with the given index. */
    private void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }

        Mole mole = moles.get(index);
        mole.setVisible(true);
        mole.getImageView().setImageResource(R.drawable.img_with_mole);
        currentMoleIndex = index;
    }

    /** Takes the visible mole, if there is one, back into its hole. */
    private void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            Mole mole = moles.get(currentMoleIndex);
            mole.setVisible(false);
            mole.getImageView().setImageResource(R.drawable.img_without_mole);
        }
        currentMoleIndex = -1;
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_label, currentScore));
    }

    /**
     * Called when a hole is tapped. Only a mole that is currently up counts,
     * which is what makes hitting an empty hole worthless.
     */
    private void onMoleTapped(Mole mole) {
        if (!isGameRunning || !mole.isVisible()) {
            return;
        }

        currentScore++;
        updateScoreText();
        hideMole();
    }
}
