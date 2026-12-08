package use_case.session;

import java.util.Optional;

import entity.Player;

/** Stores the player selected for each side of the current session. */
public interface CurrentPlayerDataAccessInterface {
    /**
     * Selects a player for a side.
     *
     * @param side the player side
     * @param player the selected player
     */
    void save(int side, Player player);

    /**
     * Looks up the current player.
     *
     * @param side the player side
     * @return the selected player, if present
     */
    Optional<Player> findBySide(int side);
}
