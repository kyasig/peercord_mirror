package endpoints.v1.room;

import endpoints.Endpoint;
import endpoints.EndpointUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class InvitesEndpoint implements Endpoint {
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //todo
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EndpointUtil.respondUnsupportedMethod(resp);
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
        return true;
    }
}
