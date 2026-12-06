package use_case.collect_power_up;

import java.util.ArrayList;
import java.util.List;

/**
 * Output data for UC4. Uses only plain values (Strings, numbers) so the presenter
 * and view never depend on entity classes.
 */
public class CollectPowerUpOutputData {

    private final List<MapItem> mapItems;
    private final List<String> activePowerUps;
    private final List<Integer> remainingTicks;
    private final List<List<double[]>> aimPaths;
    private final int collectedByPlayer;

    /**
     * Creates the output data for one tick.
     *
     * @param mapItems          power-ups currently on the map
     * @param activePowerUps    per player, the name of the held power-up or "" if none
     * @param remainingTicks    per player, ticks left on the held power-up (0 if none)
     * @param aimPaths          per player, the laser aim line's points {x, y} (empty if none)
     * @param collectedByPlayer index of the player who picked one up this tick, or -1
     */
    public CollectPowerUpOutputData(List<MapItem> mapItems, List<String> activePowerUps,
                                    List<Integer> remainingTicks, List<List<double[]>> aimPaths,
                                    int collectedByPlayer) {
        this.mapItems = new ArrayList<>(mapItems);
        this.activePowerUps = new ArrayList<>(activePowerUps);
        this.remainingTicks = new ArrayList<>(remainingTicks);
        this.aimPaths = new ArrayList<>(aimPaths);
        this.collectedByPlayer = collectedByPlayer;
    }

    public List<MapItem> getMapItems() {
        return new ArrayList<>(mapItems);
    }

    public List<String> getActivePowerUps() {
        return new ArrayList<>(activePowerUps);
    }

    public List<Integer> getRemainingTicks() {
        return new ArrayList<>(remainingTicks);
    }

    public List<List<double[]>> getAimPaths() {
        return new ArrayList<>(aimPaths);
    }

    public int getCollectedByPlayer() {
        return collectedByPlayer;
    }

    /** One power-up lying on the map. */
    public static class MapItem {
        private final String type;
        private final double x;
        private final double y;

        public MapItem(String type, double posX, double posY) {
            this.type = type;
            this.x = posX;
            this.y = posY;
        }

        public String getType() {
            return type;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }
    }
}
