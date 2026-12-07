package use_case.collect_power_up;

import entity.Match;
import entity.NoPowerUp;
import entity.PowerUp;
import entity.Tank;

/**
 * What Collect Power-Up needs from the game state. Implemented by the in-memory
 * data access object (Dependency Inversion: the use case owns this interface).
 */
public interface CollectPowerUpDataAccessInterface {

    /**
     * Returns the match being played.
     *
     * @return the current match, or null before a match has started
     */
    Match getCurrentMatch();

    /**
     * Returns the power-up a tank holds.
     *
     * @param tank the tank
     * @return the power-up this tank holds, or {@link NoPowerUp#INSTANCE} if it has none (never null)
     */
    PowerUp getActivePowerUp(Tank tank);

    /**
     * Remembers which power-up a tank holds.
     *
     * @param tank    the tank
     * @param powerUp the power-up it now holds, or {@link NoPowerUp#INSTANCE} to clear it
     */
    void setActivePowerUp(Tank tank, PowerUp powerUp);

    /** Forgets every held power-up, e.g. when a round ends. */
    void clearActivePowerUps();
}
