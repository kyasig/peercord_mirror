package edu.pacific.comp55.peercord.http.api.data.edit;

public class AccountEditSpec {
    private String email;
    private String password;

    public AccountEditSpec() {
        email = null;
        password = null;
    }

    public AccountEditSpec editEmail(String newEmail) {
        email = newEmail;
        return this;
    }

    public AccountEditSpec editPassword(String newPassword) {
        password = newPassword;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
