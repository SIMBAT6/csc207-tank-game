package use_case.customize_game;

import entity.GameSettings;

/** Where the custom rules are kept between matches. */
public interface CustomizeGameDataAccessInterface {
    GameSettings getSettings();

    void saveSettings(GameSettings settings);
}
