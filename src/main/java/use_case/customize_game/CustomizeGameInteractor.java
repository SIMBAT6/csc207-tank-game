package use_case.customize_game;

import entity.GameSettings;

/**
 * Customize Game: loads and saves the custom rules. Start Match (UC2) reads them when the next match starts.
 */
public class CustomizeGameInteractor implements CustomizeGameInputBoundary {
    private final CustomizeGameDataAccessInterface settingsDataAccess;
    private final CustomizeGameOutputBoundary presenter;

    public CustomizeGameInteractor(CustomizeGameDataAccessInterface settingsDataAccess,
                                   CustomizeGameOutputBoundary presenter) {
        this.settingsDataAccess = settingsDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadSettings() {
        presenter.prepareSuccessView(toOutputData(settingsDataAccess.getSettings()));
    }

    @Override
    public void execute(CustomizeGameInputData inputData) {
        final GameSettings updated = settingsDataAccess.getSettings()
                .withRandomSpawns(inputData.isRandomSpawns());
        settingsDataAccess.saveSettings(updated);
        presenter.prepareSuccessView(toOutputData(updated));
    }

    private static CustomizeGameOutputData toOutputData(GameSettings settings) {
        return new CustomizeGameOutputData(settings.isRandomSpawns());
    }
}
