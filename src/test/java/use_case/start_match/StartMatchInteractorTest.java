package use_case.start_match;

import entity.Match;
import entity.Player;
import entity.Tank;
import org.junit.jupiter.api.Test;
import use_case.session.CurrentPlayerDataAccessInterface;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartMatchInteractorTest {
    private Match started;
    private String error;

    private final StartMatchInteractor interactor = new StartMatchInteractor(new CurrentPlayerDataAccessInterface() {
        @Override
        public void save(int side, Player player) {
        }

        @Override
        public Optional<Player> findBySide(int side) {
            return Optional.empty();
        }
    }, new StartMatchOutputBoundary() {
        @Override
        public void presentSuccess(Match match) {
            started = match;
        }

        @Override
        public void presentError(String message) {
            error = message;
        }
    });

    @Test
    void everyPresetStartsWithBothTanksClearOfWalls() {
        for (String id : PresetMaps.getMapIds()) {
            interactor.execute(new StartMatchInputData(id, MatchFormat.BO3));

            assertNotNull(started, id);
            assertEquals(2, started.getWinsToWin());
            for (Tank tank : new Tank[] {started.getTank1(), started.getTank2()}) {
                assertFalse(started.getMaze().blocksCircle(tank.getX(), tank.getY(), tank.getRadius()), id);
            }
            assertTrue(started.getTank1().getX() < started.getTank2().getX(), id);
            assertTrue(started.getTank1().getY() < started.getTank2().getY(), id);
        }
    }

    @Test
    void aRandomMapStartsAMatch() {
        interactor.execute(new StartMatchInputData(PresetMaps.RANDOM, MatchFormat.BO1));

        assertNotNull(started);
        assertNull(error);
        assertFalse(started.getMaze().blocksCircle(started.getTank1().getX(), started.getTank1().getY(), Tank.DEFAULT_RADIUS));
    }

    @Test
    void aMissingFormatOrUnknownMapIsAnError() {
        interactor.execute(new StartMatchInputData("open-yard", null));
        assertEquals("Choose a match format.", error);

        interactor.execute(new StartMatchInputData("no-such-map", MatchFormat.BO1));
        assertEquals("Choose a map.", error);
        assertNull(started);
    }
}
