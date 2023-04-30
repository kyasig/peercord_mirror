package database;

import database.data.*;
import exception.ServerException;

import java.util.List;

public interface DatabaseWrapper extends AutoCloseable {

    void init() throws ServerException;
    void close() throws ServerException;

    // get

    // login/auth functions
    Account getAccountCredentialsByEmail(String email) throws ServerException;
    Account getAccountCredentialsByUsername(String username) throws ServerException;
    String getUserUUIDByUsername(String username) throws ServerException;
    Account getAccountTokensByUUID(String uuid) throws ServerException;


    // get full objects
    Account getAccountByUUID(String uuid) throws ServerException;
    User getUserByUsername(String username) throws ServerException;
    User getUserByUUID(String uuid) throws ServerException;
    Room getRoomByUUID(String uuid) throws ServerException;

    // messages
    List<Message> getRecentMessagesInChannel(String room_uuid, String channel_uuid, int limit) throws ServerException;
    List<Message> getMessagesInChannelAroundTimestamp(String room_uuid, String channel_uuid, long timestamp, int nanoseconds, int limit, boolean before) throws ServerException;


    // add

    // login/auth
    boolean addToken(SecuredToken securedToken, String accountUuid) throws ServerException;

    boolean addAccount(Account account) throws ServerException;

    boolean updateEmail(String uuid, String newEmail) throws ServerException;
    boolean updatePassword(String uuid, byte[] hash, byte[] salt, int iterations, int algo) throws ServerException;

    boolean addUser(User user) throws ServerException;

    boolean updateUser(String uuid, String newUsername, String newIcon, String newAbout) throws ServerException;

    boolean addRoom(Room room) throws ServerException;

    // Invites
    boolean createInvite(Invite invite) throws ServerException;
    boolean deleteInvite(String inviteUuid) throws ServerException;
    boolean useInvite(Invite invite, String userUuid) throws ServerException;
    Invite getInvite(String uuid) throws ServerException;
    String[] getInvitesForRoom(String roomUuid) throws ServerException;

    // Frqs
    boolean sendFriendRequest(FriendRequest friendRequest) throws ServerException;
    FriendRequest[] getFriendRequestsToUser(String userUuid) throws ServerException;
    FriendRequest[] getFriendRequestsFromUser(String userUuid) throws ServerException;
    boolean acceptFriendRequest(FriendRequest friendRequest) throws ServerException;
    boolean cancelFriendRequest(FriendRequest friendRequest) throws ServerException;

    // messages
    boolean addMessage(Message message) throws ServerException;
}
