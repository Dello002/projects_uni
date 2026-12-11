package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepo extends CrudRepository<Customer, Integer> {
	List<Customer> findBySurnameContaining(String name);

	@Override
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Customer> findById(Integer integer);
}
