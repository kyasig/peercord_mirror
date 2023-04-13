package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class Room extends PeerCordObject {

    private final String uuid;
    private final String name;
    private final String description;
    private final String icon;
    private final String owner;
    private final Instant creation;

    public Room(PeerCordClient peerCordClient, String uuid, String name, String description, String icon, String owner, Instant creation) {
        super(peerCordClient);
        this.uuid = uuid;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.owner = owner;
        this.creation = creation;
    }

    public String getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getIconURL() {
        return icon;
    }

    public String getOwnerId() {
        return owner;
    }

    public Mono<User> getOwner() {
        return getPeerCordClient().getUserByUuid(getOwnerId());
    }

    public Instant getCreation() {
        return creation;
    }

    @Override
    public Mono<User> update() {
        return null; //todo
//        return getPeerCordClient().getUserByUuid(uuid);
    }

}
