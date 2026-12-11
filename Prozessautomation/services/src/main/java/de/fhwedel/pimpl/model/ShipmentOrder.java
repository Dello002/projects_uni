package de.fhwedel.pimpl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Versandauftrag.
 */
@Entity
public class ShipmentOrder {

    /**
     * Attribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "shipmentOrder_id")
    private Integer id;

    //Optional
    private String shipmentOrderNumber;
    private String trackingNumber;

    /**
     * Beziehungen.
     */

    /**
     * Mehrere Versandaufträge können einem Kunden zugeordnet werden.
     */
    @NotNull
    @ManyToOne
    private Client client;

    /**
     * Ein Versandauftrag besteht aus mehreren Versandpostionen.
     */
    //@NotNull
    @OneToMany(orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ShipmentItem> shipmentItems;


    /**
     * Konstruktoren.
     */

    public ShipmentOrder() {
        this.shipmentItems = new ArrayList<>();
    }

    public ShipmentOrder(Client client) {
        super();
        this.client = client;
    }

    public ShipmentOrder(List<ShipmentItem> shipmentItems, String trackingNumber, String shipmentOrderNumber) {
        this.shipmentItems = shipmentItems;
        this.trackingNumber = trackingNumber;
        this.shipmentOrderNumber = shipmentOrderNumber;
    }


    /**
     * Getter & Setter.
     */

    public List<ShipmentItem> getShipmentItems() {
        return shipmentItems;
    }

    public Client getClient() {
        return client;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getShipmentOrderNumber() {
        return shipmentOrderNumber;
    }

    public Integer getId() {
        return id;
    }

    public void setShipmentItems(List<ShipmentItem> shipmentItems) {
        this.shipmentItems = shipmentItems;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /**
     * setzt die Versandauftragsnummer.
     * Versandauftragsnummer = Auftragsnummer + (DB) Id des Versandauftrags.
     *
     * @param orderNumber Auftragsnummer.
     */
    public void setShipmentOrderNumber(String orderNumber) {
        this.shipmentOrderNumber = orderNumber + "-" + id;
    }

    /**
     * Methoden zur Verwaltung der Versandpositionen (Hinzufügen/Entfernen).
     */

    public void addShipmentItem(ShipmentItem shipmentItem) {
        this.shipmentItems.add(shipmentItem);
        //shipmentItem.setShipmentOrderNumber(shipmentOrderNumber);
    }

    public void removeShipmentItem(ShipmentItem shipmentItem) {
        this.shipmentItems.remove(shipmentItem);
    }


}
