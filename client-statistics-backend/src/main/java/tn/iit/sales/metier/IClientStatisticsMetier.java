package tn.iit.sales.metier;

import java.util.List;
import tn.iit.sales.metier.dto.ClientDTO;
import tn.iit.sales.metier.dto.ClientInvoiceDTO;
import tn.iit.sales.metier.dto.ClientSummaryDTO;
import tn.iit.sales.metier.dto.InvoiceStatus;
import tn.iit.sales.metier.dto.LoyalCustomerDTO;
import tn.iit.sales.metier.dto.TopProductDTO;

/** Business operations of Activity 6: client-related statistics. */
public interface IClientStatisticsMetier {

    /** List of the clients in alphabetical order, so that the user can choose one. */
    List<ClientDTO> getClients();

    /** Statistics 1 and 2: revenue and outstanding payments, plus the number of invoices per status. */
    ClientSummaryDTO getSummary(Long clientId);

    /** Statistic 3: paid, partially paid and unpaid invoices. A null status returns all of them. */
    List<ClientInvoiceDTO> getInvoices(Long clientId, InvoiceStatus status);

    /** Statistic 4: most requested products of a client. */
    List<TopProductDTO> getTopProducts(Long clientId, int limit);

    /** Statistic 5: most loyal customers. */
    List<LoyalCustomerDTO> getLoyalCustomers(int limit);
}
