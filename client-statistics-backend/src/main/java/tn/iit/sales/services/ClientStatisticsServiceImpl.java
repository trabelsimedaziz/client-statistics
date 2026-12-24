package tn.iit.sales.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.sales.metier.IClientStatisticsMetier;
import tn.iit.sales.metier.dto.ClientDTO;
import tn.iit.sales.metier.dto.ClientInvoiceDTO;
import tn.iit.sales.metier.dto.ClientSummaryDTO;
import tn.iit.sales.metier.dto.InvoiceStatus;
import tn.iit.sales.metier.dto.LoyalCustomerDTO;
import tn.iit.sales.metier.dto.TopProductDTO;

@RestController // Declares a REST Web Service
@RequestMapping("/api/statistics/clients") // http://localhost:8096/api/statistics/clients
public class ClientStatisticsServiceImpl implements IClientStatisticsService {

    @Autowired // Dependency Injection
    private IClientStatisticsMetier metier;

    // List of the clients, for the selection list
    // http://localhost:8096/api/statistics/clients (GET)
    @Override
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ClientDTO> getClients() {
        return metier.getClients();
    }

    // Revenue, outstanding payments and number of invoices per status
    // http://localhost:8096/api/statistics/clients/1/summary (GET)
    @Override
    @GetMapping(
            value = "/{clientId}/summary",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ClientSummaryDTO getSummary(@PathVariable("clientId") Long clientId) {
        return metier.getSummary(clientId);
    }

    // Invoices of a client; the status is optional
    // http://localhost:8096/api/statistics/clients/1/invoices (GET)
    // http://localhost:8096/api/statistics/clients/1/invoices?status=PARTIALLY_PAID (GET)
    @Override
    @GetMapping(
            value = "/{clientId}/invoices",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public List<ClientInvoiceDTO> getInvoices(
            @PathVariable("clientId") Long clientId,
            @RequestParam(name = "status", required = false) InvoiceStatus status) {
        return metier.getInvoices(clientId, status);
    }

    // Most requested products of a client
    // http://localhost:8096/api/statistics/clients/1/top-products?limit=5 (GET)
    @Override
    @GetMapping(
            value = "/{clientId}/top-products",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public List<TopProductDTO> getTopProducts(
            @PathVariable("clientId") Long clientId,
            @RequestParam(name = "limit", defaultValue = "5") int limit) {
        return metier.getTopProducts(clientId, limit);
    }

    // Most loyal customers
    // http://localhost:8096/api/statistics/clients/loyal?limit=10 (GET)
    @Override
    @GetMapping(
            value = "/loyal",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public List<LoyalCustomerDTO> getLoyalCustomers(
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        return metier.getLoyalCustomers(limit);
    }
}
