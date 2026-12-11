package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Client;
import org.springframework.data.repository.CrudRepository;

public interface ClientRepo extends CrudRepository<Client, Integer> {
}
