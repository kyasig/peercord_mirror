package edu.pacific.comp55.peercord.http.api.data.request;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.application.*;
import edu.pacific.comp55.peercord.http.api.data.response.ApiSuccessResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Base64;

public class ApiRequestsV1 {


    // /api/v1/invite
    // GET
    public static class InviteGetRequestContent extends ApiRequest {
        private String uuid;

        public InviteGetRequestContent(String uuid) {
            this.uuid = uuid;
        }

        public String getUuid() {
            return uuid;
        }

        public void setUuid(String uuid) {
            this.uuid = uuid;
        }
    }

    public static class InviteGetResponseContent extends ApiSuccessResponse {
        private final String room;
        private final String room_name;
        private final String creator;
        private final Integer max_join;
        private final Long expires;
        private final Long timestamp;

        public InviteGetResponseContent(String room, String room_name, String creator, Integer max_join, Long expires, Long timestamp) {
            this.room = room;
            this.room_name = room_name;
            this.creator = creator;
            this.max_join = max_join;
            this.expires = expires;
            this.timestamp = timestamp;
        }

        public String getRoom() {
            return room;
        }

        public String getRoom_name() {
            return room_name;
        }

        public String getCreator() {
            return creator;
        }

        public Integer getMax_join() {
            return max_join;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public Long getExpires() {
            return expires;
        }

        public Invite toInvite(PeerCordClient client, InviteGetRequestContent req) {
            return new Invite(client, req.uuid, room, room_name, creator, max_join, expires == null ? null : Instant.ofEpochSecond(expires), Instant.ofEpochSecond(timestamp));
        }
    }

    // PUT
    public static class InvitePutRequestContent extends ApiRequest {
        private String room_uuid;
        private Long expire;
        private Integer uses;

        public InvitePutRequestContent(String room_uuid, Long expire, Integer uses) {
            this.room_uuid = room_uuid;
            this.expire = expire;
            this.uses = uses;
        }

        public String getRoom_uuid() {
            return room_uuid;
        }

        public void setRoom_uuid(String room_uuid) {
            this.room_uuid = room_uuid;
        }

        public Long getExpire() {
            return expire;
        }

        public void setExpire(Long expire) {
            this.expire = expire;
        }

        public Integer getUses() {
            return uses;
        }

        public void setUses(Integer uses) {
            this.uses = uses;
        }
    }

    public static class InvitePutResponseContent extends ApiSuccessResponse {
        private final String uuid;
        private final long timestamp;

        public InvitePutResponseContent(String uuid, long timestamp) {
            this.uuid = uuid;
            this.timestamp = timestamp;
        }

        public String getUuid() {
            return uuid;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public Mono<Invite> toInvite(PeerCordClient client, InvitePutRequestContent req) {
            return new Invite(client, uuid, req.room_uuid, null, null, null, null, Instant.ofEpochSecond(timestamp)).update();
        }
    }

    // POST
    public static class InvitePostRequestContent extends ApiRequest {
        private final String invite_uuid;

        public InvitePostRequestContent(String invite_uuid) {
            this.invite_uuid = invite_uuid;
        }

        public String getInvite_uuid() {
            return invite_uuid;
        }
    }

    public static class InvitePostResponseContent extends ApiSuccessResponse {
        private final String room_uuid;

        public InvitePostResponseContent(String room_uuid) {
            this.room_uuid = room_uuid;
        }

        public String getRoom_uuid() {
            return room_uuid;
        }

        public Mono<Room> getRoom(PeerCordClient client) {
            return client.getRoomByUuid(room_uuid);
        }
    }


    // /api/v1/user
    // GET
    public static class UserGetRequestContent extends ApiRequest {
        private String uuid;
        private String username;

        public UserGetRequestContent() {

        }

        public String getUuid() {
            return uuid;
        }

        public String getUsername() {
            return username;
        }

        public UserGetRequestContent setUuid(String uuid) {
            this.uuid = uuid;
            return this;
        }

        public UserGetRequestContent setUsername(String username) {
            this.username = username;
            return this;
        }
    }

    public static class UserGetResponseContent extends ApiSuccessResponse {
        private final String uuid;
        private final String username;
        private final String icon;
        private final String about; //(status)
        private final long timestamp;

        public UserGetResponseContent(String uuid, String username, String icon, String about, long timestamp) {
            this.uuid = uuid;
            this.username = username;
            this.icon = icon;
            this.about = about;
            this.timestamp = timestamp;
        }

        public String getUuid() {
            return uuid;
        }

        public String getUsername() {
            return username;
        }

        public String getIcon() {
            return icon;
        }

        public String getAbout() {
            return about;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public User toUser(PeerCordClient client) {
            return new User(client, uuid, username, icon, about, Instant.ofEpochSecond(timestamp));
        }
    }

    // POST
    public static class UserPostRequestContent extends ApiRequest {
        private final String username;
        private final String about;
        private final String icon;

        public UserPostRequestContent(String username, String about, String icon) {
            this.username = username;
            this.about = about;
            this.icon = icon;
        }

        public String getUsername() {
            return username;
        }

        public String getAbout() {
            return about;
        }

        public String getIcon() {
            return icon;
        }
    }

    public static class UserPostResponseContent extends ApiSuccessResponse {
        public Mono<User> toUser(PeerCordClient client) {
            return client.getSelfAsUserNoCache();
        }
    }

    // /api/v1/account
    // GET
    // lol there is no request
    public static class AccountGetResponseContent extends ApiSuccessResponse {
        private final String uuid;
        private final String email;
        private final String[] rooms;
        private final String[] friends;

        public AccountGetResponseContent(String uuid, String email, String[] rooms, String[] friends) {
            this.uuid = uuid;
            this.email = email;
            this.rooms = rooms;
            this.friends = friends;
        }

        public String getUuid() {
            return uuid;
        }

        public String getEmail() {
            return email;
        }

        public String[] getRooms() {
            return rooms;
        }

        public String[] getFriends() {
            return friends;
        }

        public Account toAccount(PeerCordClient client) {
            return new Account(client, uuid, email, rooms, friends);
        }
    }

    // POST
    public static class AccountPostRequestContent extends ApiRequest {
        private final String email;
        private final String password;

        public AccountPostRequestContent(String email, String password) {
            this.email = email;
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }
    }

    public static class AccountPostResponseContent extends ApiSuccessResponse {
        public Mono<Account> toAccount(PeerCordClient client) {
            return client.getSelfAsAccount();
        }
    }

    // /api/v1/room
    // GET
    public static class RoomGetRequestContent extends ApiRequest {
        private String uuid;

        public RoomGetRequestContent() {

        }

        public String getUuid() {
            return uuid;
        }

        public RoomGetRequestContent setUuid(String uuid) {
            this.uuid = uuid;
            return this;
        }
    }

    public static class RoomGetResponseContent extends ApiSuccessResponse {
        private final String name;
        private final String description;
        private final String icon;
        private final String owner;
        private final long creation;
        private final String[] members;
        private final byte[] hash;
        private final byte[] salt;
        private final int iterations;
        private final int algo;

        public RoomGetResponseContent(String name, String description, String icon, String owner, long creation, String[] members, byte[] hash, byte[] salt, int iterations, int algo) {
            this.name = name;
            this.description = description;
            this.icon = icon;
            this.owner = owner;
            this.creation = creation;
            this.members = members;
            this.hash = hash;
            this.salt = salt;
            this.iterations = iterations;
            this.algo = algo;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public String getIcon() {
            return icon;
        }

        public String getOwner() {
            return owner;
        }

        public long getCreation() {
            return creation;
        }

        public String[] getMembers() {
            return members;
        }

        public byte[] getHash() {
            return hash;
        }

        public byte[] getSalt() {
            return salt;
        }

        public int getIterations() {
            return iterations;
        }

        public int getAlgo() {
            return algo;
        }

        public Room toRoom(PeerCordClient client, RoomGetRequestContent request) {
            return new Room(client, request.uuid, name, description, icon, owner, Instant.ofEpochSecond(creation), members, hash, salt, iterations, algo);
        }
    }

    // POST
    public static class RoomPostRequestContent extends ApiRequest {
        private final String name;
        private final byte[] hash;
        private final byte[] salt;
        private final int iterations;
        private final int algo;

        public RoomPostRequestContent(String name, byte[] hash, byte[] salt, int iterations, int algo) {
            this.name = name;
            this.hash = hash;
            this.salt = salt;
            this.iterations = iterations;
            this.algo = algo;
        }

        public String getName() {
            return name;
        }

        public byte[] getHash() {
            return hash;
        }

        public byte[] getSalt() {
            return salt;
        }

        public int getIterations() {
            return iterations;
        }

        public int getAlgo() {
            return algo;
        }
    }

    public static class RoomPostResponseContent extends ApiSuccessResponse {
        private final String uuid;
        private final long creation;

        public RoomPostResponseContent(String uuid, long creation, byte[] hash, byte[] salt, int iterations, int algo) {
            this.uuid = uuid;
            this.creation = creation;
        }

        public Room toRoom(PeerCordClient client, RoomPostRequestContent request) {
            return new Room(client, uuid, request.name, "", "", client.getSelfUserUuid(), Instant.ofEpochSecond(creation), new String[]{client.getSelfUserUuid()}, request.hash, request.salt, request.iterations, request.algo);
        }
    }

    public static class RegisterPostRequestContent extends ApiRequest {
        private String username;
        private String password;
        private String email;

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }

        public String getEmail() {
            return email;
        }

        public RegisterPostRequestContent setUsername(String username) {
            this.username = username;
            return this;
        }

        public RegisterPostRequestContent setPassword(String password) {
            this.password = password;
            return this;
        }

        public RegisterPostRequestContent setEmail(String email) {
            this.email = email;
            return this;
        }
    }

    // /api/v1/room/text_channel/message
    public static class ChannelMessagesGetRequestContent extends ApiRequest {
        private String room_uuid;
        private String channel_uuid;
        private Long timestamp;
        private Integer nanosecond_offset;
        private Boolean before;
        private Integer max_number;

        public ChannelMessagesGetRequestContent() {
        }

        public String getRoom_uuid() {
            return room_uuid;
        }

        public ChannelMessagesGetRequestContent setRoom_uuid(String room_uuid) {
            this.room_uuid = room_uuid;
            return this;
        }

        public String getChannel_uuid() {
            return channel_uuid;
        }

        public ChannelMessagesGetRequestContent setChannel_uuid(String channel_uuid) {
            this.channel_uuid = channel_uuid;
            return this;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public ChannelMessagesGetRequestContent setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Boolean getBefore() {
            return before;
        }

        public ChannelMessagesGetRequestContent setBefore(Boolean before) {
            this.before = before;
            return this;
        }

        public Integer getMax_number() {
            return max_number;
        }

        public ChannelMessagesGetRequestContent setMax_number(Integer max_number) {
            this.max_number = max_number;
            return this;
        }

        public Integer getNanosecond_offset() {
            return nanosecond_offset;
        }

        public ChannelMessagesGetRequestContent setNanosecond_offset(Integer nanosecond_offset) {
            this.nanosecond_offset = nanosecond_offset;
            return this;
        }
    }
    public static class ChannelMessagesGetResponseContent extends ApiSuccessResponse {
        private final ApiMessage[] messages;

        public ChannelMessagesGetResponseContent(ApiMessage[] messages) {
            this.messages = messages;
        }

        public ApiMessage[] getMessages() {
            return messages;
        }
    }
    public record ApiMessage(String uuid, String channel, String room, String author, String content, Integer encryption, Long timestamp, Integer nanosecond_offset) {
        public Message toMessage(PeerCordClient client) {
            return new Message(client, uuid, channel, room, author, Base64.getDecoder().decode(content), encryption, Instant.ofEpochSecond(timestamp, nanosecond_offset));
        }
    }

    public static class MessageSendInChannelRequestContent extends ApiRequest {
        private String room_uuid;
        private String channel_uuid;
        private String encrypted_content;
        private int encryption_type;

        public MessageSendInChannelRequestContent() {
        }

        public String getRoom_uuid() {
            return room_uuid;
        }

        public MessageSendInChannelRequestContent setRoom_uuid(String room_uuid) {
            this.room_uuid = room_uuid;
            return this;
        }

        public String getChannel_uuid() {
            return channel_uuid;
        }

        public MessageSendInChannelRequestContent setChannel_uuid(String channel_uuid) {
            this.channel_uuid = channel_uuid;
            return this;
        }

        public String getEncrypted_content() {
            return encrypted_content;
        }

        public MessageSendInChannelRequestContent setEncrypted_content(String encrypted_content) {
            this.encrypted_content = encrypted_content;
            return this;
        }

        public int getEncryption_type() {
            return encryption_type;
        }

        public MessageSendInChannelRequestContent setEncryption_type(int encryption_type) {
            this.encryption_type = encryption_type;
            return this;
        }
    }
    public static class MessageSendInChannelResponseContent extends ApiSuccessResponse {
        private final String message_uuid;
        private final Long timestamp;
        private final Integer nanosecond_offset;

        public MessageSendInChannelResponseContent(String message_uuid, Long timestamp, Integer nanosecond_offset) {
            this.message_uuid = message_uuid;
            this.timestamp = timestamp;
            this.nanosecond_offset = nanosecond_offset;
        }

        public String getMessage_uuid() {
            return message_uuid;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public Integer getNanosecond_offset() {
            return nanosecond_offset;
        }

        public Message toMessage(PeerCordClient client, MessageSendInChannelRequestContent requestContent) {
            return new Message(
                    client,
                    message_uuid,
                    requestContent.channel_uuid,
                    requestContent.room_uuid,
                    client.getSelfUserUuid(),
                    Base64.getDecoder().decode(requestContent.encrypted_content),
                    requestContent.encryption_type,
                    Instant.ofEpochSecond(timestamp, nanosecond_offset)
            );
        }
    }

}
