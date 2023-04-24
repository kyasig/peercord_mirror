package database.data;

import java.time.Instant;

public record FriendRequest(String requested_by, String received_by, boolean accepted, Instant timestamp) {
}
