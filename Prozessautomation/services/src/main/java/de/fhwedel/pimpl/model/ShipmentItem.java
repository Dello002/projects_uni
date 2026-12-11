package de.fhwedel.pimpl.model;

import de.fhwedel.pimpl.model.order.OrderItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Versandposition.
 */
@Entity
public class ShipmentItem {

    /**
     * Attribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "shipmentItem_id")
    private Integer id;

    @NotNull(message = "Pflichtangabe")
    @Min(1)
    private Integer quantity; //mind 1

    /**
     * Beziehungen zu anderen Entities.
     */

    /**
     * Eine Versandposition kann mehreren Auftragspositionen zugeordnet werden.
     */
    @ManyToOne
    private OrderItem orderItem;//entfernen


    /**
     * Versandauftragsnummer.
     */
    private String shipmentOrderNumber;


    /**
     * Konstruktoren.
     */

    public ShipmentItem() {
    }

    public ShipmentItem(Integer quantity) {
        this.quantity = quantity;
    }


    /**
     * Getter & Setter.
     */


    public Integer getQuantity() {
        return quantity;
    }

    public String getShipmentOrderNumber() {
        return shipmentOrderNumber;
    }


    public Integer getId() {
        return id;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }


    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setShipmentOrderNumber(String shipmentOrderNumber) {
        this.shipmentOrderNumber = shipmentOrderNumber;
    }


    /**
     * hash & equal & toString.
     */


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ShipmentItem that = (ShipmentItem) o;
        return Objects.equals(id, that.id) && Objects.equals(quantity, that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, quantity);
    }

    @Override
    public String toString() {
        return id + "." + "{vPos:" + id
                + ", aPos:" + orderItem.getId()
                + ", Inhalt: " + quantity + "X " + orderItem.getProduct().getName()
                + "}";
    }


}
