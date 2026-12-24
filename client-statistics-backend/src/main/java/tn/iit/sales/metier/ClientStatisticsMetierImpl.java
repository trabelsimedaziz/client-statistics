package tn.iit.sales.metier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.sales.entities.Client;
import tn.iit.sales.entities.Invoice;
import tn.iit.sales.entities.InvoiceLine;
import tn.iit.sales.entities.Payment;
import tn.iit.sales.entities.Product;
import tn.iit.sales.metier.dto.ClientDTO;
import tn.iit.sales.metier.dto.ClientInvoiceDTO;
import tn.iit.sales.metier.dto.ClientSummaryDTO;
import tn.iit.sales.metier.dto.CurrencyAmountDTO;
import tn.iit.sales.metier.dto.InvoiceStatus;
import tn.iit.sales.metier.dto.LoyalCustomerDTO;
import tn.iit.sales.metier.dto.TopProductDTO;
import tn.iit.sales.repository.ClientRepository;
import tn.iit.sales.repository.InvoiceLineRepository;
import tn.iit.sales.repository.InvoiceRepository;
import tn.iit.sales.repository.PaymentRepository;

/** Calculates the statistics in memory from the entities read by the repositories. */
@Service
@Transactional(readOnly = true)
public class ClientStatisticsMetierImpl implements IClientStatisticsMetier {

    private final ClientRepository clientRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final PaymentRepository paymentRepository;

    /** Spring gives the four repositories to this constructor (dependency injection). */
    public ClientStatisticsMetierImpl(ClientRepository clientRepository,
                                      InvoiceRepository invoiceRepository,
                                      InvoiceLineRepository invoiceLineRepository,
                                      PaymentRepository paymentRepository) {
        this.clientRepository = clientRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.paymentRepository = paymentRepository;
    }

    // ----- List of the clients -----

    @Override
    public List<ClientDTO> getClients() {
        return clientRepository.findAll().stream()
                .map(client -> new ClientDTO(client.getId(), client.getName()))
                .sorted(Comparator.comparing(ClientDTO::name))
                .toList();
    }

    // ----- Statistics 1 and 2: revenue and outstanding payments -----

    @Override
    public ClientSummaryDTO getSummary(Long clientId) {
        Client client = findClient(clientId);
        List<ClientInvoiceDTO> invoices = calculateInvoices(clientId);

        // One total per currency: TND and EUR are never added together
        Map<String, CurrencyAmountDTO> amounts = new LinkedHashMap<>();
        for (ClientInvoiceDTO invoice : invoices) {
            CurrencyAmountDTO amount = new CurrencyAmountDTO(
                    invoice.currency(), invoice.total(), invoice.paid(), invoice.remaining());
            amounts.merge(invoice.currency(), amount, this::add);
        }

        return new ClientSummaryDTO(
                client.getId(),
                client.getName(),
                new ArrayList<>(amounts.values()),
                countByStatus(invoices, InvoiceStatus.PAID),
                countByStatus(invoices, InvoiceStatus.PARTIALLY_PAID),
                countByStatus(invoices, InvoiceStatus.UNPAID));
    }

    // ----- Statistic 3: paid, partially paid and unpaid invoices -----

    @Override
    public List<ClientInvoiceDTO> getInvoices(Long clientId, InvoiceStatus status) {
        findClient(clientId);
        return calculateInvoices(clientId).stream()
                .filter(invoice -> status == null || invoice.status() == status)
                .toList();
    }

    // ----- Statistic 4: most requested products -----

    @Override
    public List<TopProductDTO> getTopProducts(Long clientId, int limit) {
        checkLimit(limit);
        findClient(clientId);

        // Add the quantities of the same product
        Map<Long, TopProductDTO> products = new HashMap<>();
        for (InvoiceLine line : invoiceLineRepository.findByClient(clientId)) {
            Product product = line.getProduct();
            TopProductDTO row = new TopProductDTO(
                    product.getId(), product.getDesignation(), line.getQuantity());
            products.merge(product.getId(), row, (a, b) -> new TopProductDTO(
                    a.productId(), a.designation(), a.quantity() + b.quantity()));
        }

        // Highest quantity first; if tied, alphabetical order
        return products.values().stream()
                .sorted(Comparator.comparingLong(TopProductDTO::quantity).reversed()
                        .thenComparing(TopProductDTO::designation))
                .limit(limit)
                .toList();
    }

    // ----- Statistic 5: most loyal customers -----

    @Override
    public List<LoyalCustomerDTO> getLoyalCustomers(int limit) {
        checkLimit(limit);

        // Count the invoices of each client and keep the most recent date.
        // A client without invoices never appears here.
        Map<Long, LoyalCustomerDTO> customers = new HashMap<>();
        for (Invoice invoice : invoiceRepository.findAllWithClient()) {
            Client client = invoice.getClient();
            LoyalCustomerDTO row = new LoyalCustomerDTO(
                    0, client.getId(), client.getName(), 1, invoice.getIssuedOn());
            customers.merge(client.getId(), row, (a, b) -> new LoyalCustomerDTO(
                    0, a.clientId(), a.clientName(), a.invoiceCount() + b.invoiceCount(),
                    latest(a.lastPurchase(), b.lastPurchase())));
        }

        // Most invoices first; if tied, most recent purchase first, then name
        List<LoyalCustomerDTO> sorted = customers.values().stream()
                .sorted(Comparator.comparingLong(LoyalCustomerDTO::invoiceCount).reversed()
                        .thenComparing(LoyalCustomerDTO::lastPurchase, Comparator.reverseOrder())
                        .thenComparing(LoyalCustomerDTO::clientName))
                .limit(limit)
                .toList();

        // Give the ranks 1, 2, 3...
        List<LoyalCustomerDTO> ranking = new ArrayList<>();
        for (LoyalCustomerDTO row : sorted) {
            ranking.add(new LoyalCustomerDTO(ranking.size() + 1, row.clientId(), row.clientName(),
                    row.invoiceCount(), row.lastPurchase()));
        }
        return ranking;
    }

    // ----- Shared private methods -----

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
    }

    private void checkLimit(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be at least 1");
        }
    }

    /** Calculates total, paid, remaining and status for each invoice of the client. */
    private List<ClientInvoiceDTO> calculateInvoices(Long clientId) {
        List<Invoice> invoices = invoiceRepository.findByClient(clientId);

        // Total per invoice = sum of quantity x unit price
        Map<Long, BigDecimal> totals = new HashMap<>();
        for (InvoiceLine line : invoiceLineRepository.findByClient(clientId)) {
            BigDecimal lineAmount = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            totals.merge(line.getInvoice().getId(), lineAmount, BigDecimal::add);
        }

        // Paid per invoice = sum of its payments
        Map<Long, BigDecimal> payments = new HashMap<>();
        for (Payment payment : paymentRepository.findByClient(clientId)) {
            payments.merge(payment.getInvoice().getId(), payment.getAmount(), BigDecimal::add);
        }

        List<ClientInvoiceDTO> result = new ArrayList<>();
        for (Invoice invoice : invoices) {
            int decimals = invoice.getCurrency().getMinorUnits();
            BigDecimal total = round(totals.get(invoice.getId()), decimals);
            BigDecimal paid = round(payments.get(invoice.getId()), decimals);
            BigDecimal remaining = total.subtract(paid).max(round(null, decimals));
            result.add(new ClientInvoiceDTO(invoice.getId(), invoice.getNumber(), invoice.getIssuedOn(),
                    invoice.getCurrency().getCode(), total, paid, remaining, statusOf(total, paid)));
        }
        return result;
    }

    private InvoiceStatus statusOf(BigDecimal total, BigDecimal paid) {
        if (paid.signum() == 0) {
            return InvoiceStatus.UNPAID;
        }
        return paid.compareTo(total) < 0 ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.PAID;
    }

    /** Rounds to the decimals of the currency. No amount (null) means zero. */
    private BigDecimal round(BigDecimal amount, int decimals) {
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        return value.setScale(decimals, RoundingMode.HALF_UP);
    }

    private CurrencyAmountDTO add(CurrencyAmountDTO a, CurrencyAmountDTO b) {
        return new CurrencyAmountDTO(a.currency(), a.revenue().add(b.revenue()),
                a.paid().add(b.paid()), a.outstanding().add(b.outstanding()));
    }

    private long countByStatus(List<ClientInvoiceDTO> invoices, InvoiceStatus status) {
        return invoices.stream().filter(invoice -> invoice.status() == status).count();
    }

    private LocalDate latest(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }
}
