package use_case.login;

/** Carries the credentials and player side for an account request. */
public final class LoginInputData {
    private final String username;
    private final char[] password;
    private final int side;

    public LoginInputData(String username, char[] password, int side) {
        if (side != 1 && side != 2) {
            throw new IllegalArgumentException("Choose Player 1 or Player 2.");
        }
        this.username = username.strip();
        this.password = password;
        this.side = side;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Returns the password array, which the caller clears after the use case finishes.
     *
     * @return the caller-owned password array
     */
    public char[] getPassword() {
        return password;
    }

    public int getSide() {
        return side;
    }
}
