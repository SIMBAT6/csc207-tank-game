package use_case.login;

import java.io.IOException;
import java.util.Optional;

/** Defines the storage operations for registered accounts. */
public interface UserDataAccessInterface {
    /**
     * Looks up the password hash for an account.
     *
     * @param username the account name
     * @return the stored hash, if the account exists
     * @throws IOException if the account store cannot be read
     */
    Optional<String> findPasswordHash(String username) throws IOException;

    /**
     * Creates an account if the username is available.
     *
     * @param username the account name
     * @param passwordHash the salted password hash
     * @return whether the account was created
     * @throws IOException if the account store cannot be updated
     */
    boolean createUser(String username, String passwordHash) throws IOException;
}
