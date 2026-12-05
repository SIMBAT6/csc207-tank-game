package view;

import interface_adapter.customize_game.CustomizeGameController;
import interface_adapter.customize_game.CustomizeGameState;
import interface_adapter.customize_game.CustomizeGameViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The Custom screen: rules players can change before a match. Each option is a row with a short explanation;
 * a change is saved at once and applies from the next match.
 */
public class CustomGameView extends JPanel implements PropertyChangeListener {
    public static final String VIEW_NAME = CustomizeGameViewModel.VIEW_NAME;

    private final CustomizeGameViewModel viewModel;
    private final JCheckBox randomSpawns = new JCheckBox("Random spawn positions");
    private final JButton backButton = new JButton("Back");
    private Runnable backAction = () -> { };

    public CustomGameView(CustomizeGameViewModel viewModel, CustomizeGameController controller) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(40, 120, 40, 120));

        final JLabel title = new JLabel("Custom", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        add(title, BorderLayout.NORTH);

        final JPanel options = new JPanel();
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        addOption(options, randomSpawns, "Both tanks start anywhere, facing any direction, picked again every round.");
        add(options, BorderLayout.CENTER);

        final JPanel buttons = new JPanel();
        buttons.add(backButton);
        add(buttons, BorderLayout.SOUTH);

        randomSpawns.addActionListener(e -> controller.execute(randomSpawns.isSelected()));
        backButton.addActionListener(e -> backAction.run());
        showState(viewModel.getState());
    }

    private static void addOption(JPanel options, JCheckBox checkBox, String explanation) {
        checkBox.setFont(checkBox.getFont().deriveFont(Font.BOLD, 15f));
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.add(checkBox);
        final JLabel note = new JLabel(explanation);
        note.setForeground(Color.GRAY);
        note.setBorder(BorderFactory.createEmptyBorder(0, 26, 0, 0));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        options.add(note);
        options.add(Box.createVerticalStrut(16));
    }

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
