package servlet;

import api.data.response.ErrorResponse;
import api.data.response.Status;
import com.google.gson.Gson;
import endpoints.Endpoint;
import endpoints.auth.v1.LoginEndpoint;
import endpoints.auth.v1.RegisterEndpoint;
import endpoints.v1.AccountEndpoint;
import endpoints.v1.UserEndpoint;
import endpoints.v1.room.InviteEndpoint;
import endpoints.v1.room.RoomEndpoint;
import endpoints.v1.room.text_channel.MessageEndpoint;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class ApiServlet extends HttpServlet {

    private Map<String, Endpoint> endpointMap;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        endpointMap = new HashMap<>();
        String apiV1Path = "/api/v1/";
        String apiAuthV1Path = "/api/auth/v1/";
        endpointMap.put(apiAuthV1Path + "login", new LoginEndpoint());
        endpointMap.put(apiAuthV1Path + "register", new RegisterEndpoint());
        endpointMap.put(apiV1Path + "user", new UserEndpoint());
        endpointMap.put(apiV1Path + "room", new RoomEndpoint());
        endpointMap.put(apiV1Path + "account", new AccountEndpoint());
        endpointMap.put(apiV1Path + "invite", new InviteEndpoint());

        endpointMap.put(apiV1Path + "room/text_channel/message", new MessageEndpoint());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doRequest(req, resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doRequest(req, resp);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doRequest(req, resp);
    }

    private void doRequest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Instant endInstant;
        Instant startInstant = Instant.now();
        System.out.println(req.getMethod() + " " + req.getRequestURI());
        String path = req.getRequestURI();

        // correct things like `/api/v1/user/` to `/api/v1/user`
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        Endpoint endpoint = endpointMap.getOrDefault(path, null);


        if (endpoint != null) {

            // if the request obviously has no session cookie and the endpoint requires it, reject it
            if (endpoint.requiresAuth() && req.getHeader("Authorization") == null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

                ServletOutputStream outputStream = resp.getOutputStream();
                Gson gson = new Gson();
                ErrorResponse errorResponse = new ErrorResponse(Status.FAILURE, "You must be logged in to do that");
                outputStream.print(gson.toJson(errorResponse));
                return;
            }

            switch (req.getMethod()) {
                case "GET" -> endpoint.doGet(req, resp);
                case "POST" -> endpoint.doPost(req, resp);
                case "PUT" -> endpoint.doPut(req, resp);
                case "DELETE" -> endpoint.doDelete(req, resp);
            }
            endInstant = Instant.now();
            long requestTime = endInstant.toEpochMilli() - startInstant.toEpochMilli();

            // print request time for debugging
            System.out.println("Request completed in " + requestTime + " ms");

            return;
        }

        // endpoint not found
        resp.setStatus(404);
        ServletOutputStream outputStream = resp.getOutputStream();
        Gson gson = new Gson();
        ErrorResponse errorResponse = new ErrorResponse(Status.FAILURE, "No such endpoint");
        outputStream.print(gson.toJson(errorResponse));
    }


}