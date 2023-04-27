package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequestsV1;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Optional;

public class Invite extends PeerCordObject {
    private final String uuid;
    private final String room;
    private final String roomName;
    private final String creator;
    private final Integer joinsLeft;
    private final Instant expires;
    private final Instant timestamp;

    public Invite(PeerCordClient peerCordClient, String uuid, String room, String roomName, String creator, Integer joinsLeft, Instant expires, Instant timestamp) {
        super(peerCordClient);
        this.uuid = uuid;
        this.room = room;
        this.roomName = roomName;
        this.creator = creator;
        this.joinsLeft = joinsLeft;
        this.expires = expires;
        this.timestamp = timestamp;
    }

    public String getUuid() {
        return uuid;
    }

    public String getRoomUuid() {
        return room;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getCreatorUuid() {
        return creator;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Optional<Integer> getJoinsLeft() {
        if (joinsLeft != null) {
            return Optional.of(joinsLeft);
        } else {
            return Optional.empty();
        }
    }

    public Optional<Instant> getExpiration() {
        if (expires != null) {
            return Optional.of(expires);
        } else {
            return Optional.empty();
        }
    }

    public Mono<User> getCreator() {
        return getPeerCordClient().getUserByUuid(uuid);
    }

    public Mono<Room> useInvite() {
        return getPeerCordClient().doAsyncApiRequest(
                "/api/v1/invite",
                "POST",
                new ApiRequestsV1.InvitePostRequestContent(uuid),
                ApiRequestsV1.InvitePostResponseContent.class)
                .flatMap(i -> i.getRoom(getPeerCordClient()))
                .checkpoint();
    }

    public boolean valid() {
        return getJoinsLeft().orElse(1) > 0 &&
                (getExpiration().isPresent() && Instant.now().isBefore(getExpiration().get()));
    }

    @Override
    public Mono<Invite> update() {
        return getPeerCordClient().getInviteByUuid(uuid);
    }
}
