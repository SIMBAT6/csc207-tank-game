package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import interface_adapter.customize_game.CustomizeGameController;
import interface_adapter.customize_game.CustomizeGameState;
import interface_adapter.customize_game.CustomizeGameViewModel;

/**
 * The Custom screen: rules players can change before a match. Each option is a row with a short explanation;
 * a change is saved at once and applies from the next match.
 */
public class CustomGameView extends JPanel implements PropertyChangeListener {
    public static final String VIEW_NAME = CustomizeGameViewModel.VIEW_NAME;

    /** Space between the title, the options and the buttons, and below each option (pixels). */
    private static final int GAP = 16;
    /** Empty space above and below the screen's content (pixels). */
    private static final int MARGIN_VERTICAL = 40;
    /** Empty space left and right of the screen's content (pixels). */
    private static final int MARGIN_HORIZONTAL = 120;
    private static final float TITLE_FONT_SIZE = 28f;
    private static final float OPTION_FONT_SIZE = 15f;
    /** Lines an option's explanation up with the check box's text rather than the box itself (pixels). */
    private static final int NOTE_INDENT = 26;

    private final CustomizeGameViewModel viewModel;
    private final JCheckBox randomSpawns = new JCheckBox("Random spawn positions");
    private final JButton backButton = new JButton("Back");
    private Runnable backAction = () -> { };

    /**
     * Builds the Custom screen.
     *
     * @param viewModel  holds the current settings to show
     * @param controller saves a setting as soon as the player changes it
     */
    public CustomGameView(CustomizeGameViewModel viewModel, CustomizeGameController controller) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, GAP));
        setBorder(BorderFactory.createEmptyBorder(MARGIN_VERTICAL, MARGIN_HORIZONTAL, MARGIN_VERTICAL,
                MARGIN_HORIZONTAL));

        final JLabel title = new JLabel("Custom", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        add(title, BorderLayout.NORTH);

        final JPanel options = new JPanel();
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        addOption(options, randomSpawns, "Both tanks start anywhere, facing any direction, picked again every round.");
        add(options, BorderLayout.CENTER);

        final JPanel buttons = new JPanel();
        buttons.add(backButton);
        add(buttons, BorderLayout.SOUTH);

        randomSpawns.addActionListener(event -> controller.execute(randomSpawns.isSelected()));
        backButton.addActionListener(event -> backAction.run());
        showState(viewModel.getState());
    }

    private static void addOption(JPanel options, JCheckBox checkBox, String explanation) {
        checkBox.setFont(checkBox.getFont().deriveFont(Font.BOLD, OPTION_FONT_SIZE));
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.add(checkBox);
        final JLabel note = new JLabel(explanation);
        note.setForeground(Color.GRAY);
        note.setBorder(BorderFactory.createEmptyBorder(0, NOTE_INDENT, 0, 0));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.add(note);
        options.add(Box.createVerticalStrut(GAP));
    }

    /**
     * Sets what the Back button does.
     *
     * @param backAction run when the player clicks Back
     */
    public void setBackAction(Runnable backAction) {
        this.backAction = backAction;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        showState(viewModel.getState());
    }

    private void showState(CustomizeGameState state) {
        randomSpawns.setSelected(state.isRandomSpawns());
    }
}
