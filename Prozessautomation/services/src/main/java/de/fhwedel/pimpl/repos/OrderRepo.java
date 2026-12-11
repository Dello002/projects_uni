package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.order.Order;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface OrderRepo extends CrudRepository<Order, Integer> {

    Optional<Order> findOrderByOrderNumber(String orderNumber);
}
