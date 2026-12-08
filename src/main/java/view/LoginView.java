package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

/** Displays the two-player login form and its status. */
public final class LoginView extends JPanel {
    private static final int FORM_GAP = 20;
    private static final int MARGIN_VERTICAL = 36;
    private static final int MARGIN_HORIZONTAL = 20;
    private static final int LABEL_WIDTH = 76;
    private static final String BLANK_LABEL = " ";

    private final LoginController controller;
    private final JComboBox<String> side = new JComboBox<>(new String[] {"Player 1", "Player 2"});
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final JButton login = new JButton("Log In");
    private final JButton signup = new JButton("Sign Up");
    private final JButton guest = new JButton("Continue as Guest");
    private final JButton back = new JButton("Back");
    private final JLabel status = new JLabel(BLANK_LABEL, SwingConstants.CENTER);
    private final JLabel players = new JLabel(BLANK_LABEL, SwingConstants.CENTER);

    public LoginView(LoginController controller, LoginViewModel model, Runnable returnToMenu) {
        super(new BorderLayout(0, FORM_GAP));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(MARGIN_VERTICAL, MARGIN_HORIZONTAL,
                MARGIN_VERTICAL, MARGIN_HORIZONTAL));

        add(players, BorderLayout.NORTH);
        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row("Side", side));
        form.add(row("Username", username));
        form.add(row("Password", password));

        final JPanel actions = new JPanel(new FlowLayout());
        actions.add(login);
        actions.add(signup);
        actions.add(guest);
        actions.add(back);
        form.add(actions);
        add(form, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        login.addActionListener(event -> submit(false));
        signup.addActionListener(event -> submit(true));
        password.addActionListener(event -> submit(false));
        guest.addActionListener(event -> {
            password.setText("");
            controller.continueAsGuest(side.getSelectedIndex() + 1);
        });
        back.addActionListener(event -> {
            username.setText("");
            password.setText("");
            status.setText(BLANK_LABEL);
            returnToMenu.run();
        });
        model.addPropertyChangeListener(event -> render(model.getState()));
        render(model.getState());
    }

    private JPanel row(String labelText, javax.swing.JComponent field) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        final JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        label.setPreferredSize(new Dimension(LABEL_WIDTH, label.getPreferredSize().height));
        row.add(label);
        row.add(field);
        return row;
    }

    private void render(LoginState state) {
        players.setText("Player 1: " + state.getPlayer1Name() + "     Player 2: " + state.getPlayer2Name());
        status.setText(state.getMessage());
    }

    private void submit(boolean createAccount) {
        final String enteredName = username.getText();
        final char[] enteredPassword = password.getPassword();
        final int selectedSide = side.getSelectedIndex() + 1;
        password.setText("");
        setFormEnabled(false);
        if (createAccount) {
            status.setText("Creating account...");
        }
        else {
            status.setText("Logging in...");
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    if (createAccount) {
                        controller.signUp(enteredName, enteredPassword, selectedSide);
                    }
                    else {
                        controller.login(enteredName, enteredPassword, selectedSide);
                    }
                }
                finally {
                    Arrays.fill(enteredPassword, '\0');
                }
                return null;
            }

            @Override
            protected void done() {
                completeSubmission(this);
            }
        }.execute();
    }

    private void completeSubmission(SwingWorker<Void, Void> worker) {
        setFormEnabled(true);
        try {
            worker.get();
        }
        catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            status.setText("The account operation was interrupted.");
        }
        catch (ExecutionException error) {
            status.setText("The account operation failed.");
        }
    }

    private void setFormEnabled(boolean enabled) {
        for (javax.swing.JComponent field
                : new javax.swing.JComponent[] {side, username, password, login, signup, guest, back}) {
            field.setEnabled(enabled);
        }
    }
}
