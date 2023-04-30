package endpoints;

import api.data.Token;
import api.data.response.ErrorResponse;
import api.data.response.Status;
import database.DatabaseWrapper;
import database.data.Account;
import database.data.SecuredToken;
import exception.ServerException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;

public class EndpointUtil {
    /**
     * For when you need to be vague to the user but also need to tell them something went wrong on our end
     */
    public static void respondInternalError(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        resp.getOutputStream().print(
                new ErrorResponse(Status.FAILURE, "There was a problem processing your request, please try again later").toString());
    }

    /**
     * For when the request is not in the correct format
     */
    public static void respondMalformedRequest(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getOutputStream().print(
                new ErrorResponse(Status.FAILURE, "Application (client) error").toString());
    }

    /**
     * For methods that aren't used by an endpoint
     */
    public static void respondUnsupportedMethod(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        resp.getOutputStream().print(
                new ErrorResponse(Status.FAILURE, "Unsupported").toString());
    }

    /**
     * For methods that aren't used by an endpoint
     */
    public static void respondInvalidToken(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.getOutputStream().print(
                new ErrorResponse(Status.FAILURE, "Your session is not valid, you need to log in again").toString());
    }

    /**
     * For methods that aren't used by an endpoint
     */
    public static String getFullRequestData(HttpServletRequest req) throws IOException {
        return new String(req.getInputStream().readAllBytes());
    }



    public static boolean validateUsername(HttpServletResponse resp, String username) throws IOException {
        // ensure username is existing:
        if (username.length() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Username cannot be blank").toString());
            return false;
        } else if (username.length() > 69) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Usernames cannot be more than 69 characters").toString());
            return false;
        }
        return true;
    }

    public static boolean validatePassword(HttpServletResponse resp, String password) throws IOException {
        if (password.length() < 9) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Password must be at least 9 chars").toString());
            return false;
        } else if (password.length() > 512) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Passwords must be less than 512 chars (chill out bro)").toString());
            return false;
        }
        return true;
    }

    public static boolean validateEmail(HttpServletResponse resp, String email) throws IOException {
        // todo: actual email validation
        if (email.length() < 5 || !email.contains("@") || !email.contains(".")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Email invalid").toString());
            return false;
        } else if (email.length() > 100) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "Your email is excessively long").toString());
            return false;
        }
        return true;
    }

    public static boolean validateAbout(HttpServletResponse resp, String about) throws IOException {
        // ensure username is 9+ chars:
        if (about.length() > 4096) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getOutputStream().print(
                    new ErrorResponse(Status.FAILURE, "About field cannot be more than 4069 chars").toString());
            return false;
        }
        return true;
    }



    /**
     * checks if a request's auth token is valid
     * @return the account's uuid if valid, null otherwise
     */
    public static String checkAuthToken(HttpServletRequest req, DatabaseWrapper db) throws ServerException {
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null) return null;

        Token token = Token.getFromAuthHeader(authHeader);
        if (token == null) return null;

        Account account = db.getAccountTokensByUUID(token.accountUUID());
        if (account == null) return null;

        SecuredToken securedToken = token.generateSecuredToken(account.hash());

        if (Arrays.stream(account.tokens()).anyMatch(t -> t != null && Arrays.equals(securedToken.checksum(), t.checksum()))) {
            return account.uuid();
        }
        return null;

    }
}
