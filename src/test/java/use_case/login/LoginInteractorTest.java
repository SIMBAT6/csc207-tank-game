package use_case.login;

import data_access.FileUserDataAccessObject;
import data_access.InMemoryCurrentPlayerDataAccessObject;
import entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginInteractorTest {
    private static final String ALREADY_PLAYING = "That account is already playing on the other side.";

    @TempDir
    Path directory;

    private InMemoryCurrentPlayerDataAccessObject players;
    private RecordingPresenter presenter;
    private LoginInteractor interactor;

    @BeforeEach
    void setUp() {
        players = new InMemoryCurrentPlayerDataAccessObject();
        presenter = new RecordingPresenter();
        interactor = new LoginInteractor(
                new FileUserDataAccessObject(directory.resolve("accounts.properties")), players, presenter);
        interactor.signUp(input("alice", 1));
        interactor.signUp(input("bob", 2));
    }

    @Test
    void anAccountCannotPlayBothSides() {
        final Player bob = players.findBySide(2).orElseThrow();

        interactor.execute(input("alice", 2));

        assertEquals(ALREADY_PLAYING, presenter.message);
        assertSame(bob, players.findBySide(2).orElseThrow());
        assertEquals("alice", players.findBySide(1).orElseThrow().getUsername());
    }

    @Test
    void anAccountCanLogInAgainOnItsOwnSide() {
        interactor.execute(input("alice", 1));

        assertNull(presenter.message);
        assertEquals("alice", players.findBySide(1).orElseThrow().getUsername());
    }

    @Test
    void anAccountCanSwitchSidesOnceTheOtherSideIsFree() {
        interactor.continueAsGuest(1);

        interactor.execute(input("alice", 2));

        assertNull(presenter.message);
        assertTrue(players.findBySide(1).orElseThrow().isGuest());
        assertEquals("alice", players.findBySide(2).orElseThrow().getUsername());
    }

    private static LoginInputData input(String username, int side) {
        return new LoginInputData(username, (username + "-password").toCharArray(), side);
    }

    private static final class RecordingPresenter implements LoginOutputBoundary {
        private String message;

        @Override
        public void prepareSuccess(String username, int side) {
            message = null;
        }

        @Override
        public void prepareFailure(String message) {
            this.message = message;
        }
    }
}
