package endpoints;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public interface Endpoint {

    /**
     * handles a GET request to this endpoint
     * @param req the request
     * @param resp the response
     * @throws ServletException if there's a problem with the request
     * @throws IOException if there's a problem reading or writing the request/response
     */
    void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException;

    /**
     * handles a GET request to this endpoint
     * @param req the request
     * @param resp the response
     * @throws ServletException if there's a problem with the request
     * @throws IOException if there's a problem reading or writing the request/response
     */
    void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException;

    /**
     * handles a GET request to this endpoint
     * @param req the request
     * @param resp the response
     * @throws ServletException if there's a problem with the request
     * @throws IOException if there's a problem reading or writing the request/response
     */
    void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException;

    /**
     * handles a GET request to this endpoint
     * @param req the request
     * @param resp the response
     * @throws ServletException if there's a problem with the request
     * @throws IOException if there's a problem reading or writing the request/response
     */
    void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException;

    /**
     * if true, any request to this endpoint without an authorization header will be rejected
     */
    boolean requiresAuth();
}
