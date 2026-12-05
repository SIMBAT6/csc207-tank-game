package data_access;

import entity.GameSettings;
import use_case.customize_game.CustomizeGameDataAccessInterface;
import use_case.start_match.StartMatchSettingsDataAccessInterface;

/** Keeps the custom rules while the game is open. They start as the normal rules. */
public final class InMemoryGameSettingsDataAccessObject
        implements CustomizeGameDataAccessInterface, StartMatchSettingsDataAccessInterface {
    private GameSettings settings = GameSettings.DEFAULT;

    @Override
    public GameSettings getSettings() {
        return settings;
    }

    @Override
    public void saveSettings(GameSettings settings) {
        this.settings = settings;
    }
}
