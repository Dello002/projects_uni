package de.fhwedel.pimpl.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Entity
public class Booking {

    /**
     * Vertragsstatus
     */
    public enum ContractStatus {
        RESERVED {
            @Override
            public String toString() {
                return "Reserviert";
            }
        },
        CHECKED_IN {
            @Override
            public String toString() {
                return "Eingecheckt";
            }
        },
        CHECKED_OUT {
            @Override
            public String toString() {
                return "Ausgecheckt";
            }
        },
        COMPLETED {
            @Override
            public String toString() {
                return "Abgeschlossen";
            }
        },
        CANCELLED {
            @Override
            public String toString() {
                return "Storniert";
            }
        },
        CANCELLED_COMPLETED {
            @Override
            public String toString() {
                return "Storniert-Abgeschlossen";
            }
        }

    }

    ;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "booking_id")
    private Integer id;

    /**
     * Pflichtangaben.
     */

    @Column(unique = true, updatable = false, nullable = false)
    @NotNull(message = "Pflichtangabe")
    private String bookingNumber;

    @NotNull(message = "Pflichtangabe")
    private LocalDate reservationDate;

    @Enumerated(EnumType.STRING) //Aufzählungstyp als String in der DB speichern.
    @NotNull(message = "Pflichtangabe")
    private ContractStatus status = ContractStatus.RESERVED;

    @NotNull(message = "Pflichtangabe")
    private String comment = "";

    @NotNull(message = "Pflichtangabe")
    private LocalDate scheduledArrival; //Anreise-soll.


    @NotNull(message = "Pflichtangabe")
    private LocalDate scheduledDeparture; //Abreise-soll.


    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer roomPrice;


    /**
     * Optionale Angaben.
     */

    private LocalDate actualArrival; //Anreise-ist.
    private LocalDate actualDeparture; //Abreise-ist.
    private String licensePlate; //Kfz-Kennzeichen.

    private LocalDate cancellationDate;//Stornierungsdatum.


    /**
     * Beziehungen.
     */


    @ManyToOne
    private Client client;//Eine, keine oder mehrere Buchungen werden von einem Kunden gebucht.


    @ManyToOne
    private Room room;//Eine, keine oder mehrere Buchungen können ein Zimmer umfassen.

    @OneToMany(mappedBy = "booking", orphanRemoval = true, cascade = CascadeType.ALL)
    private Set<Guest> guests;//Beliebig viele Gäste können eine Buchung wahrnehmen.


    @OneToMany(orphanRemoval = true, cascade = CascadeType.ALL)
    private Set<AdditionalServiceUsage> additionalServiceUsages;//Eine Buchung kann beliebig viele Inanspruchnahmen beinhalten.


    /**
     * Konstruktoren.
     */


    public Booking() {
        this.additionalServiceUsages = new HashSet<>();
        this.guests = new HashSet<>();
    }

    public Booking(String bookingNumber, LocalDate reservationDate, ContractStatus status,
                   String comment, LocalDate scheduledArrival, LocalDate actualArrival,
                   LocalDate scheduledDeparture, LocalDate actualDeparture, Integer roomPrice,
                   String licensePlate, LocalDate cancellationDate) {
        this();
        this.bookingNumber = bookingNumber;
        this.reservationDate = reservationDate;
        this.status = status;
        this.comment = comment;
        this.scheduledArrival = scheduledArrival;
        this.actualArrival = actualArrival;
        this.scheduledDeparture = scheduledDeparture;
        this.actualDeparture = actualDeparture;
        this.roomPrice = roomPrice;
        this.licensePlate = licensePlate;
        this.cancellationDate = cancellationDate;
    }


    /**
     * Getter & Setter.
     */

    public Integer getId() {
        return id;
    }


    public String getBookingNumber() {
        return bookingNumber;
    }

    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }


    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDate getScheduledArrival() {
        return scheduledArrival;
    }

    public void setScheduledArrival(LocalDate scheduledArrival) {
        this.scheduledArrival = scheduledArrival;
    }

    public LocalDate getActualArrival() {
        return actualArrival;
    }

    public void setActualArrival(LocalDate actualArrival) {
        this.actualArrival = actualArrival;
    }

    public LocalDate getScheduledDeparture() {
        return scheduledDeparture;
    }

    public void setScheduledDeparture(LocalDate scheduledDeparture) {
        this.scheduledDeparture = scheduledDeparture;
    }

    public LocalDate getActualDeparture() {
        return actualDeparture;
    }

    public void setActualDeparture(LocalDate actualDeparture) {
        this.actualDeparture = actualDeparture;
    }

    public Integer getRoomPrice() {
        return roomPrice;
    }

    public void setRoomPrice(Integer roomPrice) {
        this.roomPrice = roomPrice;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }


    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }


    public LocalDate getCancellationDate() {
        return cancellationDate;
    }

    public void setCancellationDate(LocalDate cancellationDate) {
        this.cancellationDate = cancellationDate;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Set<Guest> getGuests() {
        return guests;
    }

    public void addGuest(Guest guest) {
        guest.setBooking(this);
        this.guests.add(guest);
    }

    public void removeGuest(Guest guest) {
        this.guests.remove(guest);
        guest.setBooking(null);
    }


    public Set<AdditionalServiceUsage> getAdditionalServiceUsages() {
        return additionalServiceUsages;
    }


    public void addAdditionalServiceUsage(AdditionalServiceUsage additionalServiceUsage) {
        this.additionalServiceUsages.add(additionalServiceUsage);
    }

    public void removeAdditionalServiceUsage(AdditionalServiceUsage additionalServiceUsage) {
        this.additionalServiceUsages.remove(additionalServiceUsage);
    }

    @Override
    public String toString() {
        return "Booking{" + "id=" + id + ", bookingNumber='" + bookingNumber + '\''
                + ", reservationDate=" + reservationDate + ", status=" + status + ", comment='"
                + comment + '\'' + ", scheduledArrival=" + scheduledArrival + ", actualArrival="
                + actualArrival + ", scheduledDeparture=" + scheduledDeparture
                + ", actualDeparture=" + actualDeparture + ", roomPrice=" + roomPrice
                + ", licensePlate='" + licensePlate + ", RoomCatDescription='" + getRoom().getRoomCategory().getDescription() + '\'' + '}';
    }


    public void generateBookingNumber() {
        String prefix = "BKG-";
        long timestamp = Instant.now().getEpochSecond(); // Unix timestamp
        int randomNumber = new Random().nextInt(9000) + 1000; // Random number between 1000 and 9999
        this.setBookingNumber(prefix + timestamp + randomNumber);
    }
}
