package de.fhwedel.pimpl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.awt.print.Book;
import java.time.Instant;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Entity
@Table(name="client")
public class Client {



    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "client_id")
    private Integer id;


    @NotNull(message = "Pflichtangabe")
    @Column(unique = true, updatable = false,nullable = false)
    private String clientNumber;

    /**
     * Pflichtangaben.
     */

    @NotNull(message = "Pflichtangabe")

    private String firstName;

    @NotNull(message = "Pflichtangabe")
    private String lastName;

    @NotNull(message = "Pflichtangabe")
    private String street;

    @NotNull(message = "Pflichtangabe")
    private String postalCode;

    @NotNull(message = "Pflichtangabe")
    private String city;



    @NotNull(message = "Pflichtangabe")
    @Min(0)
    @Max(100)
    private Integer discount = 0;


    /**
     * Beziehungen.
     */


    @OneToMany(mappedBy = "client", orphanRemoval = true, cascade = CascadeType.ALL)
    private Set<Booking> bookings;

    /**
     * Konstruktoren.
     */

    public Client() {
        this.bookings = new HashSet<>();
    }


    public Client(String clientNumber, String firstName, String lastName, String street,
            String postalCode, String city, Integer discount) {
        this();
        this.clientNumber= clientNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.street = street;
        this.postalCode = postalCode;
        this.city = city;
        this.discount = discount;
    }


    /**
     * Getter und Setter.
     */


    public Integer getId() {
        return id;
    }

    public String getClientNumber() {
        return clientNumber;
    }

    public void setClientNumber(String ClientNumber) {
        this.clientNumber = ClientNumber;
    }


    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getDiscount() {
        return discount;
    }

    public void setDiscount(Integer discount) {
        this.discount = discount;
    }




    public Set<Booking> getBookings() {
        return bookings;
    }

    public void addBooking(Booking booking){
        booking.setClient(this);
        this.bookings.add(booking);
    }

    public void removeBooking(Booking booking){
        this.bookings.remove(booking);
        booking.setClient(null);
    }

    @Override public String toString() {
        return "Client{" + "id=" + id + ", clientNumber='" + clientNumber + '\'' + ", firstName='"
                + firstName + '\'' + ", lastName='" + lastName + '\'' + ", street='" + street + '\''
                + ", postalCode='" + postalCode + '\'' + ", city='" + city + '\'' + ", discount="
                + discount + '}';
    }


    public  void generateClientNumber() {
        String prefix = "C-";
        long timestamp = Instant.now().getEpochSecond(); // Unix timestamp
        int randomNumber = new Random().nextInt(9000) + 1000; // Random number between 1000 and 9999
        this.setClientNumber(prefix + timestamp + randomNumber);
    }



}
