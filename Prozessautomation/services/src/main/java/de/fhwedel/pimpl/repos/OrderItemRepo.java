package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.order.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OrderItemRepo extends CrudRepository<OrderItem,Integer> {

    @Query("SELECT oi FROM OrderItem oi WHERE oi.actualQuantity < oi.orderedQuantity")
    List<OrderItem> findUnfulfilledOrderItems();

}
