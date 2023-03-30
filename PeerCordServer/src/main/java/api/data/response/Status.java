package api.data.response;

public enum Status {
    SUCCESS,
    FAILURE;

    @Override
    public String toString() {
        return switch (this) {
            case SUCCESS -> "success";
            case FAILURE -> "failure";
        };
    }
}
