package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequestsV1;
import edu.pacific.comp55.peercord.http.util.RoomPasswordV1Util;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static edu.pacific.comp55.peercord.http.api.data.EncryptionPasswordType.PASSWORD_VERSION_1;

public class Room extends PeerCordObject {

    private final String uuid;
    private final String name;
    private final String description;
    private final String icon;
    private final String owner;
    private final Instant creation;
    private final String[] members;
    private final byte[] hash;
    private final byte[] salt;
    private final int iterations;
    private final int algo;

    public Room(PeerCordClient peerCordClient, String uuid, String name, String description, String icon, String owner, Instant creation, String[] members, byte[] hash, byte[] salt, int iterations, int algo) {
        super(peerCordClient);
        this.uuid = uuid;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.owner = owner;
        this.creation = creation;
        this.members = members;
        this.hash = hash;
        this.salt = salt;
        this.iterations = iterations;
        this.algo = algo;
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
        return Mono.fromCallable(() -> Arrays.stream(members).toList());
    }
    public int getAlgo() {
        return algo;
    }
    
    public int getIterations() {
        return iterations;
    }

    public Mono<Invite> createInvite(Instant expiration, Integer max_joins) {
        ApiRequestsV1.InvitePutRequestContent req = new ApiRequestsV1.InvitePutRequestContent(uuid, expiration == null ? null : expiration.getEpochSecond(), max_joins);
        return getPeerCordClient().doAsyncApiRequest(
                        "/api/v1/invite",
                        "PUT",
                        req,
                        ApiRequestsV1.InvitePutResponseContent.class)
                .flatMap(i -> i.toInvite(getPeerCordClient(), req))
                .checkpoint();
    }
    public Mono<Invite> createInvite(Instant expiration) {
        return createInvite(expiration, null);
    }
    public Mono<Invite> createInvite(Integer max_joins) {
        return createInvite(null, max_joins);
    }
    public Mono<Invite> createInvite() {
        return createInvite(null, null);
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

    public boolean checkPassword(String password) throws Exception {
        return RoomPasswordV1Util.checkPassword(hash, password, salt, algo, iterations);
    }

    public Optional<String> getStoredPassword() {
        String stored = getPeerCordClient().getData().getRoomUuidToPasswordMap().getOrDefault(uuid, null);
        return stored == null ? Optional.empty() : Optional.of(stored);
    }

    public Instant getCreation() {
        return creation;
    }

    @Override
    public Mono<Room> update() {
        return getPeerCordClient().getRoomByUuid(uuid);
    }

}
