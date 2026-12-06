package entity;

import java.util.List;

/**
 * Decides which bullets a tank creates when it fires.
 * Power-ups (UC4) provide other implementations and swap them in with Tank.setWeapon.
 */
public interface Weapon {
    /**
     * Creates the bullets for one shot. They start at the tank's centre.
     *
     * @param tank the tank that fires
     * @return the new bullets
     */
    List<Bullet> createBullets(Tank tank);
}
