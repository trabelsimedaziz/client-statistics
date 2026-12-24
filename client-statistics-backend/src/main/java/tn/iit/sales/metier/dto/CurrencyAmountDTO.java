package tn.iit.sales.metier.dto;

import java.math.BigDecimal;

/** Totals of a client in one currency. */
public record CurrencyAmountDTO(
        String currency,
        BigDecimal revenue,
        BigDecimal paid,
        BigDecimal outstanding) {
}
