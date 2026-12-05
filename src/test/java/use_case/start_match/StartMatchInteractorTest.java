package use_case.start_match;

import entity.GameSettings;
import entity.Match;
import entity.Player;
import entity.Tank;
import org.junit.jupiter.api.Test;
import use_case.session.CurrentPlayerDataAccessInterface;

import java.util.HashSet;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartMatchInteractorTest {
    private Match started;
    private String error;
    private GameSettings settings = GameSettings.DEFAULT;

    private final StartMatchInteractor interactor = new StartMatchInteractor(new CurrentPlayerDataAccessInterface() {
        @Override
        public void save(int side, Player player) {
        }

        @Override
        public Optional<Player> findBySide(int side) {
            return Optional.empty();
        }
    }, () -> settings, new StartMatchOutputBoundary() {
        @Override
        public void presentSuccess(Match match) {
            started = match;
        }

        @Override
        public void presentError(String message) {
            error = message;
        }
    }, new Random(7));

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
    void withNormalRulesTanksStartInTheMapsCornersEveryRound() {
        interactor.execute(new StartMatchInputData("open-yard", MatchFormat.BO3));
        double x1 = started.getTank1().getX();
        double y1 = started.getTank1().getY();
        started.endRound(Match.PLAYER_1);

        assertTrue(started.startRound());
        assertEquals(x1, started.getTank1().getX(), 1e-9);
        assertEquals(y1, started.getTank1().getY(), 1e-9);
    }

    @Test
    void withRandomSpawnsTanksStartSomewhereNewEachRound() {
        settings = GameSettings.DEFAULT.withRandomSpawns(true);
        Set<String> starts = new HashSet<>();
        interactor.execute(new StartMatchInputData("crossroads", MatchFormat.BO5));
        for (int round = 0; round < 5; round++) {
            Tank tank1 = started.getTank1();
            Tank tank2 = started.getTank2();
            starts.add(tank1.getX() + "," + tank1.getY());
            assertFalse(started.getMaze().blocksCircle(tank1.getX(), tank1.getY(), tank1.getRadius()));
            assertFalse(started.getMaze().blocksCircle(tank2.getX(), tank2.getY(), tank2.getRadius()));
            started.endRound(Match.DRAW);
            assertTrue(started.startRound());
        }
        assertTrue(starts.size() > 1, "tank 1 started in the same place every round");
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
