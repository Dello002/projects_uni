package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Address;
import de.fhwedel.pimpl.model.Customer;
import org.springframework.data.repository.CrudRepository;

public interface AddressRepo extends CrudRepository<Address, Integer> {
	Address findByCustomerIs(Customer c);
}
