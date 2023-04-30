package endpoints.v1;

import api.AuthenticationUtil;
import api.AuthenticationVersions;
import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Account;
import database.data.User;
import endpoints.Endpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static api.AuthenticationUtil.AUTH_V1_PASSWORD_ITERATIONS;
import static api.AuthenticationUtil.hashPassword;
import static api.AuthenticationVersions.PASSWORD_STORAGE_VERSION_1;
import static data.ServerConfig.config;
import static endpoints.EndpointUtil.*;

public class AccountEndpoint implements Endpoint {

    static class AccountGetResponseContent extends SuccessResponse {
        String uuid;
        String email;
        String[] rooms;
        String[] friends;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
        ## `/api/v1/account`
        ### Get info about the currently logged in account
        - Method `GET`
        - Params (none)
        - Response:
            - `uuid`: account uuid
            - `email`: account email
            - `rooms`: rooms the account has membership in
            - `friends`: friends of the account
         */

        Gson gson = new Gson();

        // connect to database and get information
        DatabaseWrapper db;
        String userUuid;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();

            userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }


            Account account = db.getAccountByUUID(userUuid);


            // if no account found, complain
            if (account == null) {
                System.out.println("Account authenticated but unable to be found in database?!?!");
                respondInternalError(resp);
                return;
            }

            // generate and send response
            AccountGetResponseContent responseContent = new AccountGetResponseContent();
            responseContent.uuid = account.uuid();
            responseContent.email = account.email();
            responseContent.rooms = account.rooms();
            responseContent.friends = account.friends();

            // respond
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getOutputStream().print(gson.toJson(responseContent));

        } catch (ServerException e) {
            // log error
            System.out.println("Database init failure while processing request");
            e.printStackTrace();

            // be vague to the user
            respondInternalError(resp);
        }
    }

    static class AccountPostRequestContent {
        String email;
        String password;
    }
    static class AccountPostResponseContent extends SuccessResponse {
    }
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        /*
            ### updates info of the currently logged in account
            - Method `POST`
            - Params (none)
            - Response:
                - `email`: new email
                - `password`: new password
         */

        // get/unpack request data
        Gson gson = new Gson();
        String requestData = getFullRequestData(req);
        AccountPostRequestContent requestContent;
        try {
            requestContent = gson.fromJson(requestData, AccountPostRequestContent.class);
        } catch (JsonSyntaxException e) {
            System.out.println("invalid json");
            respondMalformedRequest(resp);
            return;
        }

        // check for required fields
        if (requestContent == null || (requestContent.email == null && requestContent.password == null)) {
            System.out.println("invalid body");
            System.out.println(requestData);
            // these arguments are required
            respondMalformedRequest(resp);
            return;
        }

        // validate parameters
        if (requestContent.email != null) {
            if (!validateEmail(resp, requestContent.email)) return;
        }

        if (requestContent.password != null) {
            if (!validatePassword(resp, requestContent.password)) return;
        }

        // connect to database, perform checks, and update user
        DatabaseWrapper db;
        try {
            db = DatabaseWrapperFactory.getDatabaseWrapper();

            String userUuid = checkAuthToken(req, db);
            if (userUuid == null) {
                respondInvalidToken(resp);
                return;
            }

            if (requestContent.email != null) {
                Account accountWithEmail = db.getAccountCredentialsByEmail(requestContent.email);
                if (accountWithEmail != null) {
                    resp.setStatus(HttpServletResponse.SC_CONFLICT);
                    resp.getOutputStream().print(
                            new ErrorResponse(Status.FAILURE, "An account with that email already exists").toString());
                    return;
                }
            }

            // actually update the account
            if (requestContent.email != null) {
                if (!db.updateEmail(userUuid, requestContent.email)) {
                    throw new ServerException("Failed to update account email (statement returned false)");
                }
            }
            if (requestContent.password != null) {
                byte[] salt = AuthenticationUtil.generateSecureSalt(PASSWORD_STORAGE_VERSION_1);
                byte[] passwordHash = hashPassword(requestContent.password, salt, config.getPepper(), PASSWORD_STORAGE_VERSION_1, AUTH_V1_PASSWORD_ITERATIONS);

                if (!db.updatePassword(userUuid, passwordHash, salt, AUTH_V1_PASSWORD_ITERATIONS, AuthenticationVersions.PASSWORD_STORAGE_VERSION_1)) {
                    throw new ServerException("Failed to update account password (statement returned false)");
                }
            }

            AccountPostResponseContent responseContent = new AccountPostResponseContent();

            // respond
            resp.setStatus(HttpServletResponse.SC_ACCEPTED);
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
        respondUnsupportedMethod(resp);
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
