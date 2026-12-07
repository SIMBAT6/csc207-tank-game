package interface_adapter.login;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/** Passes login form actions to the use case. */
public final class LoginController {
    private final LoginInputBoundary interactor;

    public LoginController(LoginInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Submits a login request.
     *
     * @param username the account name
     * @param password the entered password
     * @param side the player side
     */
    public void login(String username, char[] password, int side) {
        interactor.execute(new LoginInputData(username, password, side));
    }

    /**
     * Submits an account registration request.
     *
     * @param username the requested account name
     * @param password the requested password
     * @param side the player side
     */
    public void signUp(String username, char[] password, int side) {
        interactor.signUp(new LoginInputData(username, password, side));
    }

    /**
     * Selects a guest player.
     *
     * @param side the player side
     */
    public void continueAsGuest(int side) {
        interactor.continueAsGuest(side);
    }
}
