package interface_adapter.customize_game;

import use_case.customize_game.CustomizeGameInputBoundary;
import use_case.customize_game.CustomizeGameInputData;

/** Called when the Custom screen opens and when a player changes a setting on it. */
public class CustomizeGameController {
    private final CustomizeGameInputBoundary interactor;

    public CustomizeGameController(CustomizeGameInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void loadSettings() {
        interactor.loadSettings();
    }

    public void execute(boolean randomSpawns) {
        interactor.execute(new CustomizeGameInputData(randomSpawns));
    }
}
