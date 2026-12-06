package use_case.collect_power_up;

/** Input boundary for UC4. Called once per game tick by the game loop. */
public interface CollectPowerUpInputBoundary {

    /**
     * Runs one tick of Collect Power-Up.
     *
     * @param inputData the current tick number
     */
    void execute(CollectPowerUpInputData inputData);
}
