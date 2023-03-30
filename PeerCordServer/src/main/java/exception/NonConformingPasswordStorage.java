package exception;

/**
 * For use when the password isn't stored correctly in the database.
 * Rather than telling the user we're having problems or telling them their password is wrong, we can assume there
 * is something seriously wrong with the way their password is stored, and it won't fix itself.
 * We can then either require the user to update their password or tell the user to contact the admin(s).
 */
public class NonConformingPasswordStorage extends ServerException {
    public NonConformingPasswordStorage(String message) {
        super(message);
    }
}
