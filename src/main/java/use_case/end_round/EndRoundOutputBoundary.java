package use_case.end_round;

/**
 * Shows the result of a round.
 */
public interface EndRoundOutputBoundary {

    /**
     * The round is over but the match goes on; a new round starts after a short delay.
     *
     * @param outputData the round's result and the scores so far
     */
    void prepareRoundOverView(EndRoundOutputData outputData);

    /**
     * Someone reached the wins needed; the match is over.
     *
     * @param outputData the last round's result, the final scores and the match winner
     */
    void prepareMatchOverView(EndRoundOutputData outputData);

    /** Called after the result is shown if a logged-in player's result could not be saved. */
    void prepareResultsNotSavedView();
}
