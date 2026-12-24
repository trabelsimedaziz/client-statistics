package tn.iit.sales.metier.dto;

/** A product and the total quantity requested by a client. */
public record TopProductDTO(
        Long productId,
        String designation,
        long quantity) {
}
