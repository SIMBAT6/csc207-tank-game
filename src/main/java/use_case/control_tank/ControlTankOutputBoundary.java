package use_case.control_tank;

/**
 * Receives what to draw after each tick.
 */
public interface ControlTankOutputBoundary {

    /**
     * A frame. After the round has ended, until End Round (UC5) scores it, frames still come here with
     * {@code outputData.getWinner()} set.
     *
     * @param outputData the tanks and bullets to draw
     */
    void prepareTickView(ControlTankOutputData outputData);

    /**
     * Called once, on the tick that leaves fewer than two tanks alive: the round is over and
     * {@code outputData.getWinner()} says who won.
     *
     * @param outputData the tanks and bullets to draw, and the winner
     */
    void prepareRoundOverView(ControlTankOutputData outputData);
}
