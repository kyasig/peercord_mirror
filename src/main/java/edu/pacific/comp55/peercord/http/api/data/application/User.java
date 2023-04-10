package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class User extends PeerCordObject {

    private final String uuid;
    private final String username;
    private final String icon;
    private final String about;
    private final Instant timestamp;

    public User(PeerCordClient client, String uuid, String username, String icon, String about, Instant timestamp) {
        super(client);
        this.uuid = uuid;
        this.username = username;
        this.icon = icon;
        this.about = about;
        this.timestamp = timestamp;
    }

    public String getUuid() {
        return uuid;
    }

    public String getUsername() {
        return username;
    }

    public String getIcon() {
        return icon;
    }

    public String getAbout() {
        return about;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public Mono<User> update() {
        return getPeerCordClient().getUserByUuid(uuid);
    }
}
