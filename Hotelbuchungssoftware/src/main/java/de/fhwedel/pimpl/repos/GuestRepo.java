package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GuestRepo  extends JpaRepository<Guest, Integer> {
    List<Guest> findByFirstName(String firstname);

    List<Guest> findByDateOfBirth(LocalDate dateOfBirth);

}
