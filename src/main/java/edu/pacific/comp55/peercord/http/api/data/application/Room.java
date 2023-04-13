package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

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

    public Mono<List<String>> getMemberIDs() {
        // todo
        return Mono.empty();
    }

    /**
     * takes the list of member ids and resolves the user account for each one in flux
     * the advantage of using flux is that if there's 1000 members, and you only need like 10 of them to show on the
     * sidebar, you don't have to fetch all 1000
     */
    public Flux<User> getMembers() {
        // NOTE: this won't work until getMemberIDs() is finished
        return getMemberIDs()
                .flatMapIterable(
                        list -> Flux.fromStream(list.stream())
                                .flatMap(
                                        uuid -> getPeerCordClient().getUserByUuid(uuid)
                                ).toIterable()
                );
    }

    // abandoning channel support, all rooms have a dummy channel with the same uuid as the room
    public Mono<Channel> getChannel() {
        return Mono.fromCallable(
                () -> new Channel(getPeerCordClient(), getUuid(), getUuid(), getCreation())
        );
    }

    public Instant getCreation() {
        return creation;
    }

    @Override
    public Mono<Room> update() {
        return getPeerCordClient().getRoomByUuid(uuid);
    }

}
