package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepo extends JpaRepository<Client, Integer> {

    Optional<Client> findByClientNumberIs(String clientNumber);
    List<Client> findByFirstNameContaining(String str);
    List<Client> findByLastNameContaining(String str);

    List<Client> findByClientNumber(String str);

    List<Client> findByLastName(String str);

    List<Client> findByFirstName(String str);
}
