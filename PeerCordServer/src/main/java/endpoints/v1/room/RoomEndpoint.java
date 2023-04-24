package endpoints.v1.room;

import api.data.ApiMessage;
import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Message;
import database.data.Room;
import database.data.User;
import endpoints.Endpoint;
import endpoints.v1.UserEndpoint;
import endpoints.v1.room.text_channel.MessageEndpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static endpoints.EndpointUtil.*;

public class RoomEndpoint implements Endpoint {

    static class RoomGetRequestContent {
        String uuid;
    }
    static class RoomGetResponseContent extends SuccessResponse {
        String name;
        String description;
        String icon;
        String owner;
        long creation;
        String[] members;
        byte[] hash;
        byte[] salt;
        Integer iterations;
        Integer algo;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        /*
            ## `/api/v1/room`
            ### Get room details
            - Method `GET`
            - Authentication: required
            - Params:
                - `uuid`: uuid of the room to fetch
            - Response:
                - `name`: name of the room
                - `description`: optional description of the room
                - `icon`: optional icon url of the room
                - `owner`: UUID of the owner of the room
                - `creation`: unix timestamp of room creation
         */

        // get/unpack request data
        Gson gson = new Gson();
        String requestData = getFullRequestData(req);
        RoomGetRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, RoomGetRequestContent.class);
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



            // actually get the user
            Room room = db.getRoomByUUID(requestContent.uuid);


            // if no user found, complain
            if (room == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "No such room found").toString());
                return;
            }

            // generate and send response
            RoomGetResponseContent responseContent = new RoomGetResponseContent();
            responseContent.name = room.name();
            responseContent.icon = room.icon();
            responseContent.creation = room.creation().getEpochSecond();
            responseContent.description = room.description();
            responseContent.owner = room.owner();
            responseContent.members = room.members();
            responseContent.algo = room.algo();
            responseContent.hash = room.hash();
            responseContent.iterations = room.iterations();
            responseContent.salt = room.salt();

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

    static class RoomPostRequestContent {
        String name;
        byte[] hash;
        byte[] salt;
        Integer iterations;
        Integer algo;
    }
    static class RoomPostResponseContent extends SuccessResponse {
        String uuid;
        long creation;
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ### Create room
        - Method `POST`
        - Authentication: required
        - Params:
            - `name`: name for the room
        - Response:
            - `uuid`: UUID of the new room
            - `creation`: timestamp of creation
         */

        Instant received = Instant.now();
        Gson gson = new Gson();


        // get request content

        String requestData = getFullRequestData(req);

        // try to unpack the request
        RoomEndpoint.RoomPostRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, RoomEndpoint.RoomPostRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check required arguments
        if (requestContent.name == null || requestContent.hash == null || requestContent.salt == null || requestContent.iterations == null || requestContent.algo == null) {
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

            String userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }

            UUID roomUUID = UUID.randomUUID();
            Room room = new Room(
                    roomUUID.toString(),
                    requestContent.name,
                    "",
                    "",
                    userUuid,
                    Instant.now(),
                    new String[0],
                    new String[0],
                    requestContent.hash,
                    requestContent.iterations,
                    requestContent.salt,
                    requestContent.algo
            );

            if (!db.addRoom(room)) {
                throw new ServerException("Failed to add room to database (statement returned false)");
            }

            // generate and send response
            RoomEndpoint.RoomPostResponseContent responseContent = new RoomEndpoint.RoomPostResponseContent();
            responseContent.uuid = roomUUID.toString();
            responseContent.creation = room.creation().getEpochSecond();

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
    public void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // todo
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
