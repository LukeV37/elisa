package atlas.tdaq.elisa.service;

public class UnsanitizedRequestException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 1754893546064844677L;

    public UnsanitizedRequestException(String msg) {
        super(msg);
    }
    public UnsanitizedRequestException(String msg, Throwable cause) {
        super(msg, cause);
    }
}