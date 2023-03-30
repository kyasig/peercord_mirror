package database.data;

import java.time.Instant;

public record SecuredToken(Instant created, byte[] checksum) {
}
