package com.compx202.whackamole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Holds the five best games of the session. The class is a singleton
 * (Appendix D: Leaderboard) so that the player screen and the leaderboard
 * screen always talk to the same list.
 */
public class Leaderboard {

    private static Leaderboard leaderboardInstance;

    private ArrayList<Player> leaderboard;
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a finished game and keeps the list sorted from the highest score to
     * the lowest, dropping the weakest entry once the board is full.
     */
    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);

        Collections.sort(leaderboard, new Comparator<Player>() {
            @Override
            public int compare(Player first, Player second) {
                return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
            }
        });

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
