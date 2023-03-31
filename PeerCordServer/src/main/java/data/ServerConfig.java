package data;

import com.google.gson.Gson;

import java.io.*;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class ServerConfig {
    public static final String DEFAULT_CONFIG_PATH = "config.json";

    public static ServerConfig config;

    public static void load() {
        load(DEFAULT_CONFIG_PATH);
    }

    public static void load(String path) {
        File file = new File(path);
        try {
            // attempt to load
            loadFromFile(file);
        } catch (FileNotFoundException e) {
            // if it doesn't exist, make it
            System.out.println("Writing default config to " + file.getAbsolutePath());
            try {
                writeToFile(getDefault(), file);
            } catch (IOException ex) {
                // if it fails for some reason, throw a fit
                System.out.println("Failed to write default configuration (do I have read and write permissions?)");
                throw new RuntimeException("Failed to write configuration", ex);
            }
            // intentionally crash the server to let the admin configure it
            System.out.println("WARNING: Please change the default values before attempting to start the server again!");
            throw new RuntimeException("Default configuration file generated, further setup required", e);
        } catch (IOException e) {
            // if it fails for some reason, throw a fit
            throw new RuntimeException("There was a general failure reading the configuration file", e);
        }
    }

    public static void loadFromFile(File file) throws IOException {
        Gson gson = new Gson();
        try (FileReader in = new FileReader(file)) {
            config = gson.fromJson(in, ServerConfig.class);
        } catch (IOException e) {
            System.out.println("Failed to read config");
            throw e;
        }
    }

    public static void writeToFile(ServerConfig serverConfig, File file) throws IOException {
        Gson gson = new Gson();
        try (FileWriter out = new FileWriter(file)) {
            out.write(prettifyJson(gson.toJson(serverConfig)));
        } catch (IOException e) {
            System.out.println("Failed to write config");
            throw e;
        }
    }

    public static ServerConfig getDefault(){
        // generate a semi-secure pepper
        byte[] pepper = new byte[64];
        try {
            SecureRandom.getInstanceStrong().nextBytes(pepper);
        } catch (NoSuchAlgorithmException n) {
            // tell the admin to not be dumb
            System.out.println("WARNING: Your hardware/software configuration is incapable of creating a sufficient enough secure random number! Please manually generate a 64 byte pepper!!!");
            n.printStackTrace();
            for (int i = 0; i < pepper.length; i++) {
                pepper[i] = (byte) i;
            }
        }
        return new ServerConfig()
                .setAppBaseDirectory("appbase")
                .setStaticDirectory("static")
                .setHostIpAddress("127.0.0.1")
                .setHttpPort(8081)
                .setPepper(pepper)
                .setDatabaseUrl("jdbc:postgresql://127.0.0.1/peercord_db")
                .setDatabaseUser("peercord")
                .setDatabasePassword("ChangeMe!");
    }

    private ServerConfig() {
    }

    private String appBaseDirectory;
    private String staticDirectory;
    private String hostIpAddress;
    private int httpPort;

    private byte[] pepper;

    private String databaseUrl;
    private String databaseUser;
    private String databasePassword;

    public String getAppBaseDirectory() {
        return appBaseDirectory;
    }

    public String getStaticDirectory() {
        return staticDirectory;
    }

    public String getHostIpAddress() {
        return hostIpAddress;
    }

    public int getHttpPort() {
        return httpPort;
    }

    public byte[] getPepper() {
        return pepper;
    }

    public String getDatabaseUrl() {
        return databaseUrl;
    }

    public String getDatabaseUser() {
        return databaseUser;
    }

    public String getDatabasePassword() {
        return databasePassword;
    }

    public ServerConfig setAppBaseDirectory(String appBaseDirectory) {
        this.appBaseDirectory = appBaseDirectory;
        return this;
    }

    public ServerConfig setStaticDirectory(String staticDirectory) {
        this.staticDirectory = staticDirectory;
        return this;
    }

    public ServerConfig setHostIpAddress(String hostIpAddress) {
        this.hostIpAddress = hostIpAddress;
        return this;
    }

    public ServerConfig setHttpPort(int httpPort) {
        this.httpPort = httpPort;
        return this;
    }

    public ServerConfig setPepper(byte[] pepper) {
        this.pepper = pepper;
        return this;
    }

    public ServerConfig setDatabaseUrl(String databaseUrl) {
        this.databaseUrl = databaseUrl;
        return this;
    }

    public ServerConfig setDatabaseUser(String databaseUser) {
        this.databaseUser = databaseUser;
        return this;
    }

    public ServerConfig setDatabasePassword(String databasePassword) {
        this.databasePassword = databasePassword;
        return this;
    }



    public static String prettifyJson(String json) {
        int level = 0;
        boolean quoted = false;
        boolean escaped = false;
        final String indent = "    ";
        final StringBuilder pretty = new StringBuilder();
        for (char character : json.toCharArray()) {
            if (!quoted) {
                switch (character) {
                    case '{':
                    case '[':
                        level++;
                    case ',':
                        pretty.append(character).append("\n")
                                .append(indent.repeat(Math.max(0, level)));
                        break;
                    case '}':
                    case ']':
                        level--;
                        pretty.append("\n")
                                .append(indent.repeat(Math.max(0, level)));
                    default:
                        pretty.append(character);

                }
            } else {
                pretty.append(character);
            }
            switch (character) {
                case '\\':
                    escaped = !escaped;
                    break;
                case '"':
                    quoted = !quoted == !escaped;
                default:
                    escaped = false;
            }
        }
        return pretty.toString();
    }
}
