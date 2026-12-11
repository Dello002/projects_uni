package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepo extends JpaRepository<Booking, Integer> {

    List<Booking> findByBookingNumber(String bookingNumber);

    List<Booking> findByScheduledArrivalBefore(LocalDate date);
    List<Booking> findByScheduledArrivalAfter(LocalDate date);

    List<Booking> findByScheduledDepartureAfter(LocalDate date);
    List<Booking> findByScheduledDepartureBefore(LocalDate date);
    List<Booking> findByScheduledArrival(LocalDate date);
    List<Booking> findByScheduledDeparture(LocalDate date);

    Optional<Booking> findByBookingNumberIs(String value);
}
