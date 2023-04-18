package endpoints.v1;

import api.data.response.ErrorResponse;
import api.data.response.Status;
import api.data.response.SuccessResponse;
import com.google.gson.Gson;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Account;
import endpoints.Endpoint;
import exception.ServerException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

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
