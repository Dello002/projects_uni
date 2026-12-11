package de.fhwedel.pimpl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name= "guest")
public class Guest {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "guest_id")
    private Integer id;
    /**
     * Pflichtangaben.
     */
    @NotNull(message = "Pflichtangabe")
    private String firstName;
    @NotNull(message = "Pflichtangabe")
    private String lastName;
    @NotNull(message = "Pflichtangabe")
    private LocalDate dateOfBirth;

    /**
     * Optionale Angaben.
     */

    private LocalDate checkedIn;
    private LocalDate checkedOut;   //Integritätsbedingung >= eingecheckt

    /**
     * Beziehungen.
     */
    @ManyToOne
    private Booking booking;

    /**
     * Konstruktoren.
     */

    public Guest(){}
    public Guest(String firstname, String lastname, LocalDate dateOfBirth, LocalDate checkedIn,
            LocalDate checkedOut) {
        this.firstName = firstname;
        this.lastName = lastname;
        this.dateOfBirth = dateOfBirth;
        this.checkedIn = checkedIn;
        this.checkedOut = checkedOut;
    }


    /**
     * Getter und Setter.
     */

    public Integer getId() {
        return id;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    public LocalDate getCheckedIn() {
        return checkedIn;
    }
    public LocalDate getCheckedOut() {
        return checkedOut;
    }
    public Booking getBooking() {
        return booking;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public void setCheckedIn(LocalDate checkedIn) {
        this.checkedIn = checkedIn;
    }
    public void setCheckedOut(LocalDate checkedOut) {
            this.checkedOut = checkedOut;
    }
    public void setBooking(Booking booking) {
        this.booking = booking;
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Guest guest = (Guest) o;
        return Objects.equals(id, guest.id) && Objects.equals(firstName, guest.firstName) && Objects.equals(lastName, guest.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Guest{" +
                "checkedOut=" + checkedOut +
                ", checkedIn=" + checkedIn +
                ", dateOfBirth=" + dateOfBirth +
                ", lastName='" + lastName + '\'' +
                ", firstName='" + firstName + '\'' +
                ", id=" + id +
                ", booking=" + booking +
                '}';
    }
}
