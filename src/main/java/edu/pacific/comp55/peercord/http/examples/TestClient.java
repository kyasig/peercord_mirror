package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Message;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Calendar;
import java.util.Scanner;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;


public class TestClient {
    public static void main(String[] args) throws IOException, InterruptedException {

        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault()
                .setAccountUuid("15209140-1961-4dcd-8b7f-5b7d7e41c675")
                .setAuthenticationToken("MTUyMDkxNDAtMTk2MS00ZGNkLThiN2YtNWI3ZDdlNDFjNjc1.MTY3Nzg5MTAwNA==.MDhmNDEwZDUtZjc0OS00NmVjLTliZDItODUyMzE0MmZjNjQw");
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


        // room creation:
//        Room room = peerCordClient.createRoom("Testing 123")
//                .doOnSuccess(room1 -> System.out.println("created room with uuid " + room1.getUuid()))
//                .doOnError(t -> System.out.println("Problem creating room: " + t.getMessage()))
//                .block();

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


        // note: initialization of a channel this way is not correct
        Channel dummyChannel = new Channel(peerCordClient, "f6e28dff-207f-476c-89cf-25a5429eff71", "d003332a-a89c-4d94-a8a1-045113c8b297", Instant.now());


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
        dummyChannel.getLatestMessages(20)
                .flatMap(message ->
                        message.getAuthorAsUser()
                                .flatMap(user -> {
                                    //System.out.println(message.getTimestamp() + " " + user.getUsername() + ": " + new String(message.getContent()));
                                	System.out.println("content: " + new String(message.getContent(), StandardCharsets.UTF_8));
                                	/*try {
										System.out.println("decrypted message: " + decrypt(message.getContent()));
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}*/
                                    return Mono.empty();
                                })
                                .onErrorContinue((throwable, o) -> System.out.println(o + "Failed to get user: " + throwable.getMessage())))
                .doOnError(throwable ->
                        System.out.println("Failed to get messages: " + throwable.getMessage()))
                .blockLast();

        System.out.println("Checking for new messages:");
        AtomicReference<Message> latestMessage = new AtomicReference<>(dummyChannel.getLatestMessages(1).blockLast());
        System.out.println(latestMessage.get());
        while (true) {
            latestMessage.get().getMessagesAfterThisOne(20)
                    .doOnNext(
                            msg -> {
                                if (msg.getUuid().equals(latestMessage.get().getUuid())) return;
                                latestMessage.set(msg);

                                msg.getAuthorAsUser().subscribe(
                                        user -> System.out.println(msg.getTimestamp() + " " + user.getUsername() + ": " + new String(msg.getContent())),
                                        throwable -> System.out.println(msg.getTimestamp() + " (unable to fetch user): " + new String(msg.getContent()))
                                );
                            })
                    .doOnError(throwable -> System.out.println("failed to load messages"))
                    .then(Mono.delay(Duration.ofMillis(1000)))
                    .block();
        }


    }
    public static String decrypt(byte[] data) throws Exception{
    	peercordEncryption encrypter = new peercordEncryption();
    	encrypter.init("password");
        Cipher cipher = encrypter.getCipher();
        cipher.init(Cipher.ENCRYPT_MODE, encrypter.getKey());
        Cipher decryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(encrypter.getLength(), encrypter.getCipher().getIV());
        decryptionCipher.init(Cipher.DECRYPT_MODE, encrypter.getKey(), spec);
        byte[] decryptedBytes = decryptionCipher.doFinal(data);
        return new String(decryptedBytes);    	
    }
}
