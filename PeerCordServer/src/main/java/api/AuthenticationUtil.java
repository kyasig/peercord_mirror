package api;

import exception.NonConformingPasswordStorage;
import exception.ServerException;
import exception.UnsupportedPasswordStorageVersion;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import static api.AuthenticationVersions.PASSWORD_STORAGE_VERSION_1;

public class AuthenticationUtil {
    // todo: move pepper to config
    public static final byte[] PEPPER = {88, 41, 106, -99, 58, 17, -25, -52, 94, -51, 89, -86, 52, -124, 38, -121, 63, -41, -54, -57, 52, 113, 13, 77, -35, -93, -34, -114, 125, -122, -35, 107, -11, -57, -27, 94, -95, -66, -64, -119, -15, -23, -28, -9, 42, 1, -11, 55, -36, 15, -96, 62, 114, -88, 19, 31, -46, 85, 53, 126, 62, -97, 29, 59};

    public static final int AUTH_V1_PASSWORD_ITERATIONS = 1024;
    /**
     * Helper function to parse a basic Authorization header
     * Auth header syntax: "type encodedAuthString"
     * encodedAuthString: Base64 encoded "username:password"
     *
     * @param rawAuthHeader the header value (ex: "Basic U0hJVDpBQUFBQUFBQUFB")
     * @return The username/password pair of the auth header, or null if invalid (ex: ["SOMEDUDEIDK", "AAAAAAAAAA"])
     */
    public static String[] parseBasicAuthHeader(String rawAuthHeader) {
        // check for non-basic or null values
        if (rawAuthHeader == null || !rawAuthHeader.startsWith("Basic ")) {
            return null;
        }

        String encodedAuthString = rawAuthHeader.substring("Basic ".length());

        // empty auth string
        if (encodedAuthString.length() < 1) {
            return null;
        }

        try {
            String authString = new String(Base64.getDecoder().decode(encodedAuthString));
            String[] authPair = authString.split(":", 2);
            if (authPair.length == 2) return authPair;

            // malformed auth string
            return null;
        } catch (IllegalArgumentException e) {
            // malformed base64 string
            return null;
        }

    }


    public static boolean checkPassword(byte[] hash, String password, byte[] salt, byte[] pepper, int versionIdentifier, int iterations) throws ServerException {
        return Arrays.equals(hash, hashPassword(password, salt, pepper, versionIdentifier, iterations));
    }


    /**
     * Hashes the given password as per the given password storage requirement version
     * See "api.AuthenticationVersions" for more details
     *
     * @param password user's password (in plain text)
     * @param salt user's password's salt
     * @param versionIdentifier version of the password storage requirement
     * @param iterations number of iterations to use when hashing
     * @return the bytes of the hashed password
     * @throws ServerException if something goes wrong (and shouldn't be told to the user)
     */
    public static byte[] hashPassword(String password, byte[] salt, byte[] pepper, int versionIdentifier, int iterations) throws ServerException {
        switch (versionIdentifier) {
            case PASSWORD_STORAGE_VERSION_1 -> {

                // ensure arguments match the spec
                if (salt.length != 64) throw new NonConformingPasswordStorage("The V1 password storage specification requires a 64-byte salt, the given salt did not match this");
                if (PEPPER.length != 64) throw new NonConformingPasswordStorage("The V1 password storage specification requires a 64-byte pepper, the given pepper doesn't match this");

                // attempt to get algo
                MessageDigest messageDigest;
                try {
                    messageDigest = MessageDigest.getInstance("SHA-512");
                } catch (NoSuchAlgorithmException e) {
                    throw new ServerException("Failed to validate a password because SHA-512 is not supported by this version of Java", e);
                }

                // create initial digest `password,salt,pepper`
                byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
                byte[] input = new byte[passwordBytes.length + 128];
                int digestIndex = 0;
                for (byte b : passwordBytes) input[digestIndex++] = b;
                for (byte b : salt) input[digestIndex++] = b;
                for (byte b : pepper) input[digestIndex++] = b;

                // do initial iteration
                byte[] digest = messageDigest.digest(input);

                // do subsequent iterations
                for (int i = 0; i < iterations - 1; i++) {
                    digest = messageDigest.digest(digest);
                }
                return digest;
            }
            default -> throw new UnsupportedPasswordStorageVersion("Version identifier of given password is not supported by this server application");
        }
    }

    public static byte[] generateSecureSalt(int versionIdentifier) throws UnsupportedPasswordStorageVersion {
        SecureRandom secureRandom = new SecureRandom();
        switch (versionIdentifier) {
            case PASSWORD_STORAGE_VERSION_1 -> {
                byte[] seed = new byte[64];
                secureRandom.nextBytes(seed);
                return seed;
            }
            default -> throw new UnsupportedPasswordStorageVersion("Version identifier of given password is not supported by this server application");
        }
    }
}
