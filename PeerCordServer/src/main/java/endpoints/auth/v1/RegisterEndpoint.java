package endpoints.auth.v1;

import api.AuthenticationUtil;
import api.AuthenticationVersions;
import api.data.ApiMessage;
import api.data.Token;
import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Account;
import database.data.Message;
import database.data.User;
import endpoints.Endpoint;
import endpoints.EndpointUtil;
import endpoints.v1.room.text_channel.MessageEndpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static api.AuthenticationUtil.AUTH_V1_PASSWORD_ITERATIONS;
import static api.AuthenticationUtil.hashPassword;
import static api.AuthenticationVersions.PASSWORD_STORAGE_VERSION_1;
import static data.ServerConfig.config;
import static endpoints.EndpointUtil.*;

public class RegisterEndpoint implements Endpoint {
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EndpointUtil.respondUnsupportedMethod(resp);
    }

    static class RegisterGetRequestContent {
        String username;
        String password;
        String email;
        // attachments don't exist yet
    }


    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ## `/api/auth/v1/register`
        ### Register a user
        - Method: `POST`
        - Authentication: not required
        - Params:
            - `username`: username to register
            - `password`: password of the new user
            - `email`: email of the user
         */

        Gson gson = new Gson();

        String requestData = getFullRequestData(req);

        RegisterGetRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, RegisterGetRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check for required fields
        if (requestContent == null || requestContent.username == null || requestContent.password == null || requestContent.email == null) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // ensure username is 9+ chars:
        if (requestContent.username.length() == 0) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Username cannot be blank").toString());
            return;
        } else if (requestContent.username.length() > 69) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Usernames cannot be more than 69 characters").toString());
            return;
        }

        // todo: actual email validation
        if (requestContent.email.length() < 5 || !requestContent.email.contains("@") || !requestContent.email.contains(".")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Email invalid").toString());
            return;
        } else if (requestContent.email.length() > 100) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Your email is excessively long").toString());
            return;
        }

        // ensure password is 9+ chars:
        if (requestContent.password.length() < 9) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Password must be at least 9 chars").toString());
            return;
        } else if (requestContent.password.length() > 512) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Passwords must be less than 512 chars (chill out bro)").toString());
            return;
        }


        // connect to database and get information
        DatabaseWrapper db;
        try {

            db = DatabaseWrapperFactory.getDatabaseWrapper();

            if (db.getUserByUsername(requestContent.username) != null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "Username exists").toString());
                return;
            }
            if (db.getAccountCredentialsByEmail(requestContent.email) != null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "Email exists").toString());
                return;
            }


            byte[] salt = AuthenticationUtil.generateSecureSalt(PASSWORD_STORAGE_VERSION_1);
            byte[] passwordHash = hashPassword(requestContent.password, salt, config.getPepper(), PASSWORD_STORAGE_VERSION_1, AUTH_V1_PASSWORD_ITERATIONS);

            User user = new User(
                    UUID.randomUUID().toString(),
                    requestContent.username,
                    null,
                    null,
                    Instant.now()
            );

            if (!db.addUser(user)) {
                respondInternalError(resp);
                return;
            }

            Account account = new Account(
                    user.uuid(),
                    requestContent.email,
                    passwordHash,
                    AUTH_V1_PASSWORD_ITERATIONS,
                    salt,
                    AuthenticationVersions.PASSWORD_STORAGE_VERSION_1,
                    false,
                    null, null, null
            );
            if (!db.addAccount(account)) {
                respondInternalError(resp);
                return;
            }


            // generate and send response
            resp.setStatus(HttpServletResponse.SC_CREATED);
            Map<String, String> response = new HashMap<>();
            response.put("status", Status.SUCCESS.toString());
            resp.getOutputStream().print(gson.toJson(response));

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
        EndpointUtil.respondUnsupportedMethod(resp);
    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EndpointUtil.respondUnsupportedMethod(resp);
    }

    @Override
    public boolean requiresAuth() {
        return false;
    }
}
