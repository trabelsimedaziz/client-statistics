package tn.iit.sales.services;

/** JSON sent to the client when a request fails. */
public record ErrorResponse(
        int status,
        String error,
        String message) {
}
