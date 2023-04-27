package api.data;

import database.data.Message;

import java.util.Base64;

/**
 * same as Message, but more bandwith-friendly for json serialization
 */
public record ApiMessage(String uuid, String channel, String room, String author, String content, Integer encryption, Long timestamp, Integer nanosecond_offset) {
    /**
     * Initializes a Json Message object from a Database Message object
     * @param m the Database Message
     */
    public ApiMessage(Message m) {
        this(
                m.uuid(),
                m.channel(),
                m.room(),
                m.author(),
                Base64.getEncoder().encodeToString(m.content()),
                m.encryption(),
                m.timestamp().getEpochSecond(),
                m.timestamp().getNano()
        );
    }


}