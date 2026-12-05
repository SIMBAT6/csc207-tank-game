package interface_adapter.customize_game;

import use_case.customize_game.CustomizeGameOutputBoundary;
import use_case.customize_game.CustomizeGameOutputData;

/** Shows the custom rules now in force on the Custom screen. */
public class CustomizeGamePresenter implements CustomizeGameOutputBoundary {
    private final CustomizeGameViewModel viewModel;

    public CustomizeGamePresenter(CustomizeGameViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CustomizeGameOutputData outputData) {
        final CustomizeGameState state = viewModel.getState();
        state.setRandomSpawns(outputData.isRandomSpawns());
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}
