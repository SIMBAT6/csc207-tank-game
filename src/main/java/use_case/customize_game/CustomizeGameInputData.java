package use_case.customize_game;

/** Every setting on the Custom screen, as the player left it. */
public final class CustomizeGameInputData {
    private final boolean randomSpawns;

    public CustomizeGameInputData(boolean randomSpawns) {
        this.randomSpawns = randomSpawns;
    }

    public boolean isRandomSpawns() {
        return randomSpawns;
    }
}
