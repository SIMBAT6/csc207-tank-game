package use_case.end_round;

import entity.Match;
import entity.Player;
import use_case.DataAccessException;

/**
 * Ends a round: gives the survivor a point, shows the result (and whether the match is over), then saves each
 * logged-in player's win or loss.
 */
public class EndRoundInteractor implements EndRoundInputBoundary {
    private final EndRoundMatchDataAccessInterface matchDataAccess;
    private final EndRoundStatsDataAccessInterface statsDataAccess;
    private final EndRoundOutputBoundary presenter;

    public EndRoundInteractor(EndRoundMatchDataAccessInterface matchDataAccess,
                              EndRoundStatsDataAccessInterface statsDataAccess,
                              EndRoundOutputBoundary presenter) {
        this.matchDataAccess = matchDataAccess;
        this.statsDataAccess = statsDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(EndRoundInputData inputData) {
        final Match match = matchDataAccess.getCurrentMatch();
        final int winner = inputData.getWinner();
        match.endRound(winner);

        final int matchWinner = match.getMatchWinner();
        final EndRoundOutputData outputData = new EndRoundOutputData(
                winner,
                usernameOf(match, winner),
                match.getScore1(),
                match.getScore2(),
                matchWinner,
                usernameOf(match, matchWinner));

        if (match.isMatchOver()) {
            presenter.prepareMatchOverView(outputData);
        }
        else {
            presenter.prepareRoundOverView(outputData);
        }

        // Saving goes through the account API, which can take seconds when the server is slow or can't be
        // reached, so it happens after the result is on screen.
        if (winner != Match.DRAW) {
            int loser = Match.PLAYER_1;
            if (winner == Match.PLAYER_1) {
                loser = Match.PLAYER_2;
            }
            boolean saved = saveResult(match.getPlayer(winner), true);
            saved = saveResult(match.getPlayer(loser), false) && saved;
            if (!saved) {
                presenter.prepareResultsNotSavedView();
            }
        }
    }

    /**
     * The username of the player on one side, or null when the side is not a player (a draw, or no match winner yet).
     *
     * @param match the current match
     * @param side  {@code Match.PLAYER_1}, {@code Match.PLAYER_2}, {@code Match.DRAW} or {@code Match.NO_WINNER}
     * @return that player's username, or null
     */
    private static String usernameOf(Match match, int side) {
        String username = null;
        if (side == Match.PLAYER_1 || side == Match.PLAYER_2) {
            username = match.getPlayer(side).getUsername();
        }
        return username;
    }

    /**
     * Updates the player's record and saves it. Guests are not saved.
     *
     * @param player the player whose record changes
     * @param won    true for a win, false for a loss
     * @return false if saving failed
     */
    private boolean saveResult(Player player, boolean won) {
        boolean saved = true;
        if (!player.isGuest()) {
            if (won) {
                player.recordWin();
            }
            else {
                player.recordLoss();
            }
            try {
                statsDataAccess.recordResult(player.getUsername(), won);
            }
            catch (DataAccessException ex) {
                saved = false;
            }
        }
        return saved;
    }
}
