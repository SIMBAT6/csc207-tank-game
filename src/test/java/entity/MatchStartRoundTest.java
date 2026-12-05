package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Starting the next round (UC2): Match.startRound() and Tank.respawn(). */
class MatchStartRoundTest {
    private static final double EPS = 1e-9;
    private final Maze openMaze = new Maze(10, 10, 50, List.of());

    private Player alice;
    private Player bob;
    private Tank tank1;
    private Tank tank2;
    private Match match;

    @BeforeEach
    void setUp() {
        alice = new Player("alice", false, 0, 0);
        bob = new Player("bob", false, 0, 0);
        tank1 = new Tank(Match.PLAYER_1, 100, 200, 0);
        tank2 = new Tank(Match.PLAYER_2, 400, 200, Math.PI);
        match = new Match(alice, bob, openMaze, tank1, tank2);
        match.setWinsToWin(3);
    }

    /** Moves tank 1, destroys tank 2 and leaves a bullet and a power-up on the field. */
    private void playARound() {
        tank1.rotate(1);
        tank1.drive(1, openMaze);
        match.getBullets().addAll(tank1.fire());
        match.getPowerUps().add(new ShieldPowerUp(250, 250));
        tank2.destroy();
    }

    private static void assertAtSpawn(Tank tank, int id, double x, double y, double angle) {
        assertEquals(id, tank.getId());
        assertEquals(x, tank.getX(), EPS);
        assertEquals(y, tank.getY(), EPS);
        assertEquals(angle, tank.getAngle(), EPS);
        assertTrue(tank.isAlive());
    }

    @Test
    void doesNothingWhileTheRoundIsStillRunning() {
        playARound();

        assertFalse(match.startRound());

        assertSame(tank1, match.getTank1());
        assertSame(tank2, match.getTank2());
        assertEquals(1, match.getBullets().size());
        assertEquals(1, match.getPowerUps().size());
    }

    @Test
    void afterAScoredRoundRespawnsBothTanksAndClearsTheField() {
        playARound();
        match.endRound(Match.PLAYER_1);

        assertTrue(match.startRound());

        assertFalse(match.isRoundOver());
        assertNotSame(tank1, match.getTank1());
        assertNotSame(tank2, match.getTank2());
        assertAtSpawn(match.getTank1(), Match.PLAYER_1, 100, 200, 0);
        assertAtSpawn(match.getTank2(), Match.PLAYER_2, 400, 200, Math.PI);
        assertTrue(match.getBullets().isEmpty());
        assertTrue(match.getPowerUps().isEmpty());
    }

    @Test
    void keepsScoresPlayersMazeAndFormat() {
        playARound();
        match.endRound(Match.PLAYER_1);

        match.startRound();

        assertEquals(1, match.getScore1());
        assertEquals(0, match.getScore2());
        assertSame(alice, match.getPlayer1());
        assertSame(bob, match.getPlayer2());
        assertSame(openMaze, match.getMaze());
        assertEquals(3, match.getWinsToWin());
    }

    @Test
    void aDrawAlsoStartsTheNextRound() {
        playARound();
        tank1.destroy();
        match.endRound(Match.DRAW);

        assertTrue(match.startRound());

        assertTrue(match.getTank1().isAlive());
        assertTrue(match.getTank2().isAlive());
        assertEquals(0, match.getScore1());
        assertEquals(0, match.getScore2());
    }

    @Test
    void doesNothingOnceTheMatchIsOver() {
        match.setWinsToWin(1);
        playARound();
        match.endRound(Match.PLAYER_1);

        assertFalse(match.startRound());

        assertTrue(match.isRoundOver());
        assertSame(tank1, match.getTank1());
        assertSame(tank2, match.getTank2());
    }

    @Test
    void canPlayABestOfThreeToTheEnd() {
        for (int round = 0; round < 2; round++) {
            match.endRound(Match.PLAYER_2);
            assertTrue(match.startRound());
        }
        match.endRound(Match.PLAYER_2);

        assertTrue(match.isMatchOver());
        assertEquals(Match.PLAYER_2, match.getMatchWinner());
        assertFalse(match.startRound());
    }

    @Test
    void respawnedTankHasNoPowerUpEffectsLeft() {
        new ShotgunPowerUp(0, 0).applyTo(tank1);
        tank1.setShielded(true);
        tank1.setRadius(Tank.DEFAULT_RADIUS / 2);
        tank1.fire();

        Tank fresh = tank1.respawn();

        assertInstanceOf(StandardWeapon.class, fresh.getWeapon());
        assertFalse(fresh.isShielded());
        assertEquals(Tank.DEFAULT_RADIUS, fresh.getRadius(), EPS);
        assertTrue(fresh.canFire(0));
    }

    @Test
    void respawnUsesTheOriginalSpawnNotTheCurrentPosition() {
        tank1.rotate(1);
        tank1.drive(1, openMaze);
        tank1.drive(1, openMaze);

        Tank fresh = tank1.respawn();

        assertAtSpawn(fresh, Match.PLAYER_1, 100, 200, 0);
        // Respawning again still goes back to the first spawn point.
        assertAtSpawn(fresh.respawn(), Match.PLAYER_1, 100, 200, 0);
    }

    @Test
    void aSpawnPlanPicksWhereTanksStartTheNextRound() {
        match.setSpawnPlan(() -> new double[][] {{300, 50, Math.PI / 2}, {60, 450, -Math.PI / 2}});
        playARound();
        match.endRound(Match.PLAYER_1);

        assertTrue(match.startRound());

        assertAtSpawn(match.getTank1(), Match.PLAYER_1, 300, 50, Math.PI / 2);
        assertAtSpawn(match.getTank2(), Match.PLAYER_2, 60, 450, -Math.PI / 2);
    }
}
