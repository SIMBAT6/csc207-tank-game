package use_case.start_match;

import entity.GameSettings;

/** The custom rules for the new match, chosen on the Custom screen. */
public interface StartMatchSettingsDataAccessInterface {
    GameSettings getSettings();
}
