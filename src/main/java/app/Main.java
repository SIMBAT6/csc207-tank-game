package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Starts Ricochet Tanks. */
public class Main {
    /**
     * Builds the window with every use case and shows it, on the Swing event thread.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showWindow);
    }

    private static void showWindow() {
        final JFrame application = new AppBuilder()
                .addMainMenuView()
                .addGameView()
                .addControlTankUseCase()
                .addCollectPowerUpUseCase()
                .addEndRoundUseCase()
                .addLeaderboardView()
                .addViewLeaderboardUseCase()
                .addCustomizeGameUseCase()
                .build();
        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
