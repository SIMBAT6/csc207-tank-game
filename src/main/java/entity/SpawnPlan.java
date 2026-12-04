package entity;

/**
 * Where both tanks start a round, chosen by Start Match (UC2). A match without a plan puts the tanks back
 * where they started the first round.
 */
public interface SpawnPlan {
    /**
     * Picks the start of the next round.
     *
     * @return {x, y, angle} for tank 1, then for tank 2
     */
    double[][] nextSpawns();
}
