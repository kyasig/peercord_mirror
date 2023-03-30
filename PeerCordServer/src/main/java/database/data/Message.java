package database.data;

import api.data.ApiMessage;

import java.time.Instant;

public record Message(String uuid, String channel, String room, String author, byte[] content, int encryption, Instant timestamp) {

    /**
     * constructs a JsonMessage object from this one
     * @return the JsonMessage object
     */
    public ApiMessage toApiMessage() {
        return new ApiMessage(this);
    }
}
