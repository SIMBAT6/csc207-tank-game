package use_case.end_round;

/**
 * Called when a round has finished (a tank was destroyed).
 */
public interface EndRoundInputBoundary {
    /**
     * Ends the round: scores it, shows the result and saves each logged-in player's record.
     *
     * @param inputData who survived the round
     */
    void execute(EndRoundInputData inputData);
}
