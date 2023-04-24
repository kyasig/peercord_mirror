package run;

import api.AuthenticationUtil;
import api.AuthenticationVersions;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Account;
import database.data.SecuredToken;
import database.data.User;
import exception.ServerException;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static api.AuthenticationUtil.*;
import static api.AuthenticationVersions.PASSWORD_STORAGE_VERSION_1;
import static data.ServerConfig.config;
import static data.ServerConfig.load;
import static database.PostgresWrapper.connect;

public class Debug {



    public static void formatDatabase(Connection c) throws SQLException {
        System.out.println("FORMATTING DATABASE");

        System.out.println("Opening statement");
        Statement stmt = c.createStatement();

        System.out.println("Dropping Tables");
        stmt.executeUpdate("DROP TABLE IF EXISTS USERS CASCADE;");
        stmt.executeUpdate("DROP TABLE IF EXISTS ACCOUNTS CASCADE;");
        stmt.executeUpdate("DROP TABLE IF EXISTS MESSAGES CASCADE;");
        stmt.executeUpdate("DROP TABLE IF EXISTS ROOMS CASCADE;");


        System.out.println("Dropping Types");
        stmt.executeUpdate("DROP TYPE IF EXISTS TOKEN;");


        System.out.println("Creating Types");
        stmt.executeUpdate("CREATE TYPE token AS (created timestamp, checksum bytea);");


        System.out.println("Creating Tables");
        stmt.executeUpdate(
                "CREATE TABLE USERS " +
                        "(uuid   uuid   UNIQUE   PRIMARY KEY   NOT NULL," +
                        " username   varchar(69)   UNIQUE   NOT NULL, " +
                        " icon   text, " +
                        " about   varchar(4096), " +
                        " timestamp   timestamp)");

        stmt.executeUpdate(
                "CREATE TABLE ACCOUNTS " +
                        "(uuid   uuid   UNIQUE   PRIMARY KEY   NOT NULL   REFERENCES USERS (uuid)," +
                        " email   varchar(100)   UNIQUE   NOT NULL," +
                        " hash   bytea   NOT NULL," +
                        " iterations   int2   NOT NULL," +
                        " salt   bytea   NOT NULL," +
                        " algo   int2   NOT NULL," +
                        " change_password   bool   NOT NULL," +
                        " rooms   uuid[200]   NOT NULL," +
                        " friends   uuid[2000]   NOT NULL," +
                        " tokens   token[100]   NOT NULL)");

        stmt.executeUpdate(
                "CREATE TABLE ROOMS " +
                        "(uuid   uuid   UNIQUE   PRIMARY KEY   NOT NULL," +
                        " name   varchar(32)   NOT NULL," +
                        " description   varchar(4096)   NOT NULL," +
                        " icon   text   NOT NULL," +
                        " owner   uuid   NOT NULL   REFERENCES USERS (uuid)," +
                        " creation   timestamp   NOT NULL," +
                        " hash   bytea   NOT NULL," +
                        " iterations   int2   NOT NULL," +
                        " salt   bytea   NOT NULL," +
                        " algo   int2   NOT NULL," +
                        " members   uuid[]   NOT NULL)");

        stmt.executeUpdate(
                "CREATE TABLE MESSAGES " +
                        "(uuid   uuid   NOT NULL," +
                        " channel   uuid   NOT NULL," +
                        " room   uuid   NOT NULL     REFERENCES ROOMS (uuid)," +
                        " author   uuid   NOT NULL   REFERENCES USERS (uuid)," +
                        " content   bytea   NOT NULL," +
                        " encryption   int2   NOT NULL," +
                        " timestamp   timestamp   NOT NULL," +
                        " UNIQUE (room, uuid)," +
                        " PRIMARY KEY (room, uuid))");

        stmt.executeUpdate(
                "CREATE TABLE INVITES " +
                        "(uuid   uuid   NOT NULL," +
                        " room   uuid   NOT NULL     REFERENCES ROOMS (uuid)," +
                        " creator   uuid   NOT NULL   REFERENCES USERS (uuid)," +
                        " max_join   int2," +
                        " expires   timestamp," +
                        " timestamp   timestamp   NOT NULL)");

        stmt.executeUpdate(
                "CREATE TABLE FRQS " +
                        "(requested_by   uuid   NOT NULL   REFERENCES USERS (uuid)," +
                        " received_by   uuid   NOT NULL   REFERENCES USERS (uuid)," +
                        " accepted   bool   NOT NULL," +
                        " timestamp   timestamp   NOT NULL," +
                        " UNIQUE (requested_by, received_by)," +
                        " PRIMARY KEY (requested_by, received_by))");

        System.out.println("Closing statement");
        stmt.close();
    }

    public static Account getBasicAccountByEmail(Connection c, String emailAddress) throws SQLException {

        PreparedStatement stmt = c.prepareStatement("SELECT uuid, email, hash, iterations, salt, algo, change_password, tokens FROM accounts WHERE email = ? LIMIT 1");
        stmt.setString(1, emailAddress);
        ResultSet resultSet = stmt.executeQuery();

        // emails are unique
        if (resultSet.next()) {
            String uuid = resultSet.getString("uuid");
            String email = resultSet.getString("email");
            byte[] hash = resultSet.getBytes("hash");
            int iterations = resultSet.getInt("iterations");
            byte[] salt = resultSet.getBytes("salt");
            int algo = resultSet.getInt("algo");
            boolean change_password = resultSet.getBoolean("change_password");

            ResultSet tokenSet = resultSet.getArray("tokens").getResultSet();
            List<SecuredToken> securedTokens = new ArrayList<>();
            while (resultSet.next()) {
                securedTokens.add(
                        new SecuredToken(
                                tokenSet.getTimestamp("created").toInstant(),
                                tokenSet.getBytes("checksum")
                        )
                );
            }
            return new Account(uuid, email, hash, iterations, salt, algo, change_password, null, null, securedTokens.toArray(new SecuredToken[0]));
        } else {
            System.out.println("no results");
        }

        return null;
    }

    public static Account getBasicAccountByUsername(Connection c, String uname) throws SQLException {

        User user = getUserByUsername(c, uname);
        if (user == null) return null;

        PreparedStatement stmt = c.prepareStatement("SELECT uuid, email, hash, iterations, salt, algo, change_password, tokens FROM accounts WHERE uuid = ?::uuid LIMIT 1");
        stmt.setString(1, user.uuid());
        ResultSet resultSet = stmt.executeQuery();

        // emails are unique
        if (resultSet.next()) {
            String uuid = resultSet.getString("uuid");
            String email = resultSet.getString("email");
            byte[] hash = resultSet.getBytes("hash");
            int iterations = resultSet.getInt("iterations");
            byte[] salt = resultSet.getBytes("salt");
            int algo = resultSet.getInt("algo");
            boolean change_password = resultSet.getBoolean("change_password");

            ResultSet tokenSet = resultSet.getArray("tokens").getResultSet();
            List<SecuredToken> securedTokens = new ArrayList<>();
            while (resultSet.next()) {
                securedTokens.add(
                        new SecuredToken(
                                tokenSet.getTimestamp("created").toInstant(),
                                tokenSet.getBytes("checksum")
                        )
                );
            }

            return new Account(uuid, email, hash, iterations, salt, algo, change_password, null, null, securedTokens.toArray(new SecuredToken[0]));
        } else {
            System.out.println("no results");
        }

        return null;
    }

    public static User getUserByUsername(Connection c, String uname) throws SQLException {

        PreparedStatement stmt = c.prepareStatement("SELECT * FROM users WHERE username = ? LIMIT 1");
        stmt.setString(1, uname);
        ResultSet resultSet = stmt.executeQuery();

        // usernames are unique
        if (resultSet.next()) {
            String uuid = resultSet.getString("uuid");
            String username = resultSet.getString("username");
            String icon = resultSet.getString("icon");
            String about = resultSet.getString("about");
            Instant timestamp = resultSet.getTimestamp("timestamp").toInstant();

            return new User(uuid, username, icon, about, timestamp);
        } else {
            System.out.println("no results");
        }

        return null;
    }



    public static void formatDatabase() {
        try {
            Connection c = connect();
            c.setAutoCommit(false);

            formatDatabase(c);

            System.out.println("Committing changes");
            c.commit();
            System.out.println("Closing database connection");
            c.close();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void createTestUser(String username, String email, String password) {
        System.out.println("Adding test user");
        try {

            DatabaseWrapper db = DatabaseWrapperFactory.getDatabaseWrapper();

            byte[] salt = AuthenticationUtil.generateSecureSalt(PASSWORD_STORAGE_VERSION_1);
            byte[] passwordHash = hashPassword(password, salt, config.getPepper(), PASSWORD_STORAGE_VERSION_1, 1024);

            User user = new User(
                    UUID.randomUUID().toString(),
                    username,
                    null,
                    "I am a test user used to test shitcord",
                    Instant.now()
            );

            db.addUser(user);

            Account account = new Account(
                    user.uuid(),
                    email,
                    passwordHash,
                    AUTH_V1_PASSWORD_ITERATIONS,
                    salt,
                    AuthenticationVersions.PASSWORD_STORAGE_VERSION_1,
                    false,
                    null, null, null
            );
            db.addAccount(account);


            System.out.println("==========USER CREATED=========\n" +
                    "UUID: " + account.uuid() + "\n" +
                    "EMAIL: " + account.email() + "\n" +
                    "USERNAME: " + user.username() + "\n" +
                    "PASSWORD: " + password + "\n");

        } catch (ServerException e) {
            throw new RuntimeException(e);
        }
    }

    public static void prepareCleanDebuggingEnvironment() {
        formatDatabase();
        createTestUser("testuser", "testuser@iwillskullfuckthomasjefferson.com", "very-s3cure");
    }

    public static void main(String[] args) throws Throwable {
        load();
//        prepareCleanDebuggingEnvironment();
//        createTestUser("billy", "billy@iwillskullfuckthomasjefferson.com", "very-s3cure");
//        createTestUser("bob", "bob@iwillskullfuckthomasjefferson.com", "very-s3cure");
//        createTestUser("joe", "joe@iwillskullfuckthomasjefferson.com", "very-s3cure");
//        createTestUser("joe2", "joe2@iwillskullfuckthomasjefferson.com", "very-s3cure");


        Connection c = connect();
        c.setAutoCommit(false);

        System.out.println("account by email:");
        System.out.println(getBasicAccountByEmail(c, "testuser@iwillskullfuckthomasjefferson.com"));
        System.out.println("user by username:");
        System.out.println(getUserByUsername(c, "testuser"));
        System.out.println("account by username:");
        System.out.println(getBasicAccountByUsername(c, "testuser"));

        System.out.println("Closing database connection");
        c.close();
    }
}
