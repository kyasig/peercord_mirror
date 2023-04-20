package database;

import database.data.Room;
import database.data.Account;
import database.data.Message;
import database.data.SecuredToken;
import database.data.User;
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
    List<Message> getMessagesInChannelAroundTimestamp(String room_uuid, String channel_uuid, long timestamp, int limit, boolean before) throws ServerException;


    // add

    // login/auth
    boolean addToken(SecuredToken securedToken, String accountUuid) throws ServerException;

    boolean addAccount(Account account) throws ServerException;

    boolean addUser(User user) throws ServerException;

    boolean addRoom(Room room) throws ServerException;

    // to
    boolean addAccountToRoom(String accountUuid, String roomUuid) throws ServerException;

    // messages
    boolean addMessage(Message message) throws ServerException;
}
