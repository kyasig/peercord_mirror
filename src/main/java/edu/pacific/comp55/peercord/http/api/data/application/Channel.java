package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequestsV1;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

public class Channel extends PeerCordObject {
    private final String uuid;
    private final String room_uuid;
    private final Instant timestamp;


    public Channel(PeerCordClient peerCordClient, String uuid, String room_uuid, Instant timestamp) {
        super(peerCordClient);
        this.uuid = uuid;
        this.room_uuid = room_uuid;
        this.timestamp = timestamp;
    }

    public String getUuid() {
        return uuid;
    }

    public String getRoom_uuid() {
        return room_uuid;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    // todo: attachment array
    public Mono<Message> sendMessage(byte[] encrypted_content, int encryptionType) {
        ApiRequestsV1.MessageSendInChannelRequestContent request = new ApiRequestsV1.MessageSendInChannelRequestContent()
                .setRoom_uuid(room_uuid)
                .setChannel_uuid(uuid)
                .setEncrypted_content(Base64.getEncoder().encodeToString(encrypted_content))
                .setEncryption_type(encryptionType);
        return getPeerCordClient().doAsyncApiRequest(
                "/api/v1/room/text_channel/message", "POST",
                        request,
                        ApiRequestsV1.MessageSendInChannelResponseContent.class)
                .map(r -> r.toMessage(getPeerCordClient(), request))
                .checkpoint();
    }

    /**
     * gets the most recent messages in the channel from oldest to newest
     * @param count max number of messages to get (max 100)
     */
    public Flux<Message> getLatestMessages(int count) {
        return getPeerCordClient().doAsyncApiRequest(
                "/api/v1/room/text_channel/message", "GET",
                new ApiRequestsV1.ChannelMessagesGetRequestContent()
                        .setRoom_uuid(room_uuid)
                        .setChannel_uuid(uuid)
                        .setMax_number(count),
                ApiRequestsV1.ChannelMessagesGetResponseContent.class)
                        .flatMapIterable(r -> Arrays.stream(r.getMessages())
                                .map(m -> m.toMessage(this.getPeerCordClient()))
                                .toList())
                .checkpoint();
    }

    /**
     * gets the messages around a timestamp in the channel from oldest to newest
     * @param count max number of messages to get (max 100)
     * @param timestamp the timestamp to check around
     * @param before If true check before timestamp, else after
     */
    public Flux<Message> getMessagesAroundTimestamp(int count, Instant timestamp, boolean before) {
        return getPeerCordClient().doAsyncApiRequest(
                        "/api/v1/room/text_channel/message", "GET",
                        new ApiRequestsV1.ChannelMessagesGetRequestContent()
                                .setRoom_uuid(room_uuid)
                                .setChannel_uuid(uuid)
                                .setMax_number(count)
                                .setBefore(before)
                                .setTimestamp(timestamp.getEpochSecond())
                                .setNanosecond_offset(timestamp.getNano()),
                        ApiRequestsV1.ChannelMessagesGetResponseContent.class)
                .flatMapIterable(r -> Arrays.stream(r.getMessages())
                        .map(m -> m.toMessage(this.getPeerCordClient()))
                        .toList())
                .checkpoint();
    }
}
