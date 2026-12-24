package tn.iit.sales.metier;

/** Thrown when the requested client does not exist. */
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(Long clientId) {
        super("Client not found: " + clientId);
    }
}
