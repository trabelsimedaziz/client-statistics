package tn.iit.sales.metier.dto;

/** Payment status of an invoice. It is calculated, never stored in the database. */
public enum InvoiceStatus {
    UNPAID,
    PARTIALLY_PAID,
    PAID
}
