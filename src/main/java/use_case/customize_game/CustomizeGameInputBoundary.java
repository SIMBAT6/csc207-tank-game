package use_case.customize_game;

public interface CustomizeGameInputBoundary {
    /** Shows the current settings, e.g. when the Custom screen opens. */
    void loadSettings();

    /** Saves the settings the player chose; they apply from the next match. */
    void execute(CustomizeGameInputData inputData);
}
