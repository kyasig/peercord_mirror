package edu.pacific.comp55.peercord.http.api.exception;

import edu.pacific.comp55.peercord.http.api.data.response.ApiSuccessResponse;

import java.net.http.HttpResponse;

public class UnexpectedResponseException extends Exception {
    private final HttpResponse<String> actualResponse;
    private final Class<? extends ApiSuccessResponse> expectedResponseType;

    public UnexpectedResponseException(HttpResponse<String> actualResponse, Class<? extends ApiSuccessResponse> expectedResponseType) {
        super();
        this.actualResponse = actualResponse;
        this.expectedResponseType = expectedResponseType;
    }
    public UnexpectedResponseException(String message, Throwable cause, HttpResponse<String> actualResponse, Class<? extends ApiSuccessResponse> expectedResponseType) {
        super(message, cause);
        this.actualResponse = actualResponse;
        this.expectedResponseType = expectedResponseType;
    }

    public UnexpectedResponseException(String message, HttpResponse<String> actualResponse, Class<? extends ApiSuccessResponse> expectedResponseType) {
        this.actualResponse = actualResponse;
        this.expectedResponseType = expectedResponseType;
    }

    public HttpResponse<String> getActualResponse() {
        return actualResponse;
    }

    public Class<? extends ApiSuccessResponse> getExpectedResponseType() {
        return expectedResponseType;
    }
}
