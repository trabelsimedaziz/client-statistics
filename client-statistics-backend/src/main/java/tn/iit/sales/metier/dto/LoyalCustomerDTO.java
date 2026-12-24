package tn.iit.sales.metier.dto;

import java.time.LocalDate;

/** One row of the loyalty ranking. */
public record LoyalCustomerDTO(
        int rank,
        Long clientId,
        String clientName,
        long invoiceCount,
        LocalDate lastPurchase) {
}
