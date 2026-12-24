package tn.iit.sales.metier.dto;

/** A client in the selection list: only its id and name. */
public record ClientDTO(
        Long id,
        String name) {
}
