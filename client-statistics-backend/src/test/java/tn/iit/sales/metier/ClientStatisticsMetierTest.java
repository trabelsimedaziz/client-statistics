package tn.iit.sales.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.iit.sales.metier.dto.ClientDTO;
import tn.iit.sales.metier.dto.ClientInvoiceDTO;
import tn.iit.sales.metier.dto.ClientSummaryDTO;
import tn.iit.sales.metier.dto.CurrencyAmountDTO;
import tn.iit.sales.metier.dto.InvoiceStatus;
import tn.iit.sales.metier.dto.LoyalCustomerDTO;
import tn.iit.sales.metier.dto.TopProductDTO;

/** Checks the five statistics with the data of data.sql. */
@SpringBootTest
class ClientStatisticsMetierTest {

    private static final Long SAMI = 1L;
    private static final Long KARIM = 2L;
    private static final Long NOUR = 3L;
    private static final Long OMAR = 4L;
    private static final Long LEILA = 5L;
    private static final Long UNKNOWN = 99L;

    @Autowired
    private IClientStatisticsMetier metier;

    // ----- List of the clients -----

    @Test
    void clientsAreInAlphabeticalOrder() {
        assertEquals(List.of(
                new ClientDTO(KARIM, "Karim Jlassi"),
                new ClientDTO(LEILA, "Leila Trabelsi"),
                new ClientDTO(NOUR, "Nour Hamdi"),
                new ClientDTO(OMAR, "Omar Gharbi"),
                new ClientDTO(SAMI, "Sami Ben Ali")),
                metier.getClients());
    }

    // ----- Revenue, outstanding payments and number of invoices per status -----

    @Test
    void summaryOfSamiHasOneTotalPerCurrency() {
        assertEquals(new ClientSummaryDTO(SAMI, "Sami Ben Ali", List.of(
                amount("TND", "3500.000", "3100.000", "400.000"),
                amount("EUR", "260.00", "100.00", "160.00")), 1, 1, 1),
                metier.getSummary(SAMI));
    }

    @Test
    void summaryOfLeila() {
        assertEquals(new ClientSummaryDTO(LEILA, "Leila Trabelsi", List.of(
                amount("TND", "2750.000", "1750.000", "1000.000"),
                amount("EUR", "700.00", "700.00", "0.00")), 2, 1, 0),
                metier.getSummary(LEILA));
    }

    @Test
    void summaryOfKarim() {
        assertEquals(new ClientSummaryDTO(KARIM, "Karim Jlassi", List.of(
                amount("TND", "8450.000", "1200.000", "7250.000")), 1, 0, 1),
                metier.getSummary(KARIM));
    }

    @Test
    void summaryOfOmar() {
        assertEquals(new ClientSummaryDTO(OMAR, "Omar Gharbi", List.of(
                amount("EUR", "200.50", "200.50", "0.00")), 1, 0, 0),
                metier.getSummary(OMAR));
    }

    @Test
    void nourHasNoInvoicesSoEverythingIsEmpty() {
        assertEquals(new ClientSummaryDTO(NOUR, "Nour Hamdi", List.of(), 0, 0, 0),
                metier.getSummary(NOUR));
        assertEquals(List.of(), metier.getInvoices(NOUR, null));
        assertEquals(List.of(), metier.getTopProducts(NOUR, 5));
    }

    // ----- Paid, partially paid and unpaid invoices -----

    @Test
    void invoicesOfSamiHaveTheThreeStatuses() {
        List<ClientInvoiceDTO> invoices = metier.getInvoices(SAMI, null);
        assertEquals(List.of("F-001", "F-002", "F-003"),
                invoices.stream().map(ClientInvoiceDTO::number).toList());
        assertEquals(List.of(InvoiceStatus.PAID, InvoiceStatus.PARTIALLY_PAID, InvoiceStatus.UNPAID),
                invoices.stream().map(ClientInvoiceDTO::status).toList());
    }

    @Test
    void partialPaymentOfSami() {
        assertEquals(List.of(new ClientInvoiceDTO(2L, "F-002", LocalDate.of(2026, 11, 15), "EUR",
                        new BigDecimal("260.00"), new BigDecimal("100.00"), new BigDecimal("160.00"),
                        InvoiceStatus.PARTIALLY_PAID)),
                metier.getInvoices(SAMI, InvoiceStatus.PARTIALLY_PAID));
    }

    // ----- Most requested products -----

    @Test
    void topProductsAddQuantitiesAndSortTiesByName() {
        assertEquals(List.of(
                new TopProductDTO(4L, "Mouse", 6),
                new TopProductDTO(1L, "PC", 2),
                new TopProductDTO(2L, "Printer", 1),
                new TopProductDTO(3L, "Scanner", 1)),
                metier.getTopProducts(SAMI, 5));
        assertEquals(List.of(
                new TopProductDTO(5L, "Smartphone", 3),
                new TopProductDTO(4L, "Mouse", 1),
                new TopProductDTO(1L, "PC", 1)),
                metier.getTopProducts(LEILA, 5));
        assertEquals(List.of(
                new TopProductDTO(1L, "PC", 5),
                new TopProductDTO(3L, "Scanner", 3)),
                metier.getTopProducts(KARIM, 5));
        assertEquals(List.of(new TopProductDTO(2L, "Printer", 1)), metier.getTopProducts(OMAR, 5));
    }

    @Test
    void topProductsRespectTheLimit() {
        assertEquals(List.of(new TopProductDTO(4L, "Mouse", 6)), metier.getTopProducts(SAMI, 1));
    }

    // ----- Most loyal customers -----

    @Test
    void samiIsBeforeLeilaBecauseHisLastPurchaseIsMoreRecent() {
        // Nour is not in the list because she has no invoices
        assertEquals(List.of(
                new LoyalCustomerDTO(1, SAMI, "Sami Ben Ali", 3, LocalDate.of(2026, 12, 10)),
                new LoyalCustomerDTO(2, LEILA, "Leila Trabelsi", 3, LocalDate.of(2026, 12, 1)),
                new LoyalCustomerDTO(3, KARIM, "Karim Jlassi", 2, LocalDate.of(2026, 11, 28)),
                new LoyalCustomerDTO(4, OMAR, "Omar Gharbi", 1, LocalDate.of(2026, 12, 15))),
                metier.getLoyalCustomers(10));
    }

    // ----- Errors -----

    @Test
    void unknownClientIsRefused() {
        assertThrows(ClientNotFoundException.class, () -> metier.getSummary(UNKNOWN));
        assertThrows(ClientNotFoundException.class, () -> metier.getInvoices(UNKNOWN, null));
        assertThrows(ClientNotFoundException.class, () -> metier.getTopProducts(UNKNOWN, 5));
    }

    @Test
    void limitMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> metier.getTopProducts(SAMI, 0));
        assertThrows(IllegalArgumentException.class, () -> metier.getLoyalCustomers(0));
    }

    private static CurrencyAmountDTO amount(String currency, String revenue, String paid, String outstanding) {
        return new CurrencyAmountDTO(currency, new BigDecimal(revenue), new BigDecimal(paid),
                new BigDecimal(outstanding));
    }
}
