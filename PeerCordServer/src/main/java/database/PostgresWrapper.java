package database;

import com.google.gson.Gson;
import data.GlobalConstants;
import database.data.*;
import exception.ServerException;

import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static data.ServerConfig.config;


public class PostgresWrapper implements DatabaseWrapper, AutoCloseable {


    private static PostgresWrapper postgresWrapper;
    static {postgresWrapper = null;}

    public static PostgresWrapper getInstance() throws ServerException {
        try {
            if (postgresWrapper == null || postgresWrapper.getDatabaseConnection() == null || postgresWrapper.getDatabaseConnection().isClosed()){
                postgresWrapper = new PostgresWrapper();
                postgresWrapper.init();
            }
            return postgresWrapper;
        } catch (SQLException e) {
            throw new ServerException("Failed to check database connection status", e);
        }
    }

    private Connection dbCon;

    public PostgresWrapper() {
        dbCon = null;
    }

    @Override
    public void init() throws ServerException {
        try {
            dbCon = connect();
        } catch (SQLException e) {
            throw new ServerException("Failed to contact database", e);
        }
    }

    public static Connection connect() throws SQLException {
        System.out.println("Opening database connection");
        return DriverManager.getConnection(config.getDatabaseUrl(), config.getDatabaseUser(), config.getDatabasePassword());
    }

    @Override
    public void close() throws ServerException {
        try {
            System.out.println("Closing database connection");
            dbCon.close();
        } catch (SQLException e) {
            throw new ServerException("Failed to close database connection", e);
        }
    }

    public Account packageAccountCredentials(ResultSet resultSet) throws SQLException {
        String uuid = resultSet.getString("uuid");
        String email = resultSet.getString("email");
        byte[] hash = resultSet.getBytes("hash");
        int iterations = resultSet.getInt("iterations");
        byte[] salt = resultSet.getBytes("salt");
        int algo = resultSet.getInt("algo");
        boolean change_password = resultSet.getBoolean("change_password");

        return new Account(uuid, email, hash, iterations, salt, algo, change_password, null, null, null);
    }

    @Override
    public Account getAccountCredentialsByEmail(String email) throws ServerException {

        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT uuid, email, hash, iterations, salt, algo, change_password FROM accounts WHERE email = ? LIMIT 1");
            stmt.setString(1, email);
            ResultSet resultSet = stmt.executeQuery();

            // emails are unique
            if (resultSet.next()) {
                return packageAccountCredentials(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public Account getAccountCredentialsByUsername(String username) throws ServerException {
        try {
            String uuid = getUserUUIDByUsername(username);
            if (uuid == null) return null;

            PreparedStatement stmt = dbCon.prepareStatement("SELECT uuid, email, hash, iterations, salt, algo, change_password FROM accounts WHERE uuid = ?::uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            // usernames are unique
            if (resultSet.next()) {
                return packageAccountCredentials(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public String getUserUUIDByUsername(String username) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT uuid FROM users WHERE username = ? LIMIT 1");
            stmt.setString(1, username);
            ResultSet resultSet = stmt.executeQuery();

            // emails are unique
            if (resultSet.next()) {
                return resultSet.getString("uuid");
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    private User parseFullUserFromResult(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getString("uuid"),
                resultSet.getString("username"),
                resultSet.getString("icon"),
                resultSet.getString("about"),
                resultSet.getTimestamp("timestamp").toInstant()
                );
    }

    @Override
    public User getUserByUsername(String username) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM users WHERE username = ? LIMIT 1");
            stmt.setString(1, username);
            ResultSet resultSet = stmt.executeQuery();

            // usernames are unique
            if (resultSet.next()) {
                return parseFullUserFromResult(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public User getUserByUUID(String uuid) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM users WHERE uuid = ?::uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            // usernames are unique
            if (resultSet.next()) {
                return parseFullUserFromResult(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }



    private Room parseFullRoomFromResult(ResultSet resultSet) throws SQLException {


        byte[] hash = resultSet.getBytes("hash");
        int iterations = resultSet.getInt("iterations");
        byte[] salt = resultSet.getBytes("salt");
        int algo = resultSet.getInt("algo");

        return new Room(
                resultSet.getString("uuid"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getString("icon"),
                resultSet.getString("owner"),
                resultSet.getTimestamp("creation").toInstant(),
                null,
                Arrays.stream((UUID[]) resultSet.getArray("members").getArray())
                        .map(UUID::toString)
                        .toList()
                        .toArray(new String[0]),
                hash,
                iterations,
                salt,
                algo
        );
    }

    @Override
    public Room getRoomByUUID(String uuid) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM rooms WHERE uuid = ?::uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            // room uuids are unique
            if (resultSet.next()) {
                return parseFullRoomFromResult(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    private Message parseFullMessageFromResult(ResultSet resultSet) throws SQLException {
        return new Message(
                resultSet.getString("uuid"),
                resultSet.getString("channel"),
                resultSet.getString("room"),
                resultSet.getString("author"),
                resultSet.getBytes("content"),
                resultSet.getInt("encryption"),
                resultSet.getTimestamp("timestamp").toInstant()
        );
    }

    private List<Message> parseAllFullMessagesFromResult(ResultSet resultSet) throws SQLException {
        List<Message> messages = new ArrayList<>();
        while (resultSet.next()) messages.add(parseFullMessageFromResult(resultSet));
        return messages;
    }

    @Override
    public List<Message> getRecentMessagesInChannel(String room_uuid, String channel_uuid, int limit) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM messages WHERE room = ?::uuid AND channel = ?::uuid ORDER BY timestamp DESC LIMIT ?;");
            stmt.setString(1, room_uuid);
            stmt.setString(2, channel_uuid);
            stmt.setInt(3, limit);

            ResultSet resultSet = stmt.executeQuery();
            List<Message> messages = parseAllFullMessagesFromResult(resultSet);
            Collections.reverse(messages);
            return messages;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public List<Message> getMessagesInChannelAroundTimestamp(String room_uuid, String channel_uuid, long timestamp, int nanoseconds, int limit, boolean before) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM messages WHERE room = ?::uuid AND channel = ?::uuid AND timestamp " + (before ? "<=" : ">") + " ? ORDER BY timestamp ASC LIMIT ?;");
            stmt.setString(1, room_uuid);
            stmt.setString(2, channel_uuid);
            stmt.setTimestamp(3, Timestamp.from(Instant.ofEpochSecond(timestamp, nanoseconds)));
            stmt.setInt(4, limit);

            ResultSet resultSet = stmt.executeQuery();
            return parseAllFullMessagesFromResult(resultSet);
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean addToken(SecuredToken securedToken, String accountUuid) throws ServerException {

        // UPDATE accounts INSERT tokens = ARRAY[row(now(), '\xDEADBEEF')::token] WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07';
        // UPDATE accounts SET tokens[2] = row(now(), '\xDEADBEEF')::token WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07';
        // UPDATE accounts SET tokens[array_length(tokens, 1) + 1] = row(now(), '\xDEADBEEEEEEF')::token WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07';
        // UPDATE accounts SET tokens = array_append(tokens, row(now(), '\xDEEAADBEEEEF')::token) WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07'; UPDATE accounts SET tokens = array_remove(tokens, tokens[1]) WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07' AND array_length(tokens, 1) > 100;

        try {
            PreparedStatement stmt = dbCon.prepareStatement("UPDATE accounts SET tokens = array_append(tokens, row(?, ?)::token) WHERE uuid = ?::uuid; " +
                    "UPDATE accounts SET tokens = array_remove(tokens, tokens[1]) WHERE uuid = ?::uuid AND array_length(tokens, 1) > ?;");
            stmt.setTimestamp(1, Timestamp.from(securedToken.created()));
            stmt.setBytes(2, securedToken.checksum());
            stmt.setString(3, accountUuid);
            stmt.setString(4, accountUuid);
            stmt.setInt(5, GlobalConstants.MAX_TOKENS_TO_ACCOUNT);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean addAccount(Account account) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("INSERT INTO ACCOUNTS (uuid, email, hash, iterations, salt, algo, change_password, rooms, friends, tokens)" +
                    "VALUES (?::uuid, ?, ?, ?, ?, ?, FALSE, array[]::uuid[], array[]::uuid[], array[]::token[])");
            stmt.setString(1, account.uuid());
            stmt.setString(2, account.email());
            stmt.setBytes(3, account.hash());
            stmt.setInt(4, account.iterations());
            stmt.setBytes(5, account.salt());
            stmt.setInt(6, account.algo());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean updateEmail(String uuid, String newEmail) throws ServerException {
        try {

            PreparedStatement stmt = dbCon.prepareStatement("UPDATE accounts SET email = ? WHERE uuid = ?::uuid;");
            stmt.setString(1, newEmail);
            stmt.setString(2, uuid);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean updatePassword(String uuid, byte[] hash, byte[] salt, int iterations, int algo) throws ServerException {

        try {

            PreparedStatement stmt = dbCon.prepareStatement("UPDATE accounts SET hash = ? WHERE uuid = ?::uuid;" +
                    "UPDATE accounts SET salt = ? WHERE uuid = ?::uuid;" +
                    "UPDATE accounts SET iterations = ? WHERE uuid = ?::uuid;" +
                    "UPDATE accounts SET algo = ? WHERE uuid = ?::uuid;");
            stmt.setBytes(1, hash);
            stmt.setString(2, uuid);
            stmt.setBytes(3, salt);
            stmt.setString(4, uuid);
            stmt.setInt(5, iterations);
            stmt.setString(6, uuid);
            stmt.setInt(7, algo);
            stmt.setString(8, uuid);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean addUser(User user) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("INSERT INTO users (uuid, username, icon, about, timestamp)" +
                    "VALUES (?::uuid, ?, ?, ?, ?)");
            stmt.setString(1, user.uuid());
            stmt.setString(2, user.username());
            stmt.setString(3, user.icon());
            stmt.setString(4, user.about());
            stmt.setTimestamp(5, Timestamp.from(user.timestamp()));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean updateUser(String uuid, String newUsername, String newIcon, String newAbout) throws ServerException {
        boolean setUname = newUsername != null;
        boolean setAbout = newAbout != null;
        boolean setIcon = newIcon != null;
        try {
            String statement = "";
            if (setUname) {
                statement += "UPDATE users SET username = ? WHERE uuid = ?::uuid;";
            }
            if (setAbout) {
                statement += "UPDATE users SET about = ? WHERE uuid = ?::uuid;";
            }
            if (setIcon) {
                statement += "UPDATE users SET icon = ? WHERE uuid = ?::uuid;";
            }

            PreparedStatement stmt = dbCon.prepareStatement(statement);
            int index = 0;

            if (setUname) {
                stmt.setString(++index, newUsername);
                stmt.setString(++index, uuid);
            }
            if (setAbout) {
                stmt.setString(++index, newAbout);
                stmt.setString(++index, uuid);
            }
            if (setIcon) {
                stmt.setString(++index, newIcon);
                stmt.setString(++index, uuid);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean addRoom(Room room) throws ServerException {
        try {
            // todo: enforce room limit
            PreparedStatement stmt = dbCon.prepareStatement("INSERT INTO rooms (uuid, name, description, icon, owner, creation, members, hash, iterations, salt, algo)" +
                    "VALUES (?::uuid, ?, ?, ?, ?::uuid, ?, array_append('{}', ?::uuid), ?, ?, ?, ?);" +
                    "UPDATE accounts SET rooms = array_append(rooms, ?::uuid) WHERE uuid = ?::uuid;");
            stmt.setString(1, room.uuid());
            stmt.setString(2, room.name());
            stmt.setString(3, room.description());
            stmt.setString(4, room.icon());
            stmt.setString(5, room.owner());
            stmt.setTimestamp(6, Timestamp.from(room.creation()));
            stmt.setString(7, room.owner());
            stmt.setBytes(8, room.hash());
            stmt.setInt(9, room.iterations());
            stmt.setBytes(10, room.salt());
            stmt.setInt(11, room.algo());
            stmt.setString(12, room.uuid());
            stmt.setString(13, room.owner());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean createInvite(Invite invite) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("INSERT INTO invites (uuid, room, creator, max_join, expires, timestamp)" +
                    "VALUES (?::uuid, ?::uuid, ?::uuid, ?, ?, ?);");
            stmt.setString(1, invite.uuid());
            stmt.setString(2, invite.room());
            stmt.setString(3, invite.creator());
            if (invite.max_join() == null) {
                stmt.setNull(4, Types.INTEGER);
            } else {
                stmt.setInt(4, invite.max_join());
            }
            if (invite.expires() == null) {
                stmt.setNull(5, Types.TIMESTAMP);
            } else {
                stmt.setTimestamp(5, Timestamp.from(invite.expires()));
            }
            stmt.setTimestamp(6, Timestamp.from(invite.timestamp()));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean deleteInvite(String inviteUuid) throws ServerException {
        // todo
        return false;
    }

    @Override
    public boolean useInvite(Invite invite, String userUuid) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("UPDATE accounts SET rooms = array_append(rooms, ?::uuid) WHERE uuid = ?::uuid and ?::uuid <> all (rooms);" +
                    "UPDATE rooms SET members = array_append(members, ?::uuid) WHERE uuid = ?::uuid;" +
                    "UPDATE invites SET max_join = max_join - 1 WHERE uuid = ?::uuid and max_join != NULL;"); // todo: check invalid invite
            stmt.setString(1, invite.room());
            stmt.setString(2, userUuid);
            stmt.setString(3, invite.room());
            stmt.setString(4, userUuid);
            stmt.setString(5, invite.room());
            stmt.setString(6, invite.uuid());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    public Invite parseInviteFromResult(ResultSet resultSet) throws SQLException {

        // WHY IS THIS NOT DEFAULT BEHAVIOR WTF
        Integer max_join = resultSet.getInt("max_join");
        if (resultSet.wasNull()) max_join = null;

        return new Invite(
                resultSet.getString("uuid"),
                resultSet.getString("room"),
                resultSet.getString("creator"),
                max_join,
                resultSet.getTimestamp("expires") == null ? null : resultSet.getTimestamp("expires").toInstant(),
                resultSet.getTimestamp("timestamp").toInstant()
        );
    }

    @Override
    public Invite getInvite(String uuid) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM invites WHERE uuid = ?::uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                return parseInviteFromResult(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public String[] getInvitesForRoom(String roomUuid) throws ServerException {
        try {
            List<String> uuids = new ArrayList<>();

            PreparedStatement stmt = dbCon.prepareStatement("SELECT uuid FROM invites WHERE room = ?::uuid");
            stmt.setString(1, roomUuid);
            ResultSet resultSet = stmt.executeQuery();

            while (resultSet.next()) {
                uuids.add(resultSet.getString("uuid"));
            }
            return uuids.toArray(new String[0]);

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    @Override
    public boolean sendFriendRequest(FriendRequest friendRequest) throws ServerException {
        // todo
        return false;
    }

    @Override
    public FriendRequest[] getFriendRequestsToUser(String userUuid) throws ServerException {
        // todo
        return new FriendRequest[0];
    }

    @Override
    public FriendRequest[] getFriendRequestsFromUser(String userUuid) throws ServerException {
        // todo
        return new FriendRequest[0];
    }

    @Override
    public boolean acceptFriendRequest(FriendRequest friendRequest) throws ServerException {
        // todo
        return false;
    }

    @Override
    public boolean cancelFriendRequest(FriendRequest friendRequest) throws ServerException {
        // todo
        return false;
    }

    @Override
    public boolean addMessage(Message message) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("INSERT INTO MESSAGES (uuid, channel, room, author, content, encryption, timestamp) VALUES " +
                    "(?::uuid, ?::uuid, ?::uuid, ?::uuid, ?, ?, ?);");
            stmt.setString(1, message.uuid());
            stmt.setString(2, message.channel());
            stmt.setString(3, message.room());
            stmt.setString(4, message.author());
            stmt.setBytes(5, message.content());
            stmt.setInt(6, message.encryption());
            stmt.setTimestamp(7, Timestamp.from(message.timestamp()));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ServerException(e);
        }

    }

    public record SqlToken(String created, String checksum) {
    }
    private SecuredToken[] packageSecuredTokens(String tokenJson) throws SQLException {
        // todo: the levels of jank in this method are too damn high
        Gson gson = new Gson();
        SqlToken[] sqlTokens = gson.fromJson(tokenJson, SqlToken[][].class)[0];


        List<SecuredToken> securedTokens = new ArrayList<>();
        for (SqlToken token : sqlTokens) {
            securedTokens.add(
                    new SecuredToken(
                            Timestamp.valueOf(token.created().replace("T", " ")).toInstant(),
                            HexFormat.of().parseHex(token.checksum().substring(2))
                    )
            );
        }
        return securedTokens.toArray(SecuredToken[]::new);

    }

    @Override
    public Account getAccountTokensByUUID(String uuid) throws ServerException {
        // SELECT uuid, hash, json_agg(tokens)  FROM accounts WHERE uuid = 'e2e2c7e6-62fe-498c-bca0-318944a45e07' GROUP BY uuid LIMIT 1;
        try {
            // todo: ensure that token list properly rotates at max capacity
            PreparedStatement stmt = dbCon.prepareStatement("SELECT uuid, hash, json_agg(tokens) FROM accounts WHERE uuid = ?::uuid GROUP BY uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            // uuids are unique
            if (resultSet.next()) {
                return new Account(
                        resultSet.getString("uuid"),
                        null,
                        resultSet.getBytes("hash"),
                        0,
                        null,
                        0,
                        false,
                        null,
                        null,
                        packageSecuredTokens(resultSet.getString("json_agg"))
                        );
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    private Account parseFullAccountFromResult(ResultSet resultSet) throws SQLException {
        return new Account(
                resultSet.getString("uuid"),
                resultSet.getString("email"),
                resultSet.getBytes("hash"),
                resultSet.getInt("iterations"),
                resultSet.getBytes("salt"),
                resultSet.getInt("algo"),
                resultSet.getBoolean("change_password"),
                Arrays.stream((UUID[]) resultSet.getArray("rooms").getArray())
                        .map(UUID::toString)
                        .toList()
                        .toArray(new String[0]),
                Arrays.stream((UUID[]) resultSet.getArray("friends").getArray())
                        .map(UUID::toString)
                        .toList()
                        .toArray(new String[0]),
                null
                );
        // todo: ignoring tokens for now because storing them in a custom data type was a mistake
    }

    @Override
    public Account getAccountByUUID(String uuid) throws ServerException {
        try {
            PreparedStatement stmt = dbCon.prepareStatement("SELECT * FROM accounts WHERE uuid = ?::uuid LIMIT 1");
            stmt.setString(1, uuid);
            ResultSet resultSet = stmt.executeQuery();

            // emails are unique
            if (resultSet.next()) {
                return parseFullAccountFromResult(resultSet);
            }
            return null;

        } catch (SQLException e) {
            throw new ServerException(e);
        }
    }

    public Connection getDatabaseConnection() {
        return dbCon;
    }
}
