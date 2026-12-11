package de.fhwedel.pimpl.model.order;

import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.ShipmentItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Auftrag.
 */

@Entity
@Table(name = "orders")
public class Order {

    /**
     * Auftragsattribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "order_id")
    private Integer id;

    @NotNull(message = "Pflichtangabe")
    private String orderNumber;

    @NotNull(message = "Pflichtangabe")
    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    @NotNull(message = "Pflichtangabe")
    @Enumerated(EnumType.STRING)
    private Status status; //Default: Status.IN_PROGRESS

    /**
     * Beziehungen zu anderen Entities.
     */

    /**
     * Ein Auftrag besteht aus mehreren Auftragspositionen.
     */
    @OneToMany(orphanRemoval = true, cascade = CascadeType.ALL)
    private List<OrderItem> orderItems;


    /**
     * Mehrere Aufträge zu einem Kunden.
     */
    @ManyToOne(cascade = CascadeType.ALL)
    private Client client;

    /**
     * Konstruktoren.
     */

    public Order() {
        this.deliveryType = DeliveryType.PARTIAL;
        this.status = Status.IN_PROGRESS;
        this.orderItems = new ArrayList<>();
        this.orderNumber = generateOrderNumber();
        this.client = null;
    }


    public Order(DeliveryType deliveryType, String orderNumber, Status status, List<OrderItem> orderItems) {
        super();
        this.deliveryType = deliveryType;
        this.status = status;
        this.orderItems = orderItems;
        this.orderNumber = orderNumber;
    }


    /**
     * Getter & Setter.
     */

    public String getOrderNumber() {
        return orderNumber;
    }

    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    public Status getStatus() {
        return status;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public Integer getId() {
        return id;
    }


    public void setDeliveryType(DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Client getClient() {
        return client;
    }

    /**
     * zusätzliche Hilfsmethoden.
     */


    /**
     * Auftragspositionen verwalten (Hinzufügen/Entfernen).
     */

    public void removeOrderItem(OrderItem orderItem) {
        this.orderItems.remove(orderItem);
    }

    public void addOrderItem(OrderItem orderItem) {
        this.orderItems.add(orderItem);
    }

    /**
     * liefert alle offenen Auftragspositionen zum Auftrag.
     *
     * @return alle offenen Auftragspositionen.
     */
    public List<OrderItem> getUnfulfilledOrderItems() {
        return this.orderItems.stream().filter(OrderItem::isUnfulfilled).collect(Collectors.toList());
    }

    /**
     * liefert alle Versandpostionen zum Auftrag.
     *
     * @return alle Versandpositionen.
     */
    public List<ShipmentItem> getShipmentItemList() {
        List<ShipmentItem> shipmentItemList = new ArrayList<>();
        //Jede Auftragsposition iterieren und Versandpositionen holen.
        orderItems.forEach(orderItem -> {
            shipmentItemList.addAll(orderItem.getShipmentItems());
        });
        return shipmentItemList;
    }

    /**
     * generiert eine zufällige Auftragsnummer mit dem präfix A.
     *
     * @return Auftragsnummer.
     */
    public static String generateOrderNumber() {
        int number = new Random().nextInt(1000); // 0–999
        return "A" + String.format("%03d", number);
    }


    /**
     * hash & equal.
     */


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderNumber, order.orderNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(orderNumber);
    }


}
