package tn.iit.sales.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.sales.entities.Invoice;

/** Reads the invoices. "join fetch" loads the linked object in the same SQL query. */
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /** Invoices of one client with their currency, oldest first. */
    @Query("select i from Invoice i join fetch i.currency "
            + "where i.client.id = :clientId order by i.issuedOn, i.id")
    List<Invoice> findByClient(@Param("clientId") Long clientId);

    /** All invoices with their client, used for the loyalty ranking. */
    @Query("select i from Invoice i join fetch i.client")
    List<Invoice> findAllWithClient();
}
