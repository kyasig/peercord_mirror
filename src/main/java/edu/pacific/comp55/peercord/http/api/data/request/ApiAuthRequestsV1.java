package edu.pacific.comp55.peercord.http.api.data.request;

import edu.pacific.comp55.peercord.http.api.data.response.ApiSuccessResponse;

public class ApiAuthRequestsV1 {
    public static class LoginResponseContent extends ApiSuccessResponse {
        private final String session_token;
        private final String account_uuid;

        public LoginResponseContent(String session_token, String account_uuid) {
            this.session_token = session_token;
            this.account_uuid = account_uuid;
        }

        public String getSession_token() {
            return session_token;
        }

        public String getAccount_uuid() {
            return account_uuid;
        }
    }
}
