package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.*;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;


public class TestClient {
    public static void main(String[] args) throws IOException, InterruptedException {

        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault()
                .setAccountUuid("524fd248-6e22-4b29-bd1b-af5e76f12eff")
                .setAuthenticationToken("NTI0ZmQyNDgtNmUyMi00YjI5LWJkMWItYWY1ZTc2ZjEyZWZm.MTY4MTM0OTUxOA==.NjNlOTJmMGUtNGE0MC00MjgwLWFkNTYtNWMxZWYxNGEzYTgw");
        PeerCordClient peerCordClient = new PeerCordClient(developmentConfig, defaultData);
        Calendar.getInstance(TimeZone.getDefault()).get(Calendar.YEAR);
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


        peerCordClient.getUserByUsername("testuser")
                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
                .doOnError(t -> System.out.println("Failed to get the user"))
                .subscribe();
        peerCordClient.getUserByUsername("billy")
                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
                .doOnError(t -> System.out.println("Failed to get the user"))
                .subscribe();
        peerCordClient.getUserByUsername("bob")
                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
                .doOnError(t -> System.out.println("Failed to get the user"))
                .subscribe();
        peerCordClient.getUserByUsername("joe")
                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
                .doOnError(t -> System.out.println("Failed to get the user"))
                .subscribe();

        System.out.println("this message should print out before the above lines are done executing");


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
        Channel testChannel = room.getChannel().blockOptional().orElseThrow();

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


        // getting room's members
        System.out.println("\nPrinting members of " + room.getName());
        room.getMembers().map(User::getUsername)
                .onErrorResume(t -> Mono.fromCallable(() -> "[[[ Failed to fetch user ]]]"))
                .doOnNext(System.out::println)
                .blockLast();


        // room creation:
//        try {
//            Room room = peerCordClient.createRoom("Testing 123", "password")
//                    .doOnSuccess(room1 -> System.out.println("created room with uuid " + room1.getUuid()))
//                    .doOnError(t -> System.out.println("Problem creating room: " + t.getMessage()))
//                    .block();
//        } catch (Exception e) {
//            System.out.println("Unexpected failure: " + e.getMessage());
//            throw new RuntimeException(e);
//        }

        /*
        // fetching a room: (I will make "get all joined rooms" and "get room members" endpoints or something soon)
        peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
                .doOnSuccess(
                        room1 -> {
                            System.out.println("Successfully fetched room " + room1.getName() + ": " + room1.getDescription());
                            String ownerName = room1.getOwner()
                                    .map(User::getUsername)
                                    .onErrorReturn("(unable to fetch user)")
                                    .block();
                            System.out.println("it is owned by " + ownerName);
                        }
                )
                .doOnError(
                        t -> System.out.println("Unable to find room: " + t.getMessage())
                )
                .block();


        // test room: d003332a-a89c-4d94-a8a1-045113c8b297
        Room testroom = peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297").block();
        Channel testChannel = testroom.getChannel().block();
        // note: it's recommended to not use ".block" for this, especially in the GUI. Doing so may lock up the whole program while waiting for something insignificant in the background.
        // instead use "subscribe" and add "doOnSuccess" and/or "doOnError" statements, as it will not have to wait for the result before continuing execution
        // for an example, look at how users are fetched above.


        // you can also just jump straight to the channel using flatmap like so:
        testChannel = peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
                .flatMap(Room::getChannel)
                .block();

        // you can even output and discard information like this:

        testChannel = peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
                // room
                .doOnSuccess(room -> {
                    System.out.println("Room: " + room.getName());

                    // get the owner
                    String ownerName = room.getOwner().map(User::getUsername).blockOptional().orElse("Unable to fetch user");
                    System.out.println("owned by: " + ownerName);
                })
                .doOnError(
                        throwable -> System.out.println("Failed to get room: " + throwable.getMessage()))
                // channel
                .flatMap(Room::getChannel)
                .doOnSuccess(
                        channel -> System.out.println("Got the room's channel: " + channel.getUuid()))
                .doOnError(
                        throwable -> System.out.println("Failed to get the room's channel: " + throwable.getMessage()))
                .blockOptional()
                .orElseThrow();
*/



//        System.out.println("Messages before timestamp:");
//        dummyChannel.getMessagesAroundTimestamp(20, Instant.ofEpochSecond(1677618351L), true)
//                .flatMap(message ->
//                        message.getAuthorAsUser()
//                                .flatMap(user -> {
//                                    System.out.println(message.getTimestamp() + " " + user.getUsername() + ": " + new String(message.getContent()));
//                                    return Mono.empty();
//                                })
//                                .onErrorContinue((throwable, o) -> System.out.println(o + "Failed to get user: " + throwable.getMessage())))
//                .doOnError(throwable ->
//                        System.out.println("Failed to get messages: " + throwable.getMessage()))
//                .blockLast();
//
//        System.out.println("Messages after timestamp:");
//        dummyChannel.getMessagesAroundTimestamp(20, Instant.ofEpochSecond(1677618351L), false)
//                .flatMap(message ->
//                        message.getAuthorAsUser()
//                                .flatMap(user -> {
//                                    System.out.println(message.getTimestamp() + " " + user.getUsername() + ": " + new String(message.getContent()));
//                                    return Mono.empty();
//                                })
//                                .onErrorContinue((throwable, o) -> System.out.println(o + "Failed to get user: " + throwable.getMessage())))
//                .doOnError(throwable ->
//                        System.out.println("Failed to get messages: " + throwable.getMessage()))
//                .blockLast();


        System.out.println("Getting latest messages:");
        peercordEncryption encrypter = new peercordEncryption();
        testChannel.getLatestMessages(20)
                .flatMap(message ->
                        message.getAuthorAsUser()
                                .flatMap(user -> {
                                    String messageContent;

                                    if (message.getEncryption() == EncryptionType.AES.ordinal()) {
                                        try {
                                            messageContent = encrypter.decrypt(message.getContent(), message.getAuthor());
                                        } catch (Exception e) {
                                            messageContent = "[[[ Failed to decrypt - " + e.getMessage() + " ]]]";
                                        }
                                    } else if (message.getEncryption() == EncryptionType.NO_ENCRYPTION.ordinal()) {
                                        messageContent = new String(message.getContent(), StandardCharsets.UTF_8);
                                    } else {
                                        messageContent = "[[[ Failed to decrypt - message uses unsupported encryption type, you may need to update your client ]]]";
                                    }

                                    System.out.println(message.getTimestamp() + " " + user.getUsername() + ": " + messageContent);
                                    return Mono.empty();
                                })
                                .onErrorContinue((throwable, o) -> System.out.println(o + "Failed to get user: " + throwable.getMessage())))
                .doOnError(throwable ->
                        System.out.println("Failed to get messages: " + throwable.getMessage()))
                .blockLast();

        System.out.println("Checking for new messages:");
        AtomicReference<Message> latestMessage = new AtomicReference<>(testChannel.getLatestMessages(1).blockLast());
        System.out.println(latestMessage.get());


        // check for first message, since there can be no latest message without an initial message
        // WARNING: this implementation will display messages out of order, and you may need to re-order them
        // the current GUI implementation is single threaded and doesn't need to do this (I think)
        while (latestMessage.get() == null) {
            testChannel.getMessagesAroundTimestamp(20, testChannel.getTimestamp(), false)
                    .doOnNext(
                            msg -> {
                                latestMessage.set(msg);

                                msg.getAuthorAsUser().subscribe(
                                        user -> {
                                            String messageContent;

                                            if (msg.getEncryption() == EncryptionType.AES.ordinal()) {
                                                try {
                                                    messageContent = encrypter.decrypt(msg.getContent(), msg.getAuthor());
                                                } catch (Exception e) {
                                                    messageContent = "[[[ Failed to decrypt - " + e.getMessage() + " ]]]";
                                                }
                                            } else if (msg.getEncryption() == EncryptionType.NO_ENCRYPTION.ordinal()) {
                                                messageContent = new String(msg.getContent(), StandardCharsets.UTF_8);
                                            } else {
                                                messageContent = "[[[ Failed to decrypt - message uses unsupported encryption type, you may need to update your client ]]]";
                                            }

                                            System.out.println(msg.getTimestamp() + " " + user.getUsername() + ": " + messageContent);
                                        },
                                        throwable -> System.out.println(msg.getTimestamp() + " (unable to fetch user): " + new String(msg.getContent()))
                                );
                            })
                    .doOnError(throwable -> System.out.println("failed to load messages"))
                    .then(Mono.delay(Duration.ofMillis(1000)))
                    .block();
        }

        // check for messages after the latest known message.
        // this shows the utility of the "getMessagesAfterThisOne" function
        while (true) {
            latestMessage.get().getMessagesAfterThisOne(20)
                    .doOnNext(
                            msg -> {
                                if (msg.getUuid().equals(latestMessage.get().getUuid())) return;
                                latestMessage.set(msg);

                                msg.getAuthorAsUser().subscribe(
                                        user -> {
                                            String messageContent;

                                            if (msg.getEncryption() == EncryptionType.AES.ordinal()) {
                                                try {
                                                    messageContent = encrypter.decrypt(msg.getContent(), msg.getAuthor());
                                                } catch (Exception e) {
                                                    messageContent = "[[[ Failed to decrypt - " + e.getMessage() + " ]]]";
                                                }
                                            } else if (msg.getEncryption() == EncryptionType.NO_ENCRYPTION.ordinal()) {
                                                messageContent = new String(msg.getContent(), StandardCharsets.UTF_8);
                                            } else {
                                                messageContent = "[[[ Failed to decrypt - message uses unsupported encryption type, you may need to update your client ]]]";
                                            }

                                            System.out.println(msg.getTimestamp() + " " + user.getUsername() + ": " + messageContent);
                                        },
                                        throwable -> System.out.println(msg.getTimestamp() + " (unable to fetch user): " + new String(msg.getContent()))
                                );
                            })
                    .doOnError(throwable -> System.out.println("failed to load messages"))
                    .then(Mono.delay(Duration.ofMillis(1000)))
                    .block();
        }


    }
    /*public static String decrypt(byte[] data) throws Exception{
        peercordEncryption encrypter = new peercordEncryption();
        encrypter.init("password");
        encrypter.setCipher();
        byte[] ivHeader = Arrays.copyOfRange(data, 0, 12);
        byte[] dataReal = Arrays.copyOfRange(data, 12, data.length);
        Cipher decryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(encrypter.getLength(), ivHeader);
        decryptionCipher.init(Cipher.DECRYPT_MODE, encrypter.getKey(), spec);
        byte[] decryptedBytes = decryptionCipher.doFinal(dataReal);
        return new String(decryptedBytes);
    }*/
}
