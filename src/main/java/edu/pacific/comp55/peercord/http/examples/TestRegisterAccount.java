package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import edu.pacific.comp55.pwned.PwnedPasswordDetector;

import java.net.ConnectException;
import java.util.Scanner;
import java.util.regex.Pattern;

public class TestRegisterAccount {
    public static void main(String[] args) {


        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordClient peerCordClient = new PeerCordClient(developmentConfig, PeerCordStoredData.getDefault());





        PwnedPasswordDetector pwned = new PwnedPasswordDetector();
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter a username: ");
        String username = scanner.nextLine();

        boolean validEmail;
        String email;
        do {
            System.out.print("\nEnter an email: ");
            email = scanner.nextLine();
            /*
            Email must match "(anything)@(anything).(anything)" and only contain one '@'
            This doesn't match the official spec for emails,
            however emails outside of this spec still work with most email servers (just ask (ツ).{69}.@blaze.it.420.ඞ.wtf)
             */
            validEmail = Pattern.compile("[^@]+@[^@]+\\.[^@]+")
                    .matcher(email)
                    .matches();

            if (!validEmail) System.out.println("Your email is not a valid email");
        } while (!validEmail);

        String password;
        boolean goodPassword = false;
        do {
            System.out.print("\nEnter a password: ");
            password = scanner.nextLine();

            if (password.length() < 9) {
                System.out.println("You should pick a password longer than 9 characters.");
                continue;
            }

            System.out.println("\nSearching data breaches...");

            goodPassword = pwned.checkPassword(password)
                    .doOnSuccess(
                            breaches -> {
                                if (breaches > 0) {
                                    System.out.println("Your password has been pwned in " + breaches + " data breach" + (breaches != 1 ? "es" : "") + "! (this data is provided by haveibeenpwned.com)");
                                    System.out.println("You should pick a different password, and change the password of any accounts you have that use it!");
                                } else {
                                    System.out.println("Your password is at least somewhat safe!");
                                }
                            })
                    .doOnError(
                            throwable -> System.out.println("Failed to check if password is pwned, continuing anyways"))
                    .map(b -> !(b > 0))
                    .onErrorReturn(true)
                    .blockOptional()
                    .orElse(true);

            System.out.print("\nEnter the password again: ");
            String passwordRepeated = scanner.nextLine();

            if (!passwordRepeated.equals(password)) {
                System.out.println("Passwords do not match");
                goodPassword = false;
            }

        } while (!goodPassword);
        String finalPassword = password;


        System.out.println("Registering...");
        peerCordClient.createAccount(username, email, finalPassword).subscribe(
                apiSuccessResponse -> {
                    System.out.println("Account successfully registered!!!!!!!!!!!!!!!!!!!!! logging in...");



                    peerCordClient.login(username, finalPassword)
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




                },
                throwable -> {
                    if (throwable instanceof ApiException) {
                        System.out.println("Failure registering your account: " + throwable.getMessage());
                    } else {
                        throwable.printStackTrace();
                    }
                }
        );


    }
}
