package de.fhwedel.pimpl.model.order;

import de.fhwedel.pimpl.model.Product;
import de.fhwedel.pimpl.model.ShipmentItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Auftragsposition.
 */

@Entity
@Table(name = "OrderItem")
public class OrderItem {

    /**
     * Attribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "orderItem_id")
    private Integer id;

    @NotNull(message = "Pflichtangabe")
    private Integer price;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer orderedQuantity; //(SollMenge) mind 0

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer actualQuantity; //(IstMenge) mindestens 0 & Default 0

    /**
     * Beziehungen zu anderen Entities.
     */


    /**
     * Eine Auftragsposition kann auf mehrere Versandpositionen verteilt werden.
     */
    @OneToMany(orphanRemoval = true, cascade = CascadeType.ALL)
    private List<ShipmentItem> shipmentItems;

    /**
     * Mehrere Auftragspositionen können einem Produkt zugeordnet werden.
     */
    @NotNull(message = "Pflichtangabe")
    @ManyToOne
    private Product product;


    /**
     * Konstruktoren.
     */


    public OrderItem() {
        this.shipmentItems = new ArrayList<>();
        this.actualQuantity = 0;
    }

    public OrderItem(Integer price, Integer orderedQuantity, Integer actualQuantity, List<ShipmentItem> shipmentItems, Product product) {
        this.price = price;
        this.orderedQuantity = orderedQuantity;
        this.actualQuantity = actualQuantity;
        this.shipmentItems = shipmentItems;
        this.product = product;
    }

    /**
     * Getter.
     */

    public Product getProduct() {
        return product;
    }

    public List<ShipmentItem> getShipmentItems() {
        return shipmentItems;
    }

    public Integer getActualQuantity() {
        return actualQuantity;
    }

    public Integer getOrderedQuantity() {
        return orderedQuantity;
    }

    public Integer getPrice() {
        return price;
    }

    public int getId() {
        return id;
    }

    /**
     * Setter.
     */

    public void setPrice(Integer price) {
        this.price = price;
    }
    public void setOrderedQuantity(Integer orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
    }
    public void setActualQuantity(Integer actualQuantity) {
        this.actualQuantity = actualQuantity;
    }
    public void setShipmentItems(List<ShipmentItem> shipmentItems) {this.shipmentItems = shipmentItems;}
    public void setProduct(Product product) {
        this.product = product;
    }


    /**
     * zusätzliche Hilfsmethoden.
     */


    /**
     * erhöht die IstMenge um die übergebene (zugewiesene) Menge.
     * @param quantity zugewiesene Menge.
     */
    public void increaseActualQuantity(Integer quantity) {this.actualQuantity += quantity;}

    /**
     * Versandpositionen verwalten (Hinzufügen/Entfernen).
     */

    public void addShipmentItem(ShipmentItem shipmentItem) {
        this.shipmentItems.add(shipmentItem);
    }
    public void removeShipmentItem(ShipmentItem shipmentItem) {
        this.shipmentItems.remove(shipmentItem);
    }

    /**
     * Schliesst eine Auftragsposition ab.
     */
    public void fulfill() {
        this.orderedQuantity = this.actualQuantity;
    }


    /**
     * prüft, ob eine Auftragsposition offen ist.
     *
     * @return Offene Auftragsposition: Auftragsposition."IstMenge" < Auftragsposition."SollMenge".
     */
    public boolean isUnfulfilled() {
        return this.actualQuantity < this.orderedQuantity;
    }


    /**
     * setzt SollMenge auf IstMenge.
     */
    public void synchronizeQuantities() {
        this.actualQuantity = this.orderedQuantity;
    }


    /**
     * hash & equal.
     */

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return id == orderItem.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }



}



