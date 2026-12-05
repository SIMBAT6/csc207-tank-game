package interface_adapter.customize_game;

/** What the Custom screen shows: the current value of each custom rule. */
public class CustomizeGameState {
    private boolean randomSpawns;

    public boolean isRandomSpawns() {
        return randomSpawns;
    }

    public void setRandomSpawns(boolean randomSpawns) {
        this.randomSpawns = randomSpawns;
    }
}
