package interface_adapter.customize_game;

import interface_adapter.ViewModel;

/** State of the Custom screen. */
public class CustomizeGameViewModel extends ViewModel<CustomizeGameState> {
    public static final String VIEW_NAME = "custom";

    public CustomizeGameViewModel() {
        super(VIEW_NAME);
        setState(new CustomizeGameState());
    }
}
