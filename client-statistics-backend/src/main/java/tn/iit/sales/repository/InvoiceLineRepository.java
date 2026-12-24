package tn.iit.sales.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.sales.entities.InvoiceLine;

/** Reads the invoice lines. */
public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Long> {

    /** Lines of all the invoices of one client, with their product. */
    @Query("select l from InvoiceLine l join fetch l.product where l.invoice.client.id = :clientId")
    List<InvoiceLine> findByClient(@Param("clientId") Long clientId);
}
