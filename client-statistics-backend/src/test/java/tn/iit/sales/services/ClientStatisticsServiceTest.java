package tn.iit.sales.services;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Sends simulated HTTP requests to each URL and checks the HTTP status and the JSON. */
@SpringBootTest
class ClientStatisticsServiceTest {

    private static final String BASE = "/api/statistics/clients";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // ----- One test per URL -----

    @Test
    void listOfClients() throws Exception {
        checkOk(BASE, """
                [ { "id": 2, "name": "Karim Jlassi" },
                  { "id": 5, "name": "Leila Trabelsi" },
                  { "id": 3, "name": "Nour Hamdi" },
                  { "id": 4, "name": "Omar Gharbi" },
                  { "id": 1, "name": "Sami Ben Ali" } ]
                """);
    }

    @Test
    void summaryOfSami() throws Exception {
        checkOk(BASE + "/1/summary", """
                { "clientId": 1, "clientName": "Sami Ben Ali",
                  "amounts": [
                    { "currency": "TND", "revenue": 3500.000, "paid": 3100.000, "outstanding": 400.000 },
                    { "currency": "EUR", "revenue": 260.00, "paid": 100.00, "outstanding": 160.00 } ],
                  "paidInvoices": 1, "partiallyPaidInvoices": 1, "unpaidInvoices": 1 }
                """);
    }

    @Test
    void allInvoicesOfSami() throws Exception {
        checkOk(BASE + "/1/invoices", """
                [ { "invoiceId": 1, "number": "F-001", "issuedOn": "2026-10-05", "currency": "TND",
                    "total": 3100.000, "paid": 3100.000, "remaining": 0.000, "status": "PAID" },
                  { "invoiceId": 2, "number": "F-002", "issuedOn": "2026-11-15", "currency": "EUR",
                    "total": 260.00, "paid": 100.00, "remaining": 160.00, "status": "PARTIALLY_PAID" },
                  { "invoiceId": 3, "number": "F-003", "issuedOn": "2026-12-10", "currency": "TND",
                    "total": 400.000, "paid": 0.000, "remaining": 400.000, "status": "UNPAID" } ]
                """);
    }

    @Test
    void partiallyPaidInvoicesOfSami() throws Exception {
        checkOk(BASE + "/1/invoices?status=PARTIALLY_PAID", """
                [ { "invoiceId": 2, "number": "F-002", "issuedOn": "2026-11-15", "currency": "EUR",
                    "total": 260.00, "paid": 100.00, "remaining": 160.00, "status": "PARTIALLY_PAID" } ]
                """);
    }

    @Test
    void topProductsOfSami() throws Exception {
        checkOk(BASE + "/1/top-products", """
                [ { "productId": 4, "designation": "Mouse", "quantity": 6 },
                  { "productId": 1, "designation": "PC", "quantity": 2 },
                  { "productId": 2, "designation": "Printer", "quantity": 1 },
                  { "productId": 3, "designation": "Scanner", "quantity": 1 } ]
                """);
    }

    @Test
    void loyalCustomers() throws Exception {
        checkOk(BASE + "/loyal", """
                [ { "rank": 1, "clientId": 1, "clientName": "Sami Ben Ali", "invoiceCount": 3, "lastPurchase": "2026-12-10" },
                  { "rank": 2, "clientId": 5, "clientName": "Leila Trabelsi", "invoiceCount": 3, "lastPurchase": "2026-12-01" },
                  { "rank": 3, "clientId": 2, "clientName": "Karim Jlassi", "invoiceCount": 2, "lastPurchase": "2026-11-28" },
                  { "rank": 4, "clientId": 4, "clientName": "Omar Gharbi", "invoiceCount": 1, "lastPurchase": "2026-12-15" } ]
                """);
    }

    // ----- Nour exists but has no invoices: 200 with empty lists, not an error -----

    @Test
    void nourHasNoInvoices() throws Exception {
        checkOk(BASE + "/3/summary", """
                { "clientId": 3, "clientName": "Nour Hamdi", "amounts": [],
                  "paidInvoices": 0, "partiallyPaidInvoices": 0, "unpaidInvoices": 0 }
                """);
        checkOk(BASE + "/3/invoices", "[]");
        checkOk(BASE + "/3/top-products", "[]");
    }

    // ----- Errors -----

    @Test
    void unknownClientReturns404() throws Exception {
        String error = """
                { "status": 404, "error": "Not Found", "message": "Client not found: 99" }
                """;
        for (String url : new String[] {"/99/summary", "/99/invoices", "/99/top-products"}) {
            mockMvc.perform(get(BASE + url))
                    .andExpect(status().isNotFound())
                    .andExpect(content().json(error, JsonCompareMode.STRICT));
        }
    }

    @Test
    void invalidParametersReturn400() throws Exception {
        checkBadRequest("/1/invoices?status=ABC", "Invalid value for parameter: status");
        checkBadRequest("/abc/summary", "Invalid value for parameter: clientId");
        checkBadRequest("/1/top-products?limit=0", "limit must be at least 1");
        checkBadRequest("/loyal?limit=0", "limit must be at least 1");
    }

    // ----- CORS -----

    @Test
    void reactApplicationIsAllowed() throws Exception {
        mockMvc.perform(get(BASE).header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void unknownWebsiteIsRefused() throws Exception {
        mockMvc.perform(get(BASE).header("Origin", "http://unknown.example.com"))
                .andExpect(status().isForbidden());
    }

    private void checkOk(String url, String expectedJson) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson, JsonCompareMode.STRICT));
    }

    private void checkBadRequest(String url, String message) throws Exception {
        mockMvc.perform(get(BASE + url))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{ \"status\": 400, \"error\": \"Bad Request\", \"message\": \""
                        + message + "\" }", JsonCompareMode.STRICT));
    }
}
