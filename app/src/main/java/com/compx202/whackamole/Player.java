package com.compx202.whackamole;

import android.graphics.drawable.Drawable;

/**
 * A single finished game: what the player is called, the avatar they picked and
 * the score they reached (Appendix D: Player). Instances are immutable, which
 * keeps the leaderboard entries stable once they have been added.
 */
public class Player {

    private String playerName;
    private Drawable playerAvatar;
    private int playerScore;

    public Player(String name, Drawable avatar, int score) {
        this.playerName = name;
        this.playerAvatar = avatar;
        this.playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }
}
