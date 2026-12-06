package entity;

/**
 * Protects the tank from one hit. Lasts until it absorbs a hit or 5 seconds pass.
 * Uses the tank's own shield: Tank.takeHit() uses the shield up.
 */
public class ShieldPowerUp extends PowerUp {
    public static final int DURATION = 300;

    public ShieldPowerUp(double posX, double posY) {
        super(posX, posY, DURATION, UNLIMITED_AMMO);
    }

    @Override
    public PowerUpType getType() {
        return PowerUpType.SHIELD;
    }

    @Override
    public void applyTo(Tank tank) {
        tank.setShielded(true);
    }

    @Override
    public boolean removeFrom(Tank tank, Maze maze) {
        tank.setShielded(false);
        return true;
    }

    /** Also expired once the shield has absorbed a hit. */
    @Override
    public boolean isExpired(Tank holder) {
        return super.isExpired(holder) || !holder.isShielded();
    }
}
