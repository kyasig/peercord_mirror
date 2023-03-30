package api.data;

import database.data.SecuredToken;
import exception.ServerException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static java.lang.String.join;

public record Token(String accountUUID, Instant timestamp, String tokenUUID) {
    // token <accountUUID/userUUID>.<timestamp>.<tokenUUID>
    // all segments base64 encoded
    // api will check timestamp first, then look up if the token is valid for the given account uuid


    /**
     * gets a token from a raw http auth header
     * @return the token, or null if invalid
     */
    public static Token getFromAuthHeader(String header) {
        if (header.contains(" ")) return null;                          // token auth must be all one string

        String[] encodedChunks = header.split("\\.");

        if (encodedChunks.length != 3) return null;                     // token must have 3 chunks

        Base64.Decoder d = Base64.getDecoder();

        try {
            String userUuid = new String(d.decode(encodedChunks[0]));
            UUID ignored = UUID.fromString(userUuid);                   // test uuid-ness of the uuid

            Instant timestamp = Instant.ofEpochSecond(
                    Long.parseLong(
                            new String(d.decode(encodedChunks[1]))));
            if (timestamp == null) return null;
            // todo: check if token is before "token invalidation date config"


            String tokenUuid = new String(d.decode(encodedChunks[2]));
            ignored = UUID.fromString(tokenUuid);                       // test uuid-ness of the uuid
            return new Token(userUuid, timestamp, tokenUuid);
        } catch (IllegalArgumentException e) {
            // token is malformed
            return null;
        }

    }

    /**
     * Generates a securedToken object for use with the database
     * the token is hashed with the password hash to force token invalidation upon password change
     * @param passwordHash the account's password hash
     * @return a SecuredToken that can be added to or cross-referenced with one in the database
     * @throws ServerException if things go wrong
     */
    public SecuredToken generateSecuredToken(byte[] passwordHash) throws ServerException {
        // todo: idk if I finished this
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

            byte[] tokenBytes = this.toString().getBytes(StandardCharsets.UTF_8);

            byte[] input = new byte[passwordHash.length + tokenBytes.length];
            int digestIndex = 0;
            for (byte b : tokenBytes) input[digestIndex++] = b;
            for (byte b : passwordHash) input[digestIndex++] = b;

            return new SecuredToken(this.timestamp, messageDigest.digest(input));

        } catch (NoSuchAlgorithmException e) {
            throw new ServerException("Failed to generate a SecuredToken because SHA-256 is not supported by this version of Java");
        }
    }

    @Override
    public String toString() {
        Base64.Encoder encoder = Base64.getEncoder();
        String part1 = encoder.encodeToString(accountUUID.getBytes(StandardCharsets.UTF_8));
        String part2 = encoder.encodeToString(Long.toString(timestamp.getEpochSecond()).getBytes(StandardCharsets.UTF_8));
        String part3 = encoder.encodeToString(tokenUUID.getBytes(StandardCharsets.UTF_8));
        return join(".", part1, part2, part3);
    }
}
