package database.data;

import java.time.Instant;

public record Room(String uuid, String name, String description, String icon, String owner, Instant creation, String[] channels, String[] members) {
}
