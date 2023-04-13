package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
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

        Channel testChannel = peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
                .flatMap(Room::getChannel)
                .block();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            String in = scanner.nextLine();
            testChannel.sendMessage(encrypt(in), EncryptionType.AES.ordinal()).subscribe(message -> System.out.println("sent " + message.getTimestamp()),
                    throwable->throwable.printStackTrace());
        }


    }
    public static byte[] encrypt(String data) throws Exception {
    	peercordEncryption encrypter = new peercordEncryption();
    	encrypter.init("password");
        byte[] dataInBytes = data.getBytes();
        Cipher encryptionCipher = Cipher.getInstance("AES/GCM/NoPadding");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, encrypter.getKey());
        byte[] cipherText = encryptionCipher.doFinal(dataInBytes);
        
        byte[] encrypted = new byte[12 + cipherText.length];
        System.arraycopy(encryptionCipher.getIV(), 0, encrypted, 0, 12);
        System.arraycopy(cipherText, 0, encrypted, 12, cipherText.length);
        //byte[] encryptedBytes = encryptionCipher.doFinal(dataInBytes);
        return encrypted;
    }
}
