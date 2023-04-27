package edu.pacific.comp55.peercord.http.api.data.application;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.request.ApiRequestsV1;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;

public class Message extends PeerCordObject {
    private final String uuid;
    private final String channel;
    private final String room;
    private final String author;
    private final byte[] content;
    private final int encryption;
    private final Instant timestamp;

    public Message(PeerCordClient peerCordClient, String uuid, String channel, String room, String author, byte[] content, int encryption, Instant timestamp) {
        super(peerCordClient);
        this.uuid = uuid;
        this.channel = channel;
        this.room = room;
        this.author = author;
        this.content = content;
        this.encryption = encryption;
        this.timestamp = timestamp;
    }

    /**
     * gets the author of the message as a user object
     */
    public Mono<User> getAuthorAsUser() {
        return getPeerCordClient().getUserByUuid(author);
    }

    /**
     * gets messages in this channel after this message
     * @param count max number of messages to get (max 100)
     */
    public Flux<Message> getMessagesAfterThisOne(int count) {
        return getPeerCordClient().doAsyncApiRequest(
                        "/api/v1/room/text_channel/message", "GET",
                        new ApiRequestsV1.ChannelMessagesGetRequestContent()
                                .setRoom_uuid(room)
                                .setChannel_uuid(channel)
                                .setMax_number(count)
                                .setBefore(false)
                                .setTimestamp(timestamp.getEpochSecond())
                                .setNanosecond_offset(timestamp.getNano() + 1),
                        ApiRequestsV1.ChannelMessagesGetResponseContent.class)
                .flatMapIterable(r -> Arrays.stream(r.getMessages())
                        .map(m -> m.toMessage(this.getPeerCordClient()))
                        .toList())
                .checkpoint();
    }

    public String getUuid() {
        return uuid;
    }

    public String getChannel() {
        return channel;
    }

    public String getRoom() {
        return room;
    }

    public String getAuthor() {
        return author;
    }

    public byte[] getContent() {
        return content;
    }

    public int getEncryption() {
        return encryption;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Message{" +
                "uuid='" + uuid + '\'' +
                ", channel='" + channel + '\'' +
                ", room='" + room + '\'' +
                ", author='" + author + '\'' +
                ", content=" + Arrays.toString(content) +
                ", encryption=" + encryption +
                ", timestamp=" + timestamp +
                '}';
    }
}
