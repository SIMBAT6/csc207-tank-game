package entity;

/**
 * Null Object pattern: what a tank "holds" when it has no power-up.
 *
 * <p>Every method is the neutral case: there is nothing to give or take away, it never runs out,
 * it has no time left, no aim line and an empty HUD name. Collect Power-Up (UC4) can therefore
 * treat every tank as holding a power-up, with no {@code null} checks. It never lies on the map,
 * and {@link PowerUpFactory} never creates it.</p>
 */
public final class NoPowerUp extends PowerUp {
    /** The only instance. It has no state that changes, so every tank shares it. */
    public static final NoPowerUp INSTANCE = new NoPowerUp();

    private NoPowerUp() {
        super(0, 0, 0, UNLIMITED_AMMO);
    }

    /**
     * Not supported: "no power-up" is not one of the kinds that can appear on the map.
     * The HUD uses {@link #getName()} instead.
     *
     * @return never returns
     * @throws UnsupportedOperationException always
     */
    @Override
    public PowerUpType getType() {
        throw new UnsupportedOperationException("NoPowerUp has no type; use getName()");
    }

    /**
     * No name, so the HUD shows nothing for this player.
     *
     * @return an empty string
     */
    @Override
    public String getName() {
        return "";
    }

    /** Gives nothing: the tank keeps its standard weapon, size and no shield. */
    @Override
    public void applyTo(Tank tank) {
        // Nothing to give.
    }

    /**
     * Takes nothing away, so the tank is always back to normal straight away.
     *
     * @return true
     */
    @Override
    public boolean removeFrom(Tank tank, Maze maze) {
        return true;
    }

    /** Has no time to count down. */
    @Override
    public void tick() {
        // Nothing to count down.
    }

    /**
     * Never runs out, so it is never taken away.
     *
     * @return false
     */
    @Override
    public boolean isExpired(Tank holder) {
        return false;
    }
}
