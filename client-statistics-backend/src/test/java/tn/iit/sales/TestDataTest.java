package tn.iit.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Checks that the application starts and that data.sql matches the example of the document. */
@SpringBootTest
class TestDataTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void samiHasThreeInvoices() {
        Long count = entityManager.createQuery(
                "select count(i) from Invoice i where i.client.name = 'Sami Ben Ali'", Long.class)
                .getSingleResult();
        assertEquals(3L, count);
    }

    @Test
    void firstInvoiceTotalIs3100() {
        BigDecimal total = entityManager.createQuery(
                "select sum(l.quantity * l.unitPrice) from InvoiceLine l where l.invoice.number = 'F-001'",
                BigDecimal.class)
                .getSingleResult();
        assertEquals(0, total.compareTo(new BigDecimal("3100")));
    }
}
