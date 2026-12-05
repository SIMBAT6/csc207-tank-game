package use_case.customize_game;

/** The custom rules now in force. */
public final class CustomizeGameOutputData {
    private final boolean randomSpawns;

    public CustomizeGameOutputData(boolean randomSpawns) {
        this.randomSpawns = randomSpawns;
    }

    public boolean isRandomSpawns() {
        return randomSpawns;
    }
}
