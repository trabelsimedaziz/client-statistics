package tn.iit.sales.services;

import java.util.List;
import tn.iit.sales.metier.dto.ClientDTO;
import tn.iit.sales.metier.dto.ClientInvoiceDTO;
import tn.iit.sales.metier.dto.ClientSummaryDTO;
import tn.iit.sales.metier.dto.InvoiceStatus;
import tn.iit.sales.metier.dto.LoyalCustomerDTO;
import tn.iit.sales.metier.dto.TopProductDTO;

/** Methods offered by the REST Web Service of Activity 6. */
public interface IClientStatisticsService {

    List<ClientDTO> getClients();

    ClientSummaryDTO getSummary(Long clientId);

    List<ClientInvoiceDTO> getInvoices(Long clientId, InvoiceStatus status);

    List<TopProductDTO> getTopProducts(Long clientId, int limit);

    List<LoyalCustomerDTO> getLoyalCustomers(int limit);
}
