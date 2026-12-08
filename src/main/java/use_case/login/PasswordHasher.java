package use_case.login;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Derives and verifies salted password hashes. */
final class PasswordHasher {
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final int HASH_BYTES = HASH_BITS / Byte.SIZE;

    private final SecureRandom random = new SecureRandom();

    String hash(char[] password) {
        final byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        final Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));
    }

    boolean matches(char[] password, String storedHash) {
        final String[] parts = storedHash.split(":", -1);
        boolean match = false;
        if (parts.length == 2) {
            final Base64.Decoder decoder = Base64.getDecoder();
            try {
                final byte[] salt = decoder.decode(parts[0]);
                final byte[] expected = decoder.decode(parts[1]);
                match = salt.length == SALT_BYTES && expected.length == HASH_BYTES
                        && MessageDigest.isEqual(expected, derive(password, salt));
            }
            catch (IllegalArgumentException invalidEncoding) {
                // Malformed stored credentials cannot match.
            }
        }
        return match;
    }

    private byte[] derive(char[] password, byte[] salt) {
        final PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        }
        catch (GeneralSecurityException unavailable) {
            throw new IllegalStateException("Password hashing is unavailable", unavailable);
        }
        finally {
            spec.clearPassword();
        }
    }
}
