package use_case.start_match;

/** Handle a request to start the match. */
public interface StartMatchInputBoundary {
    /**
     * Start match with the given selections.
     * @param inputData the selected map and match format
     */
    void execute(StartMatchInputData inputData);
}
