package edu.pacific.comp55.peercord.http.api.data.response;

import edu.pacific.comp55.peercord.http.api.data.ResponseStatus;

public class ApiFailureResponse extends ApiResponse {
    private final String reason;


    public ApiFailureResponse(String reason) {
        super(ResponseStatus.FAILURE);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
