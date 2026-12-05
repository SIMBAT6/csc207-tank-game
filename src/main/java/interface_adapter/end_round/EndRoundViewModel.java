package interface_adapter.end_round;

import interface_adapter.ViewModel;

/**
 * Score bar and round-over banner drawn on top of the game screen.
 */
public class EndRoundViewModel extends ViewModel<EndRoundState> {
    public static final String VIEW_NAME = "end round";
    /** Fired when only the warning changed (results could not be saved). */
    public static final String WARNING = "warning";

    public EndRoundViewModel() {
        super(VIEW_NAME);
        setState(new EndRoundState());
    }
}
