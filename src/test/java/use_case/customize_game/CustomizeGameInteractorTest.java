package use_case.customize_game;

import data_access.InMemoryGameSettingsDataAccessObject;
import entity.GameSettings;
import interface_adapter.customize_game.CustomizeGameController;
import interface_adapter.customize_game.CustomizeGamePresenter;
import interface_adapter.customize_game.CustomizeGameViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomizeGameInteractorTest {
    private final InMemoryGameSettingsDataAccessObject settings = new InMemoryGameSettingsDataAccessObject();
    private final CustomizeGameViewModel viewModel = new CustomizeGameViewModel();
    private final CustomizeGameController controller = new CustomizeGameController(
            new CustomizeGameInteractor(settings, new CustomizeGamePresenter(viewModel)));

    @Test
    void theNormalRulesComeFirst() {
        assertFalse(settings.getSettings().isRandomSpawns());

        controller.loadSettings();

        assertFalse(viewModel.getState().isRandomSpawns());
    }

    @Test
    void turningOnRandomSpawnsSavesItAndShowsIt() {
        List<String> events = new ArrayList<>();
        viewModel.addPropertyChangeListener(e -> events.add(e.getPropertyName()));

        controller.execute(true);

        assertTrue(settings.getSettings().isRandomSpawns());
        assertTrue(viewModel.getState().isRandomSpawns());
        assertEquals(List.of("state"), events);
    }

    @Test
    void openingTheScreenShowsWhatWasSaved() {
        settings.saveSettings(GameSettings.DEFAULT.withRandomSpawns(true));

        controller.loadSettings();

        assertTrue(viewModel.getState().isRandomSpawns());
    }
}
