package edu.pacific.comp55.peercord.http.api.cache;

import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import org.cache2k.Cache;
import org.cache2k.Cache2kBuilder;

import java.time.Duration;

public class ClientCache {
    private final Cache<String, User> uuidToUserCache;
    private final Cache<String, String> usernameToUuidCache;
    private final Cache<String, Room> uuidToRoomCache;

    public ClientCache() {
        uuidToUserCache = new Cache2kBuilder<String, User>() {}
                .name("UUID to User Cache")
                .eternal(false)
                .entryCapacity(420)
                .expireAfterWrite(Duration.ofMinutes(5))
                .build();

        usernameToUuidCache = new Cache2kBuilder<String, String>() {}
                .name("Username to UUID Cache")
                .eternal(false)
                .entryCapacity(420)
                .expireAfterWrite(Duration.ofSeconds(5))    // don't keep this for very long
                .build();

        uuidToRoomCache = new Cache2kBuilder<String, Room>() {}
                .name("UUID to Room Cache")
                .eternal(false)
                .entryCapacity(200)
                .expireAfterWrite(Duration.ofMinutes(3))
                .build();
    }


    public void insertCache(User user) {
        usernameToUuidCache.put(user.getUsername(), user.getUuid());
        uuidToUserCache.containsAndRemove(user.getUuid());
        uuidToUserCache.put(user.getUuid(), user);
    }


    public void insertCache(Room room) {
        uuidToRoomCache.put(room.getUuid(), room);
    }

    public User getUserByUuid(String uuid) {
        return uuidToUserCache.get(uuid);
    }

    public User getUserByUsername(String username) {
        String uuid = usernameToUuidCache.get(username);
        if (uuid == null) return null;
        return uuidToUserCache.get(username);
    }
    public Room getRoomByUuid(String uuid) {
        return uuidToRoomCache.get(uuid);
    }
}
