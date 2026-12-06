package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import interface_adapter.collect_power_up.PowerUpState;
import interface_adapter.collect_power_up.PowerUpViewModel;

/**
 * Draws Collect Power-Up (UC4) on the game screen, from the power-up view model's state:
 * {@link #paintItems} on the ITEMS layer (power-ups lying on the map and the laser aim line) and
 * {@link #paintStatus} on the OVERLAY layer (each player's active power-up).
 */
public class PowerUpPainter {
    private static final int SIZE = 20;
    /** Icon images are drawn this big; the round badge inside fills about 80% of it. */
    private static final int ICON_SIZE = 28;
    private static final List<String> LABELS = List.of("Shotgun", "Cannon", "Laser", "Shield", "Shrink");
    private static final int MARGIN = 10;
    private static final Stroke DASHED = new BasicStroke(1.5f, BasicStroke.CAP_BUTT,
            BasicStroke.JOIN_MITER, 10f, new float[] {6f, 6f}, 0f);
    private static final Color AIM_COLOUR = new Color(255, 60, 60, 170);
    private static final int ICON_FONT_SIZE = 12;
    private static final int STATUS_FONT_SIZE = 14;
    /** Where the fallback letter sits inside its circle. */
    private static final int LETTER_OFFSET_X = 6;
    private static final int LETTER_OFFSET_Y = 15;
    /** Fallback colour for each power-up label, used when its icon image is missing. */
    private static final Map<String, Color> COLOURS = Map.of(
            "Shotgun", Color.ORANGE,
            "Cannon", Color.GRAY,
            "Shield", Color.CYAN,
            "Shrink", Color.MAGENTA,
            "Laser", Color.RED);

    private final PowerUpViewModel viewModel;
    /** Icon image for each power-up label, loaded from the sprites folder. */
    private final Map<String, BufferedImage> icons = new HashMap<>();

    public PowerUpPainter(PowerUpViewModel viewModel) {
        this.viewModel = viewModel;
        for (String label : LABELS) {
            final BufferedImage image = Sprites.load("powerup-" + label.toLowerCase() + ".png");
            if (image != null) {
                icons.put(label, image);
            }
        }
    }

    /**
     * Draws the laser aim lines, then each power-up on the map as its icon image, or as a coloured
     * circle with its first letter if the image is missing.
     *
     * @param graphics where to draw
     */
    public void paintItems(Graphics2D graphics) {
        paintAimLines(graphics);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, ICON_FONT_SIZE));
        for (PowerUpState.Icon icon : viewModel.getState().getIcons()) {
            final BufferedImage image = icons.get(icon.getLabel());
            if (image != null) {
                Sprites.drawCentred(graphics, image, icon.getX(), icon.getY(), ICON_SIZE, 0);
            }
            else {
                final int left = (int) icon.getX() - SIZE / 2;
                final int top = (int) icon.getY() - SIZE / 2;
                graphics.setColor(COLOURS.getOrDefault(icon.getLabel(), Color.LIGHT_GRAY));
                graphics.fillOval(left, top, SIZE, SIZE);
                graphics.setColor(Color.BLACK);
                graphics.drawOval(left, top, SIZE, SIZE);
                graphics.drawString(icon.getLabel().substring(0, 1), left + LETTER_OFFSET_X, top + LETTER_OFFSET_Y);
            }
        }
    }

    /**
     * Draws a dashed line along where a held laser would bounce.
     *
     * @param graphics where to draw
     */
    private void paintAimLines(Graphics2D graphics) {
        final Stroke oldStroke = graphics.getStroke();
        graphics.setStroke(DASHED);
        graphics.setColor(AIM_COLOUR);
        for (List<double[]> path : viewModel.getState().getAimPaths()) {
            for (int i = 1; i < path.size(); i++) {
                final double[] from = path.get(i - 1);
                final double[] to = path.get(i);
                graphics.drawLine((int) from[0], (int) from[1], (int) to[0], (int) to[1]);
            }
        }
        graphics.setStroke(oldStroke);
    }

    /**
     * Shows "P1: Shotgun (8s)" at the top left and Player 2's power-up at the top right.
     *
     * @param graphics where to draw
     */
    public void paintStatus(Graphics2D graphics) {
        final List<String> labels = viewModel.getState().getHudLabels();
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, STATUS_FONT_SIZE));
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i).isEmpty()) {
                continue;
            }
            final String text = "P" + (i + 1) + ": " + labels.get(i);
            final int width = graphics.getFontMetrics().stringWidth(text);
            int left = MARGIN;
            if (i > 0) {
                left = GameView.WIDTH - MARGIN - width;
            }
            // Bright white so it stands out on the dark maze floor.
            graphics.setColor(Color.WHITE);
            graphics.drawString(text, left, MARGIN + STATUS_FONT_SIZE);
        }
    }
}
