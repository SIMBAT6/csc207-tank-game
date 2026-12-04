package app;

import data_access.DBPlayerStatsDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryGameSettingsDataAccessObject;
import data_access.InMemoryCurrentPlayerDataAccessObject;
import entity.PowerUpFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.collect_power_up.CollectPowerUpController;
import interface_adapter.collect_power_up.CollectPowerUpPresenter;
import interface_adapter.collect_power_up.PowerUpViewModel;
import interface_adapter.control_tank.ControlTankController;
import interface_adapter.control_tank.ControlTankPresenter;
import interface_adapter.control_tank.ControlTankViewModel;
import interface_adapter.control_tank.KeyBindings;
import interface_adapter.customize_game.CustomizeGameController;
import interface_adapter.customize_game.CustomizeGamePresenter;
import interface_adapter.customize_game.CustomizeGameViewModel;
import interface_adapter.end_round.EndRoundController;
import interface_adapter.end_round.EndRoundPresenter;
import interface_adapter.end_round.EndRoundViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.view_leaderboard.LeaderboardViewModel;
import interface_adapter.view_leaderboard.ViewLeaderboardController;
import interface_adapter.view_leaderboard.ViewLeaderboardPresenter;
import use_case.collect_power_up.CollectPowerUpInteractor;
import use_case.control_tank.ControlTankInteractor;
import use_case.customize_game.CustomizeGameInteractor;
import use_case.end_round.EndRoundInteractor;
import use_case.login.LoginInteractor;
import use_case.session.CurrentPlayerDataAccessInterface;
import use_case.view_leaderboard.ViewLeaderboardInteractor;
import view.ControlTankPainter;
import view.CustomGameView;
import view.GameLayer;
import view.GameView;
import view.LeaderboardView;
import view.LoginView;
import view.MainMenuView;
import view.PowerUpPainter;
import view.RoundResultOverlay;
import view.ViewManager;
import entity.Match;
import interface_adapter.start_match.StartMatchController;
import interface_adapter.start_match.StartMatchPresenter;
import use_case.start_match.StartMatchInteractor;
import view.MazePainter;
import data_access.InMemoryMatchDataAccessObject;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.CardLayout;
import java.awt.Color;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.function.IntConsumer;

/**
 * Builds the application: creates each view and wires it to its use case.
 * Each use case lead adds an addXView() / addXUseCase() method here.
 *
 * <p>A use case that runs on the game screen plugs in like this (call after addGameView()):</p>
 * <pre>
 * public AppBuilder addCollectPowerUpUseCase() {
 *     PowerUpViewModel viewModel = new PowerUpViewModel();
 *     CollectPowerUpController controller = new CollectPowerUpController(
 *             new CollectPowerUpInteractor(matchDataAccessObject, new CollectPowerUpPresenter(viewModel), ...));
 *     gameView.addTickAction(() -> controller.execute(gameView.getTickCount()));
 *     gameView.addPainter(GameLayer.ITEMS, g -> powerUpPainter.paint(g, viewModel.getState()));
 *     return this;
 * }
 * </pre>
 * Tick actions run in the order the addXUseCase() methods are called in Main, so Control Tank (UC3)
 * must be added before Collect Power-Up (UC4).
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final DBPlayerStatsDataAccessObject playerStatsDataAccessObject = new DBPlayerStatsDataAccessObject();

    private final CurrentPlayerDataAccessInterface currentPlayers =
            new InMemoryCurrentPlayerDataAccessObject();
    /** The one current match, shared by Start Match (UC2), Collect Power-Up (UC4) and End Round (UC5). */
    private final InMemoryMatchDataAccessObject matchDataAccessObject =
            new InMemoryMatchDataAccessObject();
    /** The custom rules, changed on the Custom screen and read by Start Match (UC2). */
    private final InMemoryGameSettingsDataAccessObject gameSettingsDataAccessObject =
            new InMemoryGameSettingsDataAccessObject();

    /**
     * Runs once when a round ends, with {@code Match.PLAYER_1}, {@code PLAYER_2} or {@code DRAW}.
     * End Round (UC5) sets it to {@code endRoundController::execute}.
     */
    private IntConsumer roundOverAction = winner -> { };



    private MainMenuView mainMenuView;
    private GameView gameView;
    private LeaderboardViewModel leaderboardViewModel;
    private LeaderboardView leaderboardView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    public AppBuilder addMainMenuView() {
        mainMenuView = new MainMenuView();
        cardPanel.add(mainMenuView, MainMenuView.VIEW_NAME);
        return this;
    }

    public AppBuilder addGameView() {
        gameView = new GameView();
        cardPanel.add(gameView, GameView.VIEW_NAME);
        return this;
    }

    private void wireLogin() {
        Path accountsFile = Path.of(System.getProperty("user.home"),
                ".ricochet-tanks", "accounts.properties");
        LoginViewModel loginModel = new LoginViewModel();
        LoginInteractor loginInteractor = new LoginInteractor(
                new FileUserDataAccessObject(accountsFile), currentPlayers,
                new LoginPresenter(loginModel));
        LoginView loginView = new LoginView(new LoginController(loginInteractor),
                loginModel, () -> switchTo(MainMenuView.VIEW_NAME));
        cardPanel.add(loginView, loginModel.getViewName());
        mainMenuView.setLoginAction(() -> switchTo(loginModel.getViewName()));
        loginModel.addPropertyChangeListener(event -> mainMenuView.showPlayers(
                loginModel.getState().getPlayer1Name(), loginModel.getState().getPlayer2Name()));
    }

    public AppBuilder addLeaderboardView() {
        leaderboardViewModel = new LeaderboardViewModel();
        leaderboardView = new LeaderboardView(leaderboardViewModel);
        cardPanel.add(leaderboardView, LeaderboardView.VIEW_NAME);
        return this;
    }

    /** View Leaderboard (UC5): main menu button, Refresh and Back on the leaderboard screen. */
    public AppBuilder addViewLeaderboardUseCase() {
        final ViewLeaderboardPresenter presenter = new ViewLeaderboardPresenter(leaderboardViewModel);
        final ViewLeaderboardController controller = new ViewLeaderboardController(
                new ViewLeaderboardInteractor(playerStatsDataAccessObject, presenter));
        leaderboardView.setController(controller);
        leaderboardView.setBackAction(() -> switchTo(MainMenuView.VIEW_NAME));
        mainMenuView.setLeaderboardAction(() -> {
            switchTo(LeaderboardView.VIEW_NAME);
            leaderboardView.load();
        });
        return this;
    }

    /** Customize Game: the Custom button on the main menu opens the custom rules. Call after addMainMenuView(). */
    public AppBuilder addCustomizeGameUseCase() {
        final CustomizeGameViewModel viewModel = new CustomizeGameViewModel();
        final CustomizeGameController controller = new CustomizeGameController(new CustomizeGameInteractor(
                gameSettingsDataAccessObject, new CustomizeGamePresenter(viewModel)));
        final CustomGameView view = new CustomGameView(viewModel, controller);
        cardPanel.add(view, CustomGameView.VIEW_NAME);
        view.setBackAction(() -> switchTo(MainMenuView.VIEW_NAME));
        mainMenuView.setCustomAction(() -> {
            controller.loadSettings();
            switchTo(CustomGameView.VIEW_NAME);
        });
        return this;
    }

    /**
     * Control Tank (UC3): driving, firing, bouncing and hits every tick, drawn on the TANKS layer.
     * Call after addGameView() and before addCollectPowerUpUseCase().
     */
    public AppBuilder addControlTankUseCase() {
        final ControlTankViewModel viewModel = new ControlTankViewModel();
        final ControlTankController controller = new ControlTankController(
                new ControlTankInteractor(matchDataAccessObject, new ControlTankPresenter(viewModel)),
                KeyBindings.PLAYER_1, KeyBindings.PLAYER_2);
        gameView.addTickAction(() -> controller.execute(gameView.getPressedKeys()));
        gameView.addPainter(GameLayer.TANKS, new ControlTankPainter(viewModel));
        viewModel.addPropertyChangeListener(event -> {
            if (ControlTankViewModel.ROUND_OVER.equals(event.getPropertyName())) {
                roundOverAction.accept(viewModel.getState().getWinner());
            }
        });
        return this;
    }

    /** Collect Power-Up (UC4): runs every tick after Control Tank (UC3); call after addGameView(). */
    public AppBuilder addCollectPowerUpUseCase() {
        final Random random = new Random();
        final PowerUpViewModel viewModel = new PowerUpViewModel();
        final CollectPowerUpController controller = new CollectPowerUpController(
                new CollectPowerUpInteractor(matchDataAccessObject,
                        new CollectPowerUpPresenter(viewModel), new PowerUpFactory(random), random));
        final PowerUpPainter painter = new PowerUpPainter(viewModel);
        gameView.addTickAction(() -> controller.execute(gameView.getTickCount()));
        gameView.addPainter(GameLayer.ITEMS, painter::paintItems);
        gameView.addPainter(GameLayer.OVERLAY, painter::paintStatus);
        return this;
    }

    /**
     * End Round (UC5): when Control Tank reports the end of a round, score it, save the results through the
     * account API on a background thread, and show the score bar and round banner on the OVERLAY layer.
     * Call after addGameView() and addControlTankUseCase().
     */
    public AppBuilder addEndRoundUseCase() {
        final EndRoundViewModel viewModel = new EndRoundViewModel();
        final EndRoundController controller = new EndRoundController(new EndRoundInteractor(
                matchDataAccessObject, playerStatsDataAccessObject, new EndRoundPresenter(viewModel)));
        final RoundResultOverlay overlay = new RoundResultOverlay(viewModel);
        overlay.setNextRoundAction(this::startNextRound);
        gameView.addPainter(GameLayer.OVERLAY, g -> overlay.paint(g, GameView.WIDTH, GameView.HEIGHT));

        // A new match starts from 0 : 0 with no banner.
        final Match[] shownMatch = {null};
        gameView.addTickAction(() -> {
            final Match current = matchDataAccessObject.getCurrentMatch();
            if (current != shownMatch[0]) {
                shownMatch[0] = current;
                overlay.reset();
            }
        });

        roundOverAction = winner -> new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(winner);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                }
                catch (InterruptedException | ExecutionException ex) {
                    System.err.println("End Round failed: " + ex.getCause());
                    ex.printStackTrace();
                }
            }
        }.execute();
        return this;
    }

    public JFrame build() {
        wireLogin();
        // Placeholder navigation until the Start Match use case (UC2) exists.
        wireStartMatch();
        gameView.setBackAction(() -> {
            gameView.stop();
            matchDataAccessObject.setCurrentMatch(null);
            switchTo(MainMenuView.VIEW_NAME);
        });
        gameView.addPainter(GameLayer.OVERLAY, g -> {
            // Its own colour: the painters before it may leave any colour set.
            g.setColor(Color.DARK_GRAY);
            g.drawString("Esc: back to menu", 10, GameView.HEIGHT - 10);
        });

        JFrame application = new JFrame("Ricochet Tanks");
        application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        application.setResizable(false);
        application.add(cardPanel);

        switchTo(MainMenuView.VIEW_NAME);
        return application;
    }

    private void wireStartMatch() {
        StartMatchPresenter presenter = new StartMatchPresenter(match -> {
            matchDataAccessObject.setCurrentMatch(match);
            switchTo(GameView.VIEW_NAME);
            gameView.start();
        }, mainMenuView::showStartError);

        StartMatchInteractor interactor =
                new StartMatchInteractor(currentPlayers, gameSettingsDataAccessObject, presenter);
        mainMenuView.setStartMatchController(new StartMatchController(interactor));

        MazePainter painter = new MazePainter();
        gameView.addPainter(GameLayer.MAZE, graphics -> {
            Match match = matchDataAccessObject.getCurrentMatch();
            if (match != null) {
                painter.paint(graphics, match.getMaze());
            }
        });
    }

    private void startNextRound() {
        final Match match = matchDataAccessObject.getCurrentMatch();
        if (match != null && match.startRound()) {
            matchDataAccessObject.setCurrentMatch(match);
        }
    }

    private void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
    }
}
