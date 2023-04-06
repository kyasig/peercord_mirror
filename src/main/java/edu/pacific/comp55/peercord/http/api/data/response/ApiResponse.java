package edu.pacific.comp55.peercord.http.api.data.response;

import java.net.http.HttpResponse;

public class ApiResponse {
    private final String status;
    private HttpResponse<String> httpResponse;

    public ApiResponse(String status) {
        this.status = status;
        this.httpResponse = null;
    }

    public String getStatus() {
        return status;
    }

    public HttpResponse<String> getHttpResponse() {
        return httpResponse;
    }

    public void setHttpResponse(HttpResponse<String> httpResponse) {
        this.httpResponse = httpResponse;
    }
}
