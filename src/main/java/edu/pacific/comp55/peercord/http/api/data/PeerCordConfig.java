package edu.pacific.comp55.peercord.http.api.data;

public class PeerCordConfig {
    private String apiHostname;

    /**
     * Create with defaults
     */
    public static PeerCordConfig getDefault() {
        return new PeerCordConfig()
                .setApiHostname("http://localhost:8081");
    }


    private PeerCordConfig() {
    }

    public PeerCordConfig(PeerCordConfig p) {
        apiHostname = p.apiHostname;
    }

    public String getApiHostname() {
        return apiHostname;
    }

    public PeerCordConfig setApiHostname(String apiHostname) {
        this.apiHostname = apiHostname;
        return this;
    }
}
