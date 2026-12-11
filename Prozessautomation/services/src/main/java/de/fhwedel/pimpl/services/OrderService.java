package de.fhwedel.pimpl.services;

import de.fhwedel.pimpl.PrintHelper;
import de.fhwedel.pimpl.model.Product;
import de.fhwedel.pimpl.model.ShipmentItem;
import de.fhwedel.pimpl.model.order.DeliveryType;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.model.order.OrderItem;
import de.fhwedel.pimpl.model.order.Status;
import de.fhwedel.pimpl.repos.OrderRepo;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("${spring.data.rest.basePath}/orders")
public class OrderService {

    private OrderRepo order_repo;

    public OrderService(OrderRepo order_repo) {
        this.order_repo = order_repo;
    }


    /**
     * Auftrag abschliessen.
     *
     * @param order_id AuftragsID.
     */
    @PostMapping("/{order_id}/complete")
    public OrderResponse completeOrder(@PathVariable Integer order_id) {
        Order order = updateOrderStatus(order_id, Status.COMPLETED);
        OrderResponse response = convertToResponse(order);
        PrintHelper.print("#Auftrag(ID:" + order.getId() + ") abgeschlossen.\n" + response);
        return response;
    }


    /**
     * Auftrag stornieren.
     *
     * @param order_id AuftragsID.
     */
    @PostMapping("/{order_id}/cancel")
    public OrderResponse cancelOrder(@PathVariable Integer order_id) {
        Order order = updateOrderStatus(order_id, Status.CANCELLED);
        OrderResponse response = convertToResponse(order);
        PrintHelper.print("#Auftrag(ID:" + order.getId() + ") storniert.\n" + response);
        return response;
    }

    /**
     * Aktualisiert den Auftragsstatus.
     *
     * @param orderId AuftragID.
     * @param status  der neue Status.
     */
    public Order updateOrderStatus(Integer orderId, Status status) {
        Order order = order_repo.findById(orderId).orElseThrow(OrderNotFound::new);
        order.setStatus(status);
        return order_repo.save(order);

    }

    /**
     * Record zur Repräsentation eines Auftrags.
     *
     * @param orderId     AuftragsID.
     * @param orderNumber Auftragsnummer.
     * @param orderStatus Auftragsstatus.
     */
    public record OrderResponse(Integer orderId, String orderNumber, Status orderStatus) {
    }


    public OrderResponse convertToResponse(Order order) {
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getStatus());
    }


    /**
     * Zu einer gegebenen AuftragsID alle offenen (ist < soll) Auftragspositionen ermitteln.
     *
     * @param order_id AuftragsID.
     */
    @GetMapping("/{order_id}/unfulfilled2")
    public List<OrderItem> getUnFulfilledOrderItems(@PathVariable Integer order_id) {
        Order order = order_repo.findById(order_id).orElseThrow(OrderNotFound::new);
        return order.getUnfulfilledOrderItems();
    }


    @GetMapping("/{order_id}/unfulfilled")
    public List<OrderItemService.OrderItemResponse> getUnfulfilledOrderItems(@PathVariable Integer order_id) {
        Order order = order_repo.findById(order_id).orElseThrow(OrderNotFound::new);

        List<OrderItemService.OrderItemResponse> orderItems = new ArrayList<>();

        order.getUnfulfilledOrderItems().forEach(oItem -> {
            List<shipmentItemResponse> shipmentItems = new ArrayList<>();
            oItem.getShipmentItems().forEach(item -> {
                shipmentItems.add(new shipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber()));
            });

            orderItems.add(new OrderItemService.OrderItemResponse(oItem.getId(), oItem.getPrice(), oItem.getOrderedQuantity(),
                    oItem.getActualQuantity(), oItem.getProduct(), shipmentItems));
        });

        PrintHelper.print("#Alle offenen Auftragspositionen zu Auftrag(ID:" + order.getId() + "):\n" + orderItems);
        return orderItems;

    }


    @GetMapping("/{order_id}/orderItems")
    public List<OrderItemService.OrderItemResponse> getOrderItems(@PathVariable Integer order_id) {
        Order order = order_repo.findById(order_id).orElseThrow(OrderNotFound::new);
        List<OrderItemService.OrderItemResponse> orderItems = convertToOrderItemsResponse(order.getOrderItems());
        PrintHelper.print("#Alle offenen Auftragspositionen zu Auftrag(ID:" + order.getId() + "):\n" + orderItems);
        return orderItems;

    }

    List<OrderItemService.OrderItemResponse> convertToOrderItemsResponse(List<OrderItem> orderItems) {
        List<OrderItemService.OrderItemResponse> result = new ArrayList<>();

        orderItems.forEach(oItem -> {
            List<shipmentItemResponse> shipmentItems = new ArrayList<>();
            oItem.getShipmentItems().forEach(item -> {
                shipmentItems.add(new shipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber()));
            });

            result.add(new OrderItemService.OrderItemResponse(oItem.getId(), oItem.getPrice(), oItem.getOrderedQuantity(),
                    oItem.getActualQuantity(), oItem.getProduct(), shipmentItems));
        });

        return result;
    }


    //TODO Diese Variante verwenden und oder statt is Empty count nehmen


    /**
     * Zu einer gegebenen AuftragsID die Lieferungsart ermitteln.
     *
     * @param order_id AuftragsID.
     */
    @GetMapping("/{order_id}/deliveryType")
    public DeliveryTypeResponse getDeliveryType(@PathVariable Integer order_id) {
        Order order = order_repo.findById(order_id).orElseThrow(OrderNotFound::new);
        PrintHelper.print("#Lieferart zu Auftrag(ID:" + order.getId() + ") ermitteln: " + order.getDeliveryType());
        return new DeliveryTypeResponse(order.getDeliveryType());
    }

    /**
     * Record zur Repräsentation der Lieferart.
     *
     * @param deliveryType
     */
    public record DeliveryTypeResponse(DeliveryType deliveryType) {
    }


    /**
     * Zu einer gegebenen AuftragsID alle offenen Versandpositionen ermitteln.
     *
     * @param order_id AuftragsID.
     */
    @GetMapping("/{order_id}/unfulfilledShipmentItems")
    public List<shipmentItemResponse> getUnFulfilledShipmentItems(@PathVariable Integer order_id) {
        Order order = order_repo.findById(order_id).orElseThrow(OrderNotFound::new);
        //Offene Versandposition: Versandposition, die keinem Versandauftrag zugeordnet worden ist.
        List<ShipmentItem> unFulfilledShipmentItems = order.getShipmentItemList().stream().filter(shipmentItem -> shipmentItem.getShipmentOrderNumber() == null).toList();

        List<shipmentItemResponse> response = new ArrayList<>();

        unFulfilledShipmentItems.forEach(item -> response.add(new shipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber())));

        PrintHelper.print("#Alle offenen Versandpositionen zum Auftrag(ID:" + order_id + ") ermitteln:\n" + response);
        return response;
    }

    /**
     * Record zur Repräsentation der Versandposition.
     *
     * @param shipmentItemId      VersandpositionsID.
     * @param shipmentOrderNumber Versandauftragsnummer.
     */
    public record shipmentItemResponse(Integer shipmentItemId, Integer quantity, String shipmentOrderNumber) {
    }


    /**
     * Fehlerbehandlung.
     */
    public static class OrderNotFound extends RuntimeException {
    }

    @ExceptionHandler({OrderNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleOrderNotFound(Exception exc) {
        return exc.toString();
    }


}
