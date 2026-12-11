package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.ShipmentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentOrderRepo extends JpaRepository<ShipmentOrder, Integer> {
}
