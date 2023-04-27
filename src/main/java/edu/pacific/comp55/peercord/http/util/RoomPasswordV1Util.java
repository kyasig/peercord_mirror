package edu.pacific.comp55.peercord.http.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

import static edu.pacific.comp55.peercord.http.api.data.EncryptionPasswordType.PASSWORD_VERSION_1;

public class RoomPasswordV1Util {


    public static boolean checkPassword(byte[] hash, String password, byte[] salt, int versionIdentifier, int iterations) throws Exception {
        return Arrays.equals(hash, hashPassword(password, salt, versionIdentifier, iterations));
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
     * @throws Exception if something goes wrong
     */
    public static byte[] hashPassword(String password, byte[] salt, int versionIdentifier, int iterations) throws Exception {
        switch (versionIdentifier) {
            case PASSWORD_VERSION_1 -> {

                // ensure arguments match the spec
                if (salt.length != 64) throw new Exception("The V1 password storage specification requires a 64-byte salt, the given salt did not match this");

                // attempt to get algo
                MessageDigest messageDigest;
                try {
                    messageDigest = MessageDigest.getInstance("SHA-512");
                } catch (NoSuchAlgorithmException e) {
                    throw new Exception("Failed to validate a password because SHA-512 is not supported by this version of Java", e);
                }

                // create initial digest `password,salt,pepper`
                byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
                byte[] input = new byte[passwordBytes.length + 128];
                int digestIndex = 0;
                for (byte b : passwordBytes) input[digestIndex++] = b;
                for (byte b : salt) input[digestIndex++] = b;

                // do initial iteration
                byte[] digest = messageDigest.digest(input);

                // do subsequent iterations
                for (int i = 0; i < iterations - 1; i++) {
                    digest = messageDigest.digest(digest);
                }
                return digest;
            }
            default -> throw new Exception("Version identifier of given password is not supported by this client application");
        }
    }

    public static byte[] generateSecureSalt(int versionIdentifier) throws Exception {
        SecureRandom secureRandom = new SecureRandom();
        switch (versionIdentifier) {
            case PASSWORD_VERSION_1 -> {
                byte[] seed = new byte[64];
                secureRandom.nextBytes(seed);
                return seed;
            }
            default -> throw new Exception("Version identifier of given password is not supported by this server application");
        }
    }
}
