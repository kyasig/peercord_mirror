package endpoints.auth.v1;

import api.AuthenticationUtil;
import api.data.Token;
import api.data.response.ErrorResponse;
import api.data.response.Status;
import com.google.gson.Gson;
import database.DatabaseWrapper;
import database.DatabaseWrapperFactory;
import database.data.Account;
import endpoints.Endpoint;
import exception.NonConformingPasswordStorage;
import exception.ServerException;
import exception.UnsupportedPasswordStorageVersion;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static data.ServerConfig.config;
import static endpoints.EndpointUtil.respondInternalError;

public class LoginEndpoint implements Endpoint {


    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // gets token

        String rawAuthHeader = req.getHeader("Authorization");
        System.out.println(rawAuthHeader);

        String[] authPair = AuthenticationUtil.parseBasicAuthHeader(rawAuthHeader);

        if (authPair == null) {
            // Basic authentication is required
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Username/Email and Password must be provided.").toString());
            return;
        }

        System.out.println("Username: " + authPair[0]);
        System.out.println("Password: " + authPair[1]);

        DatabaseWrapper db;
        try {

//            todo: email login

            System.out.println("getting account");
            db = DatabaseWrapperFactory.getDatabaseWrapper();
            Account account = db.getAccountCredentialsByUsername(authPair[0]);
            boolean valid = false;
            if (account != null) {
                System.out.println("checking password");
                valid = AuthenticationUtil.checkPassword(account.hash(), authPair[1], account.salt(), config.getPepper(), account.algo(), account.iterations());

            }
            if (!valid) {
                // credentials are not valid
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.getOutputStream().print(
                        new ErrorResponse(Status.FAILURE, "Invalid username/email and/or password").toString());
                return;
            }



            // generate token
            Map<String, String> response = new HashMap<>();
            Token token = new Token(account.uuid(), Instant.now(), UUID.randomUUID().toString());
            if (!db.addToken(token.generateSecuredToken(account.hash()), account.uuid())) {
                respondInternalError(resp);
                return;
            }


            response.put("session_token", token.toString());
            response.put("account_uuid", account.uuid());
            response.put("status", Status.SUCCESS.toString());
            Gson gson = new Gson();
            resp.getOutputStream().print(gson.toJson(response));



        } catch (UnsupportedPasswordStorageVersion e) {
            // log error
            System.out.println("Unsupported password storage version encountered while processing login (is the server out of date?)");
            e.printStackTrace();

            // be vague to the user
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "There is an problem with your account, please contact support").toString());
        } catch (NonConformingPasswordStorage e) {
            // log error
            System.out.println("Password storage does not conform to spec!!");
            e.printStackTrace();

            // be vague to the user
            //there is no way to reset the password atm, but this is where the user should do so
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "There is an problem with your account, please contact support").toString());
        } catch (ServerException e) {
            // log error
            System.out.println("General failure while processing login");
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

    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

    }

    @Override
    public boolean requiresAuth() {
        return false;
    }
}
