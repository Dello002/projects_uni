package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.RoomCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomCategoryRepo extends JpaRepository<RoomCategory, Integer> {

    List<RoomCategory> findByDescription(String description);

    List<RoomCategory> findByDescriptionContaining(String description);

    List<RoomCategory> findByDescriptionContains(String description);

    List<RoomCategory> findByNumberOfBedsGreaterThan(Integer minimum);

    List<RoomCategory> findByNumberOfBedsGreaterThanEqual(Integer min);
}
