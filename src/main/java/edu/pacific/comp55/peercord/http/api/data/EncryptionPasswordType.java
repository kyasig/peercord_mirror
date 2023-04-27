package edu.pacific.comp55.peercord.http.api.data;

public class EncryptionPasswordType {
    /**
     * Password Storage V1:
     * Passwords are stored with SHA512 using a changeable number of iterations (current default is 1024)
     * -
     * PASSWORD is the user's password's bytes parsed with the UTF8_CHARSET
     * SALT is 64 bytes of random data determined at account creation or password change
     * PEPPER is 64 bytes of random data stored by the server, separate from the database
     * -
     * the first iteration is `(PASSWORD)(SALT)(PEPPER)`
     * all subsequent iterations are `(HASH)(SALT)(PEPPER)`
     * -
     * These specifications are STRICT - IF ANY OF THE ABOVE CHANGES, A DIFFERENT PASSWORD STORAGE VERSION MUST BE USED
     */
    public static final int PASSWORD_VERSION_1 = 1;
}
