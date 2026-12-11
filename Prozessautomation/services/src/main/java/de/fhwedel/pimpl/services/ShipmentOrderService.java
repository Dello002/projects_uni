package de.fhwedel.pimpl.services;

import de.fhwedel.pimpl.PrintHelper;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.ShipmentItem;
import de.fhwedel.pimpl.model.ShipmentOrder;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.repos.ClientRepo;
import de.fhwedel.pimpl.repos.OrderRepo;
import de.fhwedel.pimpl.repos.ShipmentItemRepo;
import de.fhwedel.pimpl.repos.ShipmentOrderRepo;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("${spring.data.rest.basePath}/shipmentOrders")
public class ShipmentOrderService {

    private final ShipmentOrderRepo shipmentOrderRepo;

    private final ShipmentItemRepo shipmentItemRepo;

    private final ClientRepo clientRepo;
    private final OrderRepo orderRepo;

    public ShipmentOrderService(ShipmentOrderRepo shipmentOrderRepo, ClientRepo clientRepo, ShipmentItemRepo shipmentItemRepo, OrderRepo orderRepo) {
        this.shipmentOrderRepo = shipmentOrderRepo;
        this.clientRepo = clientRepo;
        this.shipmentItemRepo = shipmentItemRepo;
        this.orderRepo = orderRepo;
    }


    /**
     *
     */
    @GetMapping("/all")
    public List<ShipmentOrdersResponse> getAllShipmentOrders() {
        List<ShipmentOrder> shipmentOrders = shipmentOrderRepo.findAll();
        return convertToResponseList(shipmentOrders);
    }

    public record ShipmentOrdersResponse(Integer id, String shipmentOrderNumber, String trackingNumber,
                                         ClientService.ClientResponse client,
                                         List<ShipmentItemService.ShipmentItemResponse> shipmentItems) {
    }


    public List<ShipmentOrdersResponse> convertToResponseList(List<ShipmentOrder> shipmentOrders) {
        List<ShipmentOrdersResponse> result = new ArrayList<>();
        shipmentOrders.forEach(shipmentOrder -> {
            result.add(convertToResponse(shipmentOrder));
        });
        return result;
    }


    public static ShipmentOrdersResponse convertToResponse(ShipmentOrder shipmentOrder) {
        List<ShipmentItemService.ShipmentItemResponse> shipmentItems = ShipmentItemService.convertToResponse(shipmentOrder.getShipmentItems());
        ClientService.ClientResponse clientResponse = ClientService.convertToResponse(shipmentOrder.getClient());
        return new ShipmentOrdersResponse(shipmentOrder.getId(), shipmentOrder.getShipmentOrderNumber(), shipmentOrder.getTrackingNumber(), clientResponse, shipmentItems);
    }

    /**
     * Erfasste Trackingnummer für den Versandauftrag setzen.
     * Versandauftrag."Trackingnummer" = <erfasste Trackingnummer>
     *
     * @param shipmentOrderId ID des Versandauftrags.
     * @param trackingNumber  erfasste TrackingNummer.
     * @return Versandauftrag.
     */
    @PostMapping("/{shipmentOrderId}/setTrackingNumber")
    public ShipmentOrdersResponse setTrackingNumber(@PathVariable Integer shipmentOrderId, @RequestParam("tNr") String trackingNumber) {
        ShipmentOrder shipmentOrder = shipmentOrderRepo.findById(shipmentOrderId).orElseThrow(ShipmentOrderNotFound::new);
        shipmentOrder.setTrackingNumber(trackingNumber);
        shipmentOrderRepo.save(shipmentOrder);
        ShipmentOrdersResponse response = convertToResponse(shipmentOrderRepo.save(shipmentOrder));
        PrintHelper.print("#Erfasste Trackingnummer(" + trackingNumber + ") für Auftrag(ID:" + shipmentOrderId + ") setzen.\n" + response);
        return response;
    }


    /**
     * legt einen neuen Versandauftrag für einen Kunden an.
     *
     * @param clientId ID des Kunden.
     * @return neuer Versandauftrag.
     */
    @PostMapping("/addNewShipmentOrder")
    public ShipmentOrderResponse addNewShipmentOrder(@RequestParam("cid") Integer clientId, @RequestParam("oid") Integer orderId) {
        Client client = clientRepo.findById(clientId).orElseThrow(ClientNotFound::new);
        Order order = orderRepo.findById(orderId).orElseThrow(OrderService.OrderNotFound::new);

        ShipmentOrder shipmentOrder = new ShipmentOrder(client);
        //flush um ID zu holen.
        shipmentOrderRepo.saveAndFlush(shipmentOrder);
        shipmentOrder.setShipmentOrderNumber(order.getOrderNumber());
        client.addShipmentOrder(shipmentOrder);
        shipmentOrderRepo.save(shipmentOrder);
        PrintHelper.print("#Neuen Versandauftrag anlegen: (KundenID: " + clientId + ", AuftragsID: " + orderId + ")\n" + convertToResponse(shipmentOrder));
        return new ShipmentOrderResponse(shipmentOrder.getId());
    }


    /**
     * Record zur Repräsentation der Versandsposition.
     *
     * @param shipmentOrderId
     */
    public record ShipmentOrderResponse(Integer shipmentOrderId) {
    }


    /**
     * Einem Versandauftrag eine neue Versandposition hinzufügen.
     * (Parallel Multi Loop)
     *
     * @param shipmentOrderId ID des Versandauftrags.
     * @param shipmentItemId  ID der Versandposition.
     */
    @PostMapping("/{shipmentOrderId}/addNewShipmentItem")
    public ShipmentItemService.ShipmentItemResponse addNewShipmentItem(@PathVariable Integer shipmentOrderId, @RequestParam("shipmentItemId") Integer shipmentItemId) {

        ShipmentOrder shipmentOrder = shipmentOrderRepo.findById(shipmentOrderId).orElseThrow(ShipmentOrderNotFound::new);
        ShipmentItem shipmentItem = shipmentItemRepo.findById(shipmentItemId).orElseThrow();
        shipmentOrder.addShipmentItem(shipmentItem);
        shipmentItem.setShipmentOrderNumber(shipmentOrder.getShipmentOrderNumber());

        shipmentOrderRepo.save(shipmentOrder);
        shipmentItemRepo.save(shipmentItem);
        ShipmentItemService.ShipmentItemResponse response =
                new ShipmentItemService.ShipmentItemResponse(shipmentItem.getId(), shipmentItem.getQuantity(), shipmentItem.getShipmentOrderNumber());

        PrintHelper.print("#Versandposition (ID:" + shipmentItemId + ") dem Versandauftrag (" + shipmentOrderId + ") zugeordnet.\n" + response);
        return response;
    }


    /**
     * loggt die Versandankündigung zu einem Versandauftrag.
     *
     * @param shipmentOrderId ID des Versandauftrags.
     */
    @PostMapping("/{shipmentOrderId}/log")
    public void logShipmentOrder(@PathVariable Integer shipmentOrderId) {

        ShipmentOrder shipmentOrder = shipmentOrderRepo.findById(shipmentOrderId).orElseThrow(ShipmentOrderNotFound::new);

        // Für die Versandankündigung sind hierbei alle Daten
        //des beteiligten Versandauftrags (Kundendaten, Versandauftragsdaten,
        //Versandpositionsdaten wie Artikel und Menge, jeweilige Auftragspositionen) in gut
        //lesbarer Form auszugeben.
        StringBuilder sb = new StringBuilder();

        sb.append("#Versandankündigung:\n");
        sb.append("Versandauftragsdaten\n");
        sb.append("1.AuftragsID: ").append(shipmentOrder.getId()).append('\n');
        sb.append("2.Auftragsnummer: ").append(shipmentOrder.getShipmentOrderNumber()).append('\n');
        sb.append("3.Trackingnummer: ").append(shipmentOrder.getTrackingNumber()).append('\n');

        sb.append("4.Kundendaten:\n");
        sb.append(shipmentOrder.getClient().toString()).append('\n');

        sb.append("5.Versandpositionen:\n");
        if (shipmentOrder.getShipmentItems() == null || shipmentOrder.getShipmentItems().isEmpty()) {
            sb.append("Keine Versandpositionen zugeordnet.");
        } else {
            for (ShipmentItem item : shipmentOrder.getShipmentItems()) {
                sb.append(item.toString()).append('\n');
            }
        }

        PrintHelper.print(sb.toString());

    }


    /**
     * Fehlerklassen
     */


    @ExceptionHandler({ShipmentOrderNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleShipmentOrderNotFound(Exception exc) {
        return exc.toString();
    }


    @ExceptionHandler({ClientNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleClientNotFound(Exception exc) {
        return exc.toString();
    }


    public static class ShipmentOrderNotFound extends RuntimeException {
    }

    public static class ClientNotFound extends RuntimeException {
    }
}
