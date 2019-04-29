package atlas.tdaq.elisa.service;

/**
 * Simulated business-logic exception indicating a desired business entity or record cannot be found.
 */
public class InvalidResourceException extends RuntimeException {

    /**
     * 
     */
    private static final long serialVersionUID = 1754893546064844677L;

    public InvalidResourceException(String msg) {
        super(msg);
    }

}

