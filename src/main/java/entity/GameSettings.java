package entity;

/**
 * The custom rules players can change on the Custom screen. Immutable: change a setting with a with...() method.
 * New custom rules (e.g. how often power-ups appear) are added here as more fields.
 */
public final class GameSettings {
    /** The normal rules: tanks start in the map's corners. */
    public static final GameSettings DEFAULT = new GameSettings(false);

    private final boolean randomSpawns;

    public GameSettings(boolean randomSpawns) {
        this.randomSpawns = randomSpawns;
    }

    /** Whether both tanks start each round at random places instead of the map's spawn points. */
    public boolean isRandomSpawns() {
        return randomSpawns;
    }

    public GameSettings withRandomSpawns(boolean randomSpawns) {
        return new GameSettings(randomSpawns);
    }
}
