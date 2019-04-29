package atlas.tdaq.elisa.service;

/**
 * Simulated business-logic exception indicating a desired business entity or record cannot be found.
 */
public class NoSuchLogbookException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 1754893546064844677L;

    public NoSuchLogbookException(String msg) {
        super(msg);
    }
    //comment this out if one wants to print the stacktrace
    //@Override
    //public synchronized Throwable fillInStackTrace() {
    //    return this;
    //}
}

