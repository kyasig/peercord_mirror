package edu.pacific.comp55.peercord.http.api.exception;

import edu.pacific.comp55.peercord.http.api.data.response.ApiFailureResponse;

/**
 * Represents an api error response
 */
public class ApiException extends Exception {
    private ApiFailureResponse apiFailureResponse;
    public ApiException(ApiFailureResponse apiFailureResponse) {
        super(apiFailureResponse.getReason());
        this.apiFailureResponse = apiFailureResponse;
    }

    public ApiFailureResponse getApiFailureResponse() {
        return apiFailureResponse;
    }
}
