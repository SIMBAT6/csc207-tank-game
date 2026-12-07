package interface_adapter.start_match;

import use_case.start_match.MatchFormat;
import use_case.start_match.StartMatchInputBoundary;
import use_case.start_match.StartMatchInputData;

/** Start match from the map and format selected in the menu. */
public final class StartMatchController {
    private final StartMatchInputBoundary interactor;

    public StartMatchController(StartMatchInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Send the player's selections to the start-match use case.
     * @param mapId the selected map ID
     * @param format the selected match format
     */

    public void startMatch(String mapId, MatchFormat format) {
        interactor.execute(new StartMatchInputData(mapId, format));
    }
}
