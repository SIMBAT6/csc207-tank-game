package use_case.view_leaderboard;

import java.util.ArrayList;
import java.util.List;

import entity.Leaderboard;
import entity.Player;
import use_case.DataAccessException;

/**
 * Loads every account's record, ranks them, and hands the ranking to the presenter.
 */
public class ViewLeaderboardInteractor implements ViewLeaderboardInputBoundary {
    private final ViewLeaderboardDataAccessInterface dataAccess;
    private final ViewLeaderboardOutputBoundary presenter;

    public ViewLeaderboardInteractor(ViewLeaderboardDataAccessInterface dataAccess,
                                     ViewLeaderboardOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        try {
            final List<Player> players = dataAccess.getAllPlayers();
            presenter.prepareSuccessView(rank(players));
        }
        catch (DataAccessException ex) {
            presenter.prepareFailView("Could not load the leaderboard: " + ex.getMessage());
        }
    }

    private static ViewLeaderboardOutputData rank(List<Player> players) {
        final List<ViewLeaderboardOutputData.Row> rows = new ArrayList<>();
        int rank = 1;
        for (Player player : new Leaderboard(players).getRanking()) {
            rows.add(new ViewLeaderboardOutputData.Row(
                    rank, player.getUsername(), player.getWins(), player.getLosses()));
            rank++;
        }
        return new ViewLeaderboardOutputData(rows);
    }
}
