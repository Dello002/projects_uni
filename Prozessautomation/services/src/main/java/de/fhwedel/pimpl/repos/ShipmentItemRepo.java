package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.ShipmentItem;
import org.springframework.data.repository.CrudRepository;

public interface ShipmentItemRepo extends CrudRepository<ShipmentItem, Integer> {
}
