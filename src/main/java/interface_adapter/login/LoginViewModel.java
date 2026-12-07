package interface_adapter.login;

import interface_adapter.ViewModel;

/** Holds the state displayed by the login view. */
public final class LoginViewModel extends ViewModel<LoginState> {
    public LoginViewModel() {
        super("login");
        setState(new LoginState());
    }
}
