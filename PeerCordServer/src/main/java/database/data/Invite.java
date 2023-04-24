package database.data;

import java.time.Instant;

public record Invite(String uuid, String room, String creator, int max_join, Instant expires, Instant timestamp) {
}
