package use_case.view_leaderboard;

/**
 * Shows the leaderboard, or why it could not be loaded.
 */
public interface ViewLeaderboardOutputBoundary {
    /**
     * Shows the ranked leaderboard.
     *
     * @param outputData the rows, from rank 1 down
     */
    void prepareSuccessView(ViewLeaderboardOutputData outputData);

    /**
     * Shows why the leaderboard could not be loaded.
     *
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
