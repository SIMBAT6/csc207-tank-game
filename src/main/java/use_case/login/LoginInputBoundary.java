package use_case.login;

/** Defines the actions available on the login screen. */
public interface LoginInputBoundary {
    /**
     * Logs in with an existing account.
     *
     * @param input the credentials and side
     */
    void execute(LoginInputData input);

    /**
     * Registers and selects a new account.
     *
     * @param input the credentials and side
     */
    void signUp(LoginInputData input);

    /**
     * Selects a guest player.
     *
     * @param side the player side
     */
    void continueAsGuest(int side);
}
