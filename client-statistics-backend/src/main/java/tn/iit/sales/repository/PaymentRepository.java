package tn.iit.sales.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.sales.entities.Payment;

/** Reads the payments. */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Payments made on all the invoices of one client. */
    @Query("select p from Payment p where p.invoice.client.id = :clientId")
    List<Payment> findByClient(@Param("clientId") Long clientId);
}
