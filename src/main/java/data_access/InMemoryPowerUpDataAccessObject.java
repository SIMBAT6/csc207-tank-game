package data_access;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

import entity.Match;
import entity.NoPowerUp;
import entity.PowerUp;
import entity.Tank;
import use_case.collect_power_up.CollectPowerUpDataAccessInterface;

/**
 * Keeps the current match and which power-up each tank holds, in memory (UC4).
 * A tank with no power-up holds {@link NoPowerUp#INSTANCE} (Null Object), never null.
 * Start Match (UC2) calls {@link #setCurrentMatch(Match)} when a match starts.
 */
public class InMemoryPowerUpDataAccessObject implements CollectPowerUpDataAccessInterface {
    private Match currentMatch;
    private final Map<Tank, PowerUp> activePowerUps = new IdentityHashMap<>();

    @Override
    public Match getCurrentMatch() {
        return currentMatch;
    }

    /**
     * Stores the match being played and forgets every held power-up.
     *
     * @param match the new current match
     */
    public void setCurrentMatch(Match match) {
        this.currentMatch = match;
        clearActivePowerUps();
    }

    @Override
    public void clearActivePowerUps() {
        activePowerUps.clear();
    }

    @Override
    public PowerUp getActivePowerUp(Tank tank) {
        return activePowerUps.getOrDefault(tank, NoPowerUp.INSTANCE);
    }

    @Override
    public void setActivePowerUp(Tank tank, PowerUp powerUp) {
        activePowerUps.put(tank, Objects.requireNonNull(powerUp, "use NoPowerUp.INSTANCE, not null"));
    }
}
