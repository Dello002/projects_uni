package de.fhwedel.pimpl.model;

import de.fhwedel.pimpl.model.order.Order;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Objects;
import java.util.Random;

/**
 * Kunde.
 */
@Entity
public class Client {

    /**
     * Attribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "client_id")
    private Integer id;

    @NotNull(message = "Pflichtangabe")
    private Integer clientNumber;

    @NotNull(message = "Pflichtangabe")
    private String name;

    @NotNull(message = "Pflichtangabe")
    private String street;

    @NotNull(message = "Pflichtangabe")
    private String zip; //PLZ

    @NotNull(message = "Pflichtangabe")
    private String city;

    /**
     * Beziehungen zu anderen Entities.
     */


    /**
     * Ein Kunde kann mehrere Aufträge aufgeben.
     */
    @OneToMany(mappedBy = "client", orphanRemoval = true, cascade = CascadeType.ALL)
    private HashSet<Order> orders;


    /**
     * Ein Kunde kann mehrere Versandaufträge bekommen.
     */
    @OneToMany(mappedBy = "client", orphanRemoval = true, cascade = CascadeType.ALL)
    private HashSet<ShipmentOrder> shipmentOrders;


    /**
     * Konstruktoren.
     */

    public Client() {
        this.orders = new HashSet<>();
        this.shipmentOrders = new HashSet<>();
        this.clientNumber = generateClientNumber();
    }

    public Client(String name, String city, String zip, String street) {
        this(new HashSet<>(), new HashSet<>(), city, zip, street, name);
        this.clientNumber = generateClientNumber();
    }

    public Client(HashSet<Order> orders, HashSet<ShipmentOrder> shipmentOrders, String city, String zip, String street, String name) {
        this.shipmentOrders = shipmentOrders;
        this.orders = orders;
        this.city = city;
        this.zip = zip;
        this.street = street;
        this.name = name;
        this.clientNumber = generateClientNumber();
    }


    /**
     * Getter & Setter.
     */

    public HashSet<ShipmentOrder> getShipmentOrders() {return shipmentOrders;}

    public HashSet<Order> getOrders() {
        return orders;
    }

    public String getCity() {
        return city;
    }

    public String getZip() {
        return zip;
    }

    public String getStreet() {
        return street;
    }

    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }


    public void setShipmentOrders(HashSet<ShipmentOrder> shipmentOrders) {
        this.shipmentOrders = shipmentOrders;
    }

    public void setOrders(HashSet<Order> orders) {
        this.orders = orders;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getClientNumber() {
        return clientNumber;
    }


    /**
     * zusätzliche Hilfsmethoden.
     */


    /**
     * Aufträge verwalten (Hinzufügen/Entfernen).
     */


    public void addOrder(Order order) {
        this.orders.add(order);
    }

    public void removeOrder(Order order) {
        this.orders.remove(order);
    }


    /**
     * Versandaufträge verwalten (Hinzufügen/Entfernen).
     */

    public void addShipmentOrder(ShipmentOrder shipmentOrder) {
        this.shipmentOrders.add(shipmentOrder);
    }

    public void removeShipmentOrder(ShipmentOrder shipmentOrder) {
        this.shipmentOrders.remove(shipmentOrder);
    }

    /**
     * generiert eine zufällige Kundennummer.
     *
     * @return Kundennummer.
     */
    public Integer generateClientNumber() {
        int number = new Random().nextInt(1000); // 0–999
        return Integer.valueOf(String.format("%03d", number));
    }


    /**
     * equals & hash.
     */

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Client client = (Client) o;
        return Objects.equals(clientNumber, client.clientNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(clientNumber);
    }


    @Override
    public String toString() {
        return "{id: " + getId()
                + ", name: " + getName()
                + ", Adresse: " + getStreet() + ", " + getZip() + ", " + getCity() + "}";
    }


}
