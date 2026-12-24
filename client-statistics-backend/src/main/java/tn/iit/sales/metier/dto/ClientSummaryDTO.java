package tn.iit.sales.metier.dto;

import java.util.List;

/** Summary of a client: amounts per currency and number of invoices per status. */
public record ClientSummaryDTO(
        Long clientId,
        String clientName,
        List<CurrencyAmountDTO> amounts,
        long paidInvoices,
        long partiallyPaidInvoices,
        long unpaidInvoices) {
}
