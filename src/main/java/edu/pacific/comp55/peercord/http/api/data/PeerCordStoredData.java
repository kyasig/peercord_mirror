package edu.pacific.comp55.peercord.http.api.data;

public class PeerCordStoredData {
    private String authenticationToken;
    private String accountUuid;

    public static PeerCordStoredData getDefault() {
        return new PeerCordStoredData()
                .setAuthenticationToken(null)
                .setAccountUuid(null);
    }

    public String getAuthenticationToken() {
        return authenticationToken;
    }

    public PeerCordStoredData setAuthenticationToken(String authenticationToken) {
        this.authenticationToken = authenticationToken;
        return this;
    }

    public String getAccountUuid() {
        return accountUuid;
    }

    public PeerCordStoredData setAccountUuid(String accountUuid) {
        this.accountUuid = accountUuid;
        return this;
    }
}
