package entity;

import java.util.Random;

/**
 * Factory pattern: the only place that knows the concrete power-up classes.
 */
public class PowerUpFactory {
    private final Random random;

    public PowerUpFactory(Random random) {
        this.random = random;
    }

    /**
     * Creates a power-up of the given type.
     *
     * @param type which power-up to create
     * @param posX x position (pixels) on the map
     * @param posY y position (pixels) on the map
     * @return the new power-up
     * @throws IllegalArgumentException if the type is unknown
     */
    public PowerUp create(PowerUpType type, double posX, double posY) {
        switch (type) {
            case SHOTGUN:
                return new ShotgunPowerUp(posX, posY);
            case CANNON:
                return new CannonPowerUp(posX, posY);
            case SHIELD:
                return new ShieldPowerUp(posX, posY);
            case SHRINK:
                return new ShrinkPowerUp(posX, posY);
            case LASER:
                return new LaserPowerUp(posX, posY);
            default:
                throw new IllegalArgumentException("Unknown power-up type: " + type);
        }
    }

    /**
     * Creates a power-up of a random type.
     *
     * @param posX x position (pixels) on the map
     * @param posY y position (pixels) on the map
     * @return the new power-up
     */
    public PowerUp createRandom(double posX, double posY) {
        final PowerUpType[] types = PowerUpType.values();
        return create(types[random.nextInt(types.length)], posX, posY);
    }
}
