package use_case.view_leaderboard;

/**
 * Called when a player opens (or refreshes) the leaderboard from the main menu.
 */
public interface ViewLeaderboardInputBoundary {
    /**
     * Loads and ranks every saved record, then shows the leaderboard (or why it could not be loaded).
     */
    void execute();
}
