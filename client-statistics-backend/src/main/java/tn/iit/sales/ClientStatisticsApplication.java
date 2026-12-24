package tn.iit.sales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point: starts Spring Boot and scans all the packages under tn.iit.sales. */
@SpringBootApplication
public class ClientStatisticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientStatisticsApplication.class, args);
    }
}
