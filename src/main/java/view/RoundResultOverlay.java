package view;

import interface_adapter.end_round.EndRoundState;
import interface_adapter.end_round.EndRoundViewModel;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Draws the score bar and the round-over banner on top of the game screen (UC5).
 * After a round (not the last one) it waits {@link #ROUND_DELAY_MS} and then starts the next round.
 * Register it on the game screen's OVERLAY layer:
 * {@code gameView.addPainter(GameLayer.OVERLAY, g -> overlay.paint(g, GameView.WIDTH, GameView.HEIGHT))}.
 */
public class RoundResultOverlay implements PropertyChangeListener {
    public static final int ROUND_DELAY_MS = 2500;

    private final EndRoundViewModel viewModel;
    private final Timer nextRoundTimer;
    private Runnable nextRoundAction = () -> { };
    private boolean showBanner;

    public RoundResultOverlay(EndRoundViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);
        nextRoundTimer = new Timer(ROUND_DELAY_MS, e -> {
            showBanner = false;
            nextRoundAction.run();
        });
        nextRoundTimer.setRepeats(false);
    }

    /** What to run when the delay after a round is over (Start Match's next round, UC2). */
    public void setNextRoundAction(Runnable nextRoundAction) {
        this.nextRoundAction = nextRoundAction;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // End Round runs on a background thread (it calls the account API); Swing work goes to the event thread.
        if (EndRoundViewModel.WARNING.equals(evt.getPropertyName())) {
            // Only the warning changed; paint reads it every frame, and the banner and timer stay as they are.
            return;
        }
        SwingUtilities.invokeLater(() -> {
            final EndRoundState state = viewModel.getState();
            showBanner = state.getBanner() != null;
            if (showBanner && !state.isMatchOver()) {
                nextRoundTimer.restart();
            }
        });
    }

    /** Clears the score and banner for a new match. */
    public void reset() {
        nextRoundTimer.stop();
        showBanner = false;
        viewModel.setState(new EndRoundState());
    }

    /** Draws the score bar and, after a round, the banner. */
    public void paint(Graphics2D g, int width, int height) {
        final EndRoundState state = viewModel.getState();

        g.setFont(g.getFont().deriveFont(Font.BOLD, 18f));
        // Bright white so it stands out on the dark maze floor.
        g.setColor(Color.WHITE);
        drawCentered(g, "P1  " + state.getScore1() + " : " + state.getScore2() + "  P2", width, 24);
        // Under the score bar, not the banner: saving finishes after the result is shown, maybe after the banner.
        if (state.getWarning() != null) {
            g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
            g.setColor(new Color(255, 200, 80));
            drawCentered(g, state.getWarning(), width, 44);
        }

        if (!showBanner) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, height / 2 - 60, width, 120);

        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 32f));
        drawCentered(g, state.getBanner(), width, height / 2);

        g.setFont(g.getFont().deriveFont(Font.PLAIN, 14f));
        if (state.isMatchOver()) {
            g.setColor(Color.LIGHT_GRAY);
            drawCentered(g, "Press Esc to return to the menu", width, height / 2 + 48);
        }
    }

    private static void drawCentered(Graphics2D g, String text, int width, int baselineY) {
        final FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, (width - metrics.stringWidth(text)) / 2, baselineY);
    }
}
