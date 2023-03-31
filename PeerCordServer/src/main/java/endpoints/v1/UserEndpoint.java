package endpoints.v1;

import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.User;
import endpoints.Endpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;

import static endpoints.EndpointUtil.*;

public class UserEndpoint implements Endpoint {
    static class UserGetRequestContent {
        String uuid;
        String username;
    }
    static class UserGetResponseContent extends SuccessResponse {
        String uuid;
        String username;
        String icon;
        String about; //(status)
        long timestamp;
    }
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ## `/api/v1/user`
        ### Get user info
        - Method `GET`
        - Authentication: required
        - Params (needs at least one):
            - `uuid`: optional uuid of the user to fetch
            - OR `username`: optional username of the user to fetch
        - Response:
            - `uuid`: UUID of the user
            - `username`: username of the user
            - `icon`: profile picture url
            - `about`: optional about description of the user
            - `timestamp`: unix timestamp of user creation
            - `rooms`: optional list of room uuids the user is a part of (only if requesting the logged in user)
         */

        // get/unpack request data
        Gson gson = new Gson();
        String requestData = getFullRequestData(req);
        UserGetRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, UserGetRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check for required fields
        if (requestContent == null || (requestContent.uuid == null && requestContent.username == null)) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // check validity of parameters
        if (requestContent.uuid != null) {
            try {
                UUID ignore = UUID.fromString(requestContent.uuid);
            } catch (IllegalArgumentException e) {
                respondMalformedRequest(resp);
            }
        } else if (requestContent.username.length() == 0) {
            respondMalformedRequest(resp);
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
            User user;
            if (requestContent.uuid != null) {
                user = db.getUserByUUID(requestContent.uuid);
            } else {
                user = db.getUserByUsername(requestContent.username);
            }

            // if no user found, complain
            if (user == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "No such user found").toString());
                return;
            }

            // generate and send response
            UserGetResponseContent responseContent = new UserGetResponseContent();
            responseContent.uuid = user.uuid();
            responseContent.username = user.username();
            responseContent.timestamp = user.timestamp().getEpochSecond();
            responseContent.about = user.about();
            responseContent.icon = user.icon();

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

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // todo
    }

    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        respondUnsupportedMethod(resp);
    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        respondUnsupportedMethod(resp);
    }

    @Override
    public boolean requiresAuth() {
        return true;
    }
}
