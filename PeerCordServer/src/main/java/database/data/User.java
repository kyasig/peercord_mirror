package database.data;

import java.time.Instant;

public record User(String uuid, String username, String icon, String about, Instant timestamp) {

}
