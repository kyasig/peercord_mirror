package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Account;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import javax.crypto.Cipher;

public class TestOtherClient {
    public static void main(String[] args) throws Exception {
        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordClient peerCordClient = new PeerCordClient(developmentConfig, PeerCordStoredData.getDefault());

        System.out.println("checking logged in status");
        boolean loggedIn = peerCordClient.isLoggedIn()
                .blockOptional()
                .orElseThrow()
                .orElseThrow(() -> new ConnectException("Unable to contact server"));



        if (!loggedIn) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("You are not logged in\n\n");
            System.out.println("<===== Login =====>");

            System.out.print("username/email: ");
            String user = scanner.nextLine();
            System.out.print("password: ");
            String pass = scanner.nextLine();

            peerCordClient.login(user, pass)
                    .doOnSuccess(r -> {
                        System.out.println("Successfully logged in! Account uuid is: " + r.getAccount_uuid());
                        System.out.println(r.getSession_token());
                    })
                    .doOnError(t -> {
                        if (t instanceof ApiException e) {
                            System.out.println("Failed to log in: " + e.getMessage());
                            return;
                        }
                        System.out.println("Unexpected failure while logging in (check your Internet connection)");
                    })
                    .block();


        }

        Account account = peerCordClient.getSelfAsAccount()
                .doOnSuccess(
                        acc -> {
                            System.out.println("account info: ");
                            System.out.println(acc.getUuid());
                            System.out.println(acc.getEmail());
                            System.out.println(acc.getAsUser().map(User::getUsername).block());
                            System.out.println(Arrays.toString(acc.getRoomUUIDs()));
                            System.out.println(Arrays.toString(acc.getFriendUUIDs()));
                            System.out.println();
                        }).blockOptional().orElseThrow();

        System.out.println("iterating rooms");
        List<Room> rooms = account.getRooms()
                .collectList().blockOptional().orElseThrow();

        System.out.println("Rooms:\n");

        for (int i = 0; i < rooms.size(); i++) {
            System.out.println(i + ". room: " + rooms.get(i).getName() + " - owned by " + rooms.get(i).getOwner().map(User::getUsername).block());
        }
        System.out.println("Pick a room by number");
        Scanner scanner = new Scanner(System.in);
        String roomNo = scanner.nextLine();

        Room room = rooms.get(Integer.parseInt(roomNo));
        System.out.println("selected " + room.getName());


        try {
            if (room.getStoredPassword().isEmpty() || room.checkPassword(room.getStoredPassword().get())) {
                System.out.println("Room password is either incorrect or not yet known, please enter the password to be able to send and receive messages in it.");

                boolean isValid;
                String passAttempt;
                do {
                    passAttempt = scanner.nextLine();
                    isValid = room.checkPassword(passAttempt);
                    if (!isValid) {
                        System.out.println("Password is incorrect");
                    }
                } while (!isValid);

                System.out.println("Password is valid!");
                peerCordClient.getData().getRoomUuidToPasswordMap().put(room.getUuid(), passAttempt);
            }
        } catch (Exception e) {
            System.out.println("Failed to hash password: " + e.getMessage());
            throw new RuntimeException(e);
        }

        Channel testChannel = room.getChannel().blockOptional().orElseThrow();

//        Channel testChannel = peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
//                .flatMap(Room::getChannel)
//                .block();

        peercordEncryption encrypter = new peercordEncryption();
        while (true) {
            String in = scanner.nextLine();
            testChannel.sendMessage(encrypter.encrypt(in, peerCordClient.getSelfUserUuid()), EncryptionType.AES.ordinal()).subscribe(message -> System.out.println("sent " + message.getTimestamp()),
                    throwable->throwable.printStackTrace());
        }


    }

    
    
}
