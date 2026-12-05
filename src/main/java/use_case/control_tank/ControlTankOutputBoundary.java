package use_case.control_tank;

/**
 * Receives what to draw after each tick.
 */
public interface ControlTankOutputBoundary {

    /**
     * A frame. After the round has ended, until End Round (UC5) scores it, frames still come here with
     * {@code outputData.getWinner()} set.
     */
    void prepareTickView(ControlTankOutputData outputData);

    /**
     * Called once, on the tick that leaves fewer than two tanks alive: the round is over and
     * {@code outputData.getWinner()} says who won.
     */
    void prepareRoundOverView(ControlTankOutputData outputData);
}
