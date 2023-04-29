package edu.pacific.comp55.peercord.http.examples;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Account;
import edu.pacific.comp55.peercord.http.api.data.application.Invite;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;

import java.net.ConnectException;
import java.util.Calendar;
import java.util.List;
import java.util.Scanner;
import java.util.TimeZone;

public class ScuffedInviteTestClient {



    // here is an invite for "testing test test": 0d7e780e-a863-416e-ab28-1859170a3e18


    public static void main(String[] args) throws ConnectException {
        PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault();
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

//            // autolog
//            String user = "testuser";
//            String pass = "very-s3cure";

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


        Account account = peerCordClient.getSelfAsAccount().block();


        Scanner scanner = new Scanner(System.in);
        System.out.println("invite: create[1] or join[2]?");
        String coj = scanner.nextLine();
        if (coj.equals("1")) {

        } else {
            System.out.println("enter invite code: ");
            String code = scanner.nextLine();

            // how to get invite:
            Invite invite = peerCordClient.getInviteByUuid(code).block();
            System.out.println("Invite:");
            System.out.println("INVITE CODE: " + invite.getUuid());
            System.out.println("room name: " + invite.getRoomName());
            System.out.println("room id: " + invite.getRoomUuid());
            System.out.println("Remaining joins: " + invite.getJoinsLeft());
            System.out.println("Expires at: " + invite.getExpiration());
            System.out.println("creator: " + invite.getCreatorUuid());
            System.out.println();

            System.out.println("joining");

            // how to "use" invite:
            invite.useInvite().subscribe(
                    room -> {
                        System.out.println("Joined " + room.getName() + " - " + room.getDescription());
                    },
                    throwable -> {
                        if (throwable instanceof ApiException e) {
                            System.out.println("Failed to join - " + e.getMessage());
                        } else {
                            throwable.printStackTrace();
                        }
                    }
            );
            return;


        }


        // room selection
        System.out.println("iterating rooms");
        List<Room> rooms = account.getRooms()
                .collectList().blockOptional().orElseThrow();

        System.out.println("Rooms:\n");

        for (int i = 0; i < rooms.size(); i++) {
            System.out.println(i + ". room: " + rooms.get(i).getName() + " - owned by " + rooms.get(i).getOwner().map(User::getUsername).block());
        }
        System.out.println("Pick a room by number");
        String roomNo = scanner.nextLine();

        Room room = rooms.get(Integer.parseInt(roomNo));
        System.out.println("selected " + room.getName());


        // room password is not needed for invites


        System.out.println("creating invite");

        // CREAte the invite
        Invite invite = room.createInvite().block();

        System.out.println("Invite:");
        System.out.println("INVITE CODE: " + invite.getUuid());
        System.out.println("room name: " + invite.getRoomName());
        System.out.println("room id: " + invite.getRoomUuid());
        System.out.println("Remaining joins: " + invite.getJoinsLeft());
        System.out.println("Expires at: " + invite.getExpiration());
        System.out.println("creator: " + invite.getCreatorUuid());
    }
}
