package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

import interface_adapter.end_round.EndRoundState;
import interface_adapter.end_round.EndRoundViewModel;

/**
 * Draws the score bar and the round-over banner on top of the game screen (UC5).
 * After a round (not the last one) it waits {@link #ROUND_DELAY_MS} and then starts the next round.
 * Register it on the game screen's OVERLAY layer:
 * {@code gameView.addPainter(GameLayer.OVERLAY, g -> overlay.paint(g, GameView.WIDTH, GameView.HEIGHT))}.
 */
public class RoundResultOverlay implements PropertyChangeListener {
    public static final int ROUND_DELAY_MS = 2500;

    private static final float SCORE_FONT_SIZE = 18f;
    private static final float BANNER_FONT_SIZE = 32f;
    private static final float SMALL_FONT_SIZE = 14f;
    private static final int SCORE_BASELINE_Y = 24;
    private static final int WARNING_BASELINE_Y = 44;
    private static final Color WARNING_COLOR = new Color(255, 200, 80);
    private static final Color BANNER_BACKGROUND = new Color(0, 0, 0, 170);
    private static final int BANNER_HALF_HEIGHT = 60;
    private static final int HINT_OFFSET_Y = 48;

    private final EndRoundViewModel viewModel;
    private final Timer nextRoundTimer;
    private Runnable nextRoundAction = () -> { };
    private boolean showBanner;

    public RoundResultOverlay(EndRoundViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);
        nextRoundTimer = new Timer(ROUND_DELAY_MS, event -> {
            showBanner = false;
            nextRoundAction.run();
        });
        nextRoundTimer.setRepeats(false);
    }

    /**
     * Sets what to run when the delay after a round is over.
     *
     * @param nextRoundAction starts the next round (Start Match, UC2)
     */
    public void setNextRoundAction(Runnable nextRoundAction) {
        this.nextRoundAction = nextRoundAction;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // End Round runs on a background thread (it calls the account API); Swing work goes to the event thread.
        // When only the warning changed, paint reads it every frame, and the banner and timer stay as they are.
        if (!EndRoundViewModel.WARNING.equals(evt.getPropertyName())) {
            SwingUtilities.invokeLater(() -> {
                final EndRoundState state = viewModel.getState();
                showBanner = state.getBanner() != null;
                if (showBanner && !state.isMatchOver()) {
                    nextRoundTimer.restart();
                }
            });
        }
    }

    /** Clears the score and banner for a new match. */
    public void reset() {
        nextRoundTimer.stop();
        showBanner = false;
        viewModel.setState(new EndRoundState());
    }

    /**
     * Draws the score bar and, after a round, the banner.
     *
     * @param graphics where to draw
     * @param width    the game screen's width
     * @param height   the game screen's height
     */
    public void paint(Graphics2D graphics, int width, int height) {
        final EndRoundState state = viewModel.getState();

        graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, SCORE_FONT_SIZE));
        // Bright white so it stands out on the dark maze floor.
        graphics.setColor(Color.WHITE);
        drawCentered(graphics, "P1  " + state.getScore1() + " : " + state.getScore2() + "  P2", width,
                SCORE_BASELINE_Y);
        // Under the score bar, not the banner: saving finishes after the result is shown, maybe after the banner.
        if (state.getWarning() != null) {
            graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, SMALL_FONT_SIZE));
            graphics.setColor(WARNING_COLOR);
            drawCentered(graphics, state.getWarning(), width, WARNING_BASELINE_Y);
        }

        if (showBanner) {
            paintBanner(graphics, state, width, height);
        }
    }

    private static void paintBanner(Graphics2D graphics, EndRoundState state, int width, int height) {
        graphics.setColor(BANNER_BACKGROUND);
        graphics.fillRect(0, height / 2 - BANNER_HALF_HEIGHT, width, BANNER_HALF_HEIGHT * 2);

        graphics.setColor(Color.WHITE);
        graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, BANNER_FONT_SIZE));
        drawCentered(graphics, state.getBanner(), width, height / 2);

        graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, SMALL_FONT_SIZE));
        if (state.isMatchOver()) {
            graphics.setColor(Color.LIGHT_GRAY);
            drawCentered(graphics, "Press Esc to return to the menu", width, height / 2 + HINT_OFFSET_Y);
        }
    }

    private static void drawCentered(Graphics2D graphics, String text, int width, int baselineY) {
        final FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, (width - metrics.stringWidth(text)) / 2, baselineY);
    }
}
