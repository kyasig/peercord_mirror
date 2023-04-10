package edu.pacific.comp55.peercord.http.api.data.response;

import edu.pacific.comp55.peercord.http.api.data.ResponseStatus;

public class ApiSuccessResponse extends ApiResponse {
    public ApiSuccessResponse() {
        super(ResponseStatus.SUCCESS);
    }

}
