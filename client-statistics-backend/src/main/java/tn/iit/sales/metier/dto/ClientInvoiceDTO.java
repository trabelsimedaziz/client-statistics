package tn.iit.sales.metier.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One invoice of a client, with its calculated amounts and status. */
public record ClientInvoiceDTO(
        Long invoiceId,
        String number,
        LocalDate issuedOn,
        String currency,
        BigDecimal total,
        BigDecimal paid,
        BigDecimal remaining,
        InvoiceStatus status) {
}
