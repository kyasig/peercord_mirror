package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;

public class Account extends PeerCordObject {
    private final String uuid;
    private final String email;
    private final String[] rooms;
    private final String[] friends;

    public Account(PeerCordClient peerCordClient, String uuid, String email, String[] rooms, String[] friends) {
        super(peerCordClient);
        this.uuid = uuid;
        this.email = email;
        this.rooms = rooms;
        this.friends = friends;
    }

    public String getUuid() {
        return uuid;
    }

    public String getEmail() {
        return email;
    }

    public String[] getRoomUUIDs() {
        return rooms;
    }

    public String[] getFriendUUIDs() {
        return friends;
    }

    public Mono<User> getAsUser() {
        return getPeerCordClient().getUserByUuid(uuid);
    }

    /**
     * takes the list of room uuids and resolves them iteratively as needed
     */
    public Flux<Room> getRooms() {
        return Flux.fromStream(Arrays.stream(getRoomUUIDs()))
                .flatMap(s -> getPeerCordClient().getRoomByUuid(s))
                .checkpoint();
    }
    /**
     * takes the list of friend uuids and resolves them iteratively as needed
     */
    public Flux<User> getFriends() {
        return Flux.fromStream(Arrays.stream(getFriendUUIDs()))
                .flatMap(s -> getPeerCordClient().getUserByUuid(s))
                .checkpoint();
    }




//    @Override
//    public Mono<Room> update() {
//        return getPeerCordClient().getRoomByUuid(uuid);
//    }
}
