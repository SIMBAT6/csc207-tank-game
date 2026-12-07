package use_case.start_match;

import entity.Match;

/** Reports the outcome of the request to start match. */
public interface StartMatchOutputBoundary {
    /**
     * Shows a newly created match.
     * @param match the match to display
     */
    void presentSuccess(Match match);

    /**
     * Show why the match could not start.
     * @param message the error message to display
     */
    void presentError(String message);
}
