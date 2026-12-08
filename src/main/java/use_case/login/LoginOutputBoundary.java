package use_case.login;

/** Reports the result of a login action. */
public interface LoginOutputBoundary {
    /**
     * Reports the newly selected player.
     *
     * @param username the player name
     * @param side the player side
     */
    void prepareSuccess(String username, int side);

    /**
     * Reports an unsuccessful account action.
     *
     * @param message the error to display
     */
    void prepareFailure(String message);
}
