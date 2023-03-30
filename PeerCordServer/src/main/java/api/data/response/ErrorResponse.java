package api.data.response;

public class ErrorResponse extends Response {
    private String reason;

    public ErrorResponse(Status status, String reason) {
        super(status);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
