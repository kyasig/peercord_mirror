package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Scanner;

import javax.crypto.Cipher;

public class TestOtherClient {
    public static void main(String[] args) throws Exception {
        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordClient peerCordClient = new PeerCordClient(developmentConfig, PeerCordStoredData.getDefault());

        // note: initialization of a channel this way is not recommended
        Channel dummyChannel = new Channel(peerCordClient, "f6e28dff-207f-476c-89cf-25a5429eff71", "f6e28dff-207f-476c-89cf-25a5429eff71", Instant.now());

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

        //todo: fix enum
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String in = scanner.nextLine();
            dummyChannel.sendMessage(encrypt(in), EncryptionType.AES.ordinal()).subscribe(message -> System.out.println("sent " + message.getTimestamp()),
                    throwable -> System.out.println("FUCK"));
        }


    }
    public static byte[] encrypt(String data) throws Exception {
    	peercordEncryption encrypter = new peercordEncryption();
    	encrypter.init("password");
        byte[] dataInBytes = data.getBytes();
        Cipher encryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, encrypter.getKey());
        byte[] encryptedBytes = encryptionCipher.doFinal(dataInBytes);
        return encryptedBytes;
    }
}
