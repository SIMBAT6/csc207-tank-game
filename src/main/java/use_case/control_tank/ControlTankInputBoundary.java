package use_case.control_tank;

/**
 * Runs one game tick of Control Tank (UC3).
 */
public interface ControlTankInputBoundary {
    /**
     * Runs one tick: moves the tanks, fires, moves the bullets and checks for hits.
     *
     * @param inputData what each player asked their tank to do this tick
     */
    void execute(ControlTankInputData inputData);
}
