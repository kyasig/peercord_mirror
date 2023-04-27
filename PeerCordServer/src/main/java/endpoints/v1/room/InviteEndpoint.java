package endpoints.v1.room;

import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.*;
import endpoints.Endpoint;
import endpoints.v1.room.text_channel.MessageEndpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

import static endpoints.EndpointUtil.*;

public class InviteEndpoint implements Endpoint {

    static class InviteGetRequestContent {
        String uuid;
    }
    static class InviteGetResponseContent extends SuccessResponse {
        String room;
        String room_name;
        String creator;
        Integer max_join;
        Long expires;
        long timestamp;
    }
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ## `/api/v1/room/invite`
        ### Get invite info
        - Method `GET`
        - Authentication: required
        - Params:
            - `uuid`: uuid of the invite
        - Response:
            - `room`: uuid of the room it's for
            - `creator`: uuid of who made it
            - `max_join`: the remaining uses the invite has
            - `expires`: unix timestamp of expiration (null if none)
            - `timestamp`: creation of invite
         */

        // get/unpack request data
        Gson gson = new Gson();
        String requestData = getFullRequestData(req);
        InviteGetRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, InviteGetRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check for required fields
        if (requestContent == null || (requestContent.uuid == null)) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // check validity of parameters
        try {
            UUID ignore = UUID.fromString(requestContent.uuid);
        } catch (IllegalArgumentException e) {
            respondMalformedRequest(resp);
            return;
        }


        // connect to database and get information
        DatabaseWrapper db;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();

            if (checkAuthToken(req, db) == null) {
                respondInvalidToken(resp);
                return;
            }


            // actually get the invite and room
            Invite invite = db.getInvite(requestContent.uuid);

            // if no invite found, complain
            if (invite == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "Invite does not exist").toString());
                return;
            }

            Room room = db.getRoomByUUID(invite.room());

            // if no room found, complain
            if (room == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "The room this invite is for no longer exists").toString());
                return;
            }

            // generate and send response
            InviteGetResponseContent responseContent = new InviteGetResponseContent();
            responseContent.creator = invite.creator();
            responseContent.expires = invite.expires() == null ? null : invite.expires().getEpochSecond();
            responseContent.timestamp = invite.timestamp().getEpochSecond();
            responseContent.room = invite.room();
            responseContent.room_name = room.name();
            responseContent.max_join = invite.max_join();


            // respond
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }

    }


    static class InvitePostRequestContent {
        String invite_uuid;
    }
    static class InvitePostResponseContent extends SuccessResponse {
        String room_uuid;
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ### use an invite to join a room
        - Method `POST`
        - Authentication: required
        - Params:
            - `invite_uuid`: uuid of the invite
        - Response:
            - `room_uuid`: uuid of the room
         */

        Instant received = Instant.now();
        Gson gson = new Gson();


        // get request content

        String requestData = getFullRequestData(req);

        // try to unpack the request
        InvitePostRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, InvitePostRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check required arguments
        if (requestContent.invite_uuid == null) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // connect to database and do some data base-ing
        DatabaseWrapper db;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();

            // authenticate
            String userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }

            // get account
            Account acct = db.getAccountByUUID(userUuid);
            if (acct == null) {
                // scream
                respondInternalError(resp);
                return;
            }

            // get invite
            Invite invite = db.getInvite(requestContent.invite_uuid);

            if ((invite.expires() != null && invite.expires().isBefore(received)) || (invite.max_join() != null && invite.max_join() < 1)) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "That invite has expired").toString());
                return;
            }


            if (!db.useInvite(invite, userUuid)){
                throw new ServerException("Failed to use Invite (statement returned false)");
            }

            // generate and send response
            InvitePostResponseContent responseContent = new InvitePostResponseContent();
            responseContent.room_uuid = invite.room();

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }
    }

    static class InvitePutRequestContent {
        String room_uuid;
        Long expire;
        Integer uses;
    }
    static class InvitePutResponseContent extends SuccessResponse {
        String uuid;
        long timestamp;
    }
    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ### Create an invite for a room
        - Method `PUT`
        - Authentication: required
        - Params:
            - `room_uuid`: uuid of the room
            - `expire`: if not null, invite expires at this unix timestamp
            - `uses`: number of uses for this invite - if 0 this is infinite
        - Response:
            - `invite_uuid`: uuid of the invite
            - `timestamp`: timestamp of the invite creation
         */

        Instant received = Instant.now();
        Gson gson = new Gson();


        // get request content

        String requestData = getFullRequestData(req);

        // try to unpack the request
        InvitePutRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, InvitePutRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check required arguments
        if (requestContent.room_uuid == null) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // update 0 uses to null
        if (requestContent.uses != null && requestContent.uses >= 0) requestContent.uses = null;

        // make sure the invite expires after its creation
        if (requestContent.expire != null) {
            Instant expiresInstant = Instant.ofEpochSecond(requestContent.expire);

            if (expiresInstant.isBefore(received)) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "The invite cannot have an expiration in the past!").toString());
                return;
            }
        }

        // connect to database and do some data base-ing
        DatabaseWrapper db;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();

            // authenticate
            String userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }

            // get account
            Account acct = db.getAccountByUUID(userUuid);
            if (acct == null) {
                // scream
                respondInternalError(resp);
                return;
            }

            // get room
            Room room = db.getRoomByUUID(requestContent.room_uuid);
            boolean accountInRoom = Arrays.stream(acct.rooms()).anyMatch(s -> s.equals(room.uuid()));

            // complain about things
            if (room == null || !accountInRoom) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "You are either not in that room or it doesn't exist").toString());
                return;
            }

            UUID uuid = UUID.randomUUID();
            Invite invite = new Invite(
                    uuid.toString(),
                    requestContent.room_uuid,
                    userUuid,
                    requestContent.uses,
                    requestContent.expire == null ? null : Instant.ofEpochSecond(requestContent.expire),
                    received
            );

            if (!db.createInvite(invite)){
                throw new ServerException("Failed to add Invite to database (statement returned false)");
            }

            // generate and send response
            InvitePutResponseContent responseContent = new InvitePutResponseContent();
            responseContent.uuid = invite.uuid();
            responseContent.timestamp = received.getEpochSecond();

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }
    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // todo
    }

    @Override
    public boolean requiresAuth() {
        return true;
    }
}
