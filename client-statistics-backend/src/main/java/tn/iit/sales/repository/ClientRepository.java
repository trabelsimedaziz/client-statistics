package tn.iit.sales.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.sales.entities.Client;

/** Reads the clients. findById is already provided by JpaRepository. */
public interface ClientRepository extends JpaRepository<Client, Long> {
}
