package use_case.login;

import java.io.IOException;
import java.util.Optional;

import entity.Player;
import use_case.session.CurrentPlayerDataAccessInterface;

/** Processes player login, signup and guest selection. */
public final class LoginInteractor implements LoginInputBoundary {
    private final UserDataAccessInterface users;
    private final CurrentPlayerDataAccessInterface currentPlayers;
    private final LoginOutputBoundary presenter;
    private final PasswordHasher passwords = new PasswordHasher();

    public LoginInteractor(UserDataAccessInterface users,
                           CurrentPlayerDataAccessInterface currentPlayers,
                           LoginOutputBoundary presenter) {
        this.users = users;
        this.currentPlayers = currentPlayers;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoginInputData input) {
        if (hasCredentials(input)) {
            try {
                final Optional<String> storedHash = users.findPasswordHash(input.getUsername());
                if (storedHash.isEmpty() || !passwords.matches(input.getPassword(), storedHash.get())) {
                    presenter.prepareFailure("Incorrect username or password.");
                }
                else if (isPlayingOnOtherSide(input.getUsername(), input.getSide())) {
                    presenter.prepareFailure("That account is already playing on the other side.");
                }
                else {
                    selectPlayer(input.getSide(), new Player(input.getUsername(), false, 0, 0));
                }
            }
            catch (IOException error) {
                presenter.prepareFailure("Could not read saved accounts. You can continue as a guest.");
            }
        }
    }

    @Override
    public void signUp(LoginInputData input) {
        if (hasCredentials(input)) {
            try {
                if (!users.createUser(input.getUsername(), passwords.hash(input.getPassword()))) {
                    presenter.prepareFailure("That username is already taken.");
                }
                else {
                    selectPlayer(input.getSide(), new Player(input.getUsername(), false, 0, 0));
                }
            }
            catch (IOException error) {
                presenter.prepareFailure("Could not save the account. You can continue as a guest.");
            }
        }
    }

    @Override
    public void continueAsGuest(int side) {
        selectPlayer(side, new Player("Guest " + side, true, 0, 0));
    }

    private boolean hasCredentials(LoginInputData input) {
        final boolean valid = !input.getUsername().isEmpty() && input.getPassword().length != 0;
        if (!valid) {
            presenter.prepareFailure("Enter a username and password.");
        }
        return valid;
    }

    /**
     * Checks whether the account already occupies the other side.
     *
     * @param username the account name
     * @param side the requested side
     * @return whether the other side is using the account
     */
    private boolean isPlayingOnOtherSide(String username, int side) {
        int otherSide = 1;
        if (side == 1) {
            otherSide = 2;
        }
        return currentPlayers.findBySide(otherSide)
                .filter(player -> !player.isGuest() && player.getUsername().equals(username))
                .isPresent();
    }

    private void selectPlayer(int side, Player player) {
        currentPlayers.save(side, player);
        presenter.prepareSuccess(player.getUsername(), side);
    }
}
