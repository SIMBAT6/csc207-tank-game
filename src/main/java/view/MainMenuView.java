package view;

import java.awt.Component;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import interface_adapter.start_match.StartMatchController;
import use_case.start_match.MatchFormat;
import use_case.start_match.PresetMaps;

/**
 * The main menu and current player names.
 */
public class MainMenuView extends JPanel {
    public static final String VIEW_NAME = "main menu";

    /** Empty space above and below the menu (pixels). */
    private static final int MARGIN_VERTICAL = 80;
    private static final float TITLE_FONT_SIZE = 36f;
    /** Space below the title (pixels). */
    private static final int TITLE_GAP = 24;
    /** Space below the player names (pixels). */
    private static final int PLAYERS_GAP = 16;
    /** Space below each button (pixels). */
    private static final int BUTTON_GAP = 12;

    private final JLabel players = new JLabel();
    private final JButton startButton = new JButton("Start");
    private final JButton logInButton = new JButton("Log In");
    private final JButton customButton = new JButton("Custom");
    private final JButton leaderboardButton = new JButton("Leaderboard");

    /** Builds the menu with both players as guests; the map and format choices come with the Start controller. */
    public MainMenuView() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(MARGIN_VERTICAL, 0, MARGIN_VERTICAL, 0));

        final JLabel title = new JLabel("Ricochet Tanks");
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(TITLE_GAP));
        players.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPlayers("Guest 1", "Guest 2");
        add(players);
        add(Box.createVerticalStrut(PLAYERS_GAP));

        for (JButton button : new JButton[] {startButton, logInButton, customButton, leaderboardButton}) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(button);
            add(Box.createVerticalStrut(BUTTON_GAP));
        }

    }

    /**
     * Runs when the Custom button is clicked: opens the custom rules (Customize Game).
     *
     * @param action what the Custom button does
     */
    public void setCustomAction(Runnable action) {
        customButton.addActionListener(event -> action.run());
    }

    /**
     * Runs when the Leaderboard button is clicked (View Leaderboard, UC5).
     *
     * @param action what the Leaderboard button does
     */
    public void setLeaderboardAction(Runnable action) {
        leaderboardButton.addActionListener(event -> action.run());
    }

    /**
     * Shows who is playing on each side.
     *
     * @param player1 player 1's name, or a guest name
     * @param player2 player 2's name, or a guest name
     */
    public void showPlayers(String player1, String player2) {
        players.setText("Player 1: " + player1 + "     Player 2: " + player2);
    }

    /**
     * Runs when the Log In button is clicked (Log In, UC1).
     *
     * @param action what the Log In button does
     */
    public void setLoginAction(Runnable action) {
        logInButton.addActionListener(event -> action.run());
    }

    /**
     * Adds the map and format choices above the Start button, and makes Start send them (Start Match, UC2).
     *
     * @param controller starts a match with the chosen map and format
     */
    public void setStartMatchController(StartMatchController controller) {
        final List<String> mapIds = PresetMaps.getMapIds();
        final String[] choices = new String[mapIds.size() + 1];

        for (int index = 0; index < mapIds.size(); index++) {
            choices[index] = displayName(mapIds.get(index));
        }
        choices[mapIds.size()] = "Random";

        final JComboBox<String> maps = new JComboBox<>(choices);
        final JPanel selections = new JPanel();

        final JLabel mapLabel = new JLabel("Map");
        mapLabel.setLabelFor(maps);
        selections.add(mapLabel);
        selections.add(maps);

        final JComboBox<MatchFormat> formats = new JComboBox<>(MatchFormat.values());
        final JLabel formatLabel = new JLabel("Format");
        formatLabel.setLabelFor(formats);
        selections.add(formatLabel);
        selections.add(formats);

        selections.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(selections, getComponentZOrder(startButton));

        startButton.addActionListener(event -> {
            controller.startMatch(mapIdAt(mapIds, maps.getSelectedIndex()), (MatchFormat) formats.getSelectedItem());
        });
    }

    /**
     * The map id for a position in the map list, where the last position is Random.
     *
     * @param mapIds the preset maps, in list order
     * @param index  the selected position, or -1 if nothing is selected
     * @return the map id, {@link PresetMaps#RANDOM}, or null if nothing is selected
     */
    private static String mapIdAt(List<String> mapIds, int index) {
        String mapId = null;
        if (index == mapIds.size()) {
            mapId = PresetMaps.RANDOM;
        }
        else if (index >= 0) {
            mapId = mapIds.get(index);
        }
        return mapId;
    }

    private static String displayName(String mapId) {
        final StringBuilder name = new StringBuilder();
        for (String word : mapId.split("-")) {
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }
        return name.toString();
    }

    /**
     * Shows a pop-up saying why the match could not start.
     *
     * @param message what to fix, e.g. choose a map
     */
    public void showStartError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Cannot start match", JOptionPane.ERROR_MESSAGE);
    }
}
