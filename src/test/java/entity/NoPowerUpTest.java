package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoPowerUpTest {
    private final Maze maze = new Maze(10, 10, 50, List.of());

    @Test
    void applyAndRemoveLeaveTheTankNormal() {
        Tank tank = new Tank(1, 25, 25, 0);
        NoPowerUp.INSTANCE.applyTo(tank);
        assertTrue(NoPowerUp.INSTANCE.removeFrom(tank, maze));
        assertInstanceOf(StandardWeapon.class, tank.getWeapon());
        assertFalse(tank.isShielded());
        assertEquals(Tank.DEFAULT_RADIUS, tank.getRadius());
    }

    @Test
    void neverExpiresAndHasNothingToShow() {
        Tank tank = new Tank(1, 25, 25, 0);
        for (int i = 0; i < 1000; i++) {
            NoPowerUp.INSTANCE.tick();
        }
        assertFalse(NoPowerUp.INSTANCE.isExpired(tank));
        assertEquals("", NoPowerUp.INSTANCE.getName());
        assertEquals(0, NoPowerUp.INSTANCE.getDuration());
        assertTrue(NoPowerUp.INSTANCE.getAimPath(tank, maze).isEmpty());
    }

    @Test
    void hasNoType() {
        assertThrows(UnsupportedOperationException.class, NoPowerUp.INSTANCE::getType);
    }

    @Test
    void realPowerUpsUseTheirTypeAsName() {
        assertEquals("SHIELD", new ShieldPowerUp(0, 0).getName());
    }
}
