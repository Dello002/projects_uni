package de.fhwedel.pimpl.services;

import de.fhwedel.pimpl.PrintHelper;
import de.fhwedel.pimpl.model.ShipmentItem;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.repos.OrderRepo;
import de.fhwedel.pimpl.repos.ShipmentItemRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("${spring.data.rest.basePath}/shipmentItems")
public class ShipmentItemService {


    private final ShipmentItemRepo shipmentItemRepo;
    private final OrderRepo orderRepo;

    public ShipmentItemService(ShipmentItemRepo shipmentItemRepo, OrderRepo orderRepo) {
        this.shipmentItemRepo = shipmentItemRepo;
        this.orderRepo = orderRepo;

    }


    /**
     * Zu einem Auftrag alle neu angelegten Versandpositionen ermitteln, die noch keinem Versandsauftrag zugeordnet sind.
     *
     * @param order_id AuftragsID.
     * @return alle angelegten Versandpositionen.
     */
    @GetMapping("/{order_id}/getNewShipmentItems")
    public List<ShipmentItemResponse> getNewShipmentItems(@PathVariable Integer order_id) {
        List<ShipmentItemResponse> unassignedShipmentItems = new ArrayList<>();
        Order order = orderRepo.findById(order_id).orElseThrow(OrderService.OrderNotFound::new);

        order.getShipmentItemList().stream()
                .filter(si -> si.getShipmentOrderNumber() == null)
                .forEach(
                        item -> {
                            unassignedShipmentItems.add(new ShipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber()));
                        });

        PrintHelper.print("#Alle Offenen Versandaufträge zum Auftrag(ID:" + order_id + ") ermitteln:\n" + unassignedShipmentItems);
        return unassignedShipmentItems;
    }


    public static List<ShipmentItemResponse> convertToResponse(List<ShipmentItem> shipmentItems) {
        List<ShipmentItemResponse> result = new ArrayList<>();
        shipmentItems.forEach(item -> {
            result.add(new ShipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber()));
        });

        return result;
    }

    @GetMapping("/countNewShipmentItems")
    public List<ShipmentItem> countNewShipmentItems() {

        List<ShipmentItem> unassignedShipmentItems = new ArrayList<>();
        shipmentItemRepo.findAll().forEach(item -> {
            if (item.getShipmentOrderNumber() == null)
                unassignedShipmentItems.add(item);
        });

        return unassignedShipmentItems;
    }

    public record ShipmentItemCountResponse(Integer countNewShipmentItems) {
    }


    /**
     * Record zur Repräsentation einer Versandposition.
     *
     * @param shipmentItemId      VersandpositionsID.
     * @param quantity            Menge.
     * @param shipmentOrderNumber Versandauftragsnummer.
     */
    public record ShipmentItemResponse(Integer shipmentItemId, Integer quantity, String shipmentOrderNumber) {
    }

}
