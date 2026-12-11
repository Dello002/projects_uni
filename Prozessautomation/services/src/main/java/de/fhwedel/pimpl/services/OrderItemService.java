package de.fhwedel.pimpl.services;

import com.jayway.jsonpath.internal.function.numeric.Min;
import de.fhwedel.pimpl.PrintHelper;
import de.fhwedel.pimpl.model.Product;
import de.fhwedel.pimpl.model.ShipmentItem;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.model.order.OrderItem;
import de.fhwedel.pimpl.repos.OrderItemRepo;
import de.fhwedel.pimpl.repos.ProductRepo;
import de.fhwedel.pimpl.repos.ShipmentItemRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("${spring.data.rest.basePath}/orderItems")
public class OrderItemService {


    private final ShipmentItemRepo shipmentItemRepo;
    private final ProductRepo productRepo;
    private final OrderItemRepo orderItemRepo;

    @PersistenceContext
    private EntityManager em;

    public OrderItemService(OrderItemRepo orderItemRepo, ShipmentItemRepo shipmentItemRepo, ProductRepo productRepo) {
        this.orderItemRepo = orderItemRepo;
        this.shipmentItemRepo = shipmentItemRepo;
        this.productRepo = productRepo;
    }


    /**
     * Auftragsposition abschliessen.
     *
     * @param item_id ID der abzuschliessenden Auftragsposition.
     */
    @PostMapping("/{item_id}/fulfill")
    public OrderItemResponse fulfillOrderItem(@PathVariable Integer item_id) {
        OrderItem orderItem = orderItemRepo.findById(item_id).orElseThrow(OrderItemNotFound::new);
        //Auftragsposition."SollMenge" = Auftragsposition."IstMenge".
        orderItem.fulfill();
        orderItemRepo.save(orderItem);
        OrderItemResponse response = convertToResponse(orderItem);

        System.out.println("#Auftragsposition (ID:" + orderItem.getId() + ") abgeschlossen.\n" + response);
        return convertToResponse(orderItem);
    }


    /**
     * Alle offenen Auftragspositionen ermitteln.
     * Offene Auftragsposition: Auftragsposition."IstMenge" < Auftragsposition."SollMenge"
     *
     * @return Liste der offenen Auftragspositionen.
     */
    @GetMapping("/unfulfilled")
    public List<OrderItemResponse> getUnFulfilledOrderItems() {
        List<OrderItem> orderItems = orderItemRepo.findUnfulfilledOrderItems();
        Integer totalShipmentItems = orderItems.stream().mapToInt(orderItem -> orderItem.getShipmentItems().size()).sum();
        HashMap<Integer, List<OrderItem>> p = new HashMap<>();
        p.put(totalShipmentItems, orderItems);
        return convertToResponseList(orderItemRepo.findUnfulfilledOrderItems());
    }


    /**
     * Sollmenge der Auftragsposition auf IstMenge setzen.
     * (Multi-instance Sequential Loop)
     *
     * @param item_id ID der Auftragsposition.
     * @return Auftragsposition.
     */
    @PostMapping("/{item_id}/synchronize")
    public OrderItemResponse synchronizeQuantities(@PathVariable Integer item_id) {
        OrderItem orderItem = orderItemRepo.findById(item_id).orElseThrow(OrderItemNotFound::new);
        orderItem.synchronizeQuantities();
        orderItemRepo.save(orderItem);
        OrderItemResponse response = convertToResponse(orderItem);
        PrintHelper.print("#Auftragsposition (ID:" + orderItem.getId() + ") synchroniziert.\n" + response);
        return response;
    }

    /**
     * Sollmenge aller Auftragspositionen in der DB auf IstMenge setzen.
     *
     * @return Liste aller Auftragspositionen.
     */
    @PostMapping("/synchronize")
    public List<OrderItemResponse> synchronizeQuantities() {
        orderItemRepo.findAll().forEach(oi -> {
            oi.synchronizeQuantities();
            orderItemRepo.save(oi);
        });

        List<OrderItem> items = new ArrayList<>();
        orderItemRepo.findAll().forEach(items::add);
        return convertToResponseList(items);
    }


    /**
     * Lagerbestand zu (offenen) Auftragspositionen zuordnen.
     *
     * @param item_id ID der offenen Auftragsposition.
     * @return Auftragsposition nach Zuweisung von Lagerbestand.
     */
    @Transactional
    @PostMapping("/{item_id}/assignStock")
    public OrderItemResponse assignStockToOrderItem(@PathVariable Integer item_id) {
        //Item_Id = Id einer offenen Auftragsposition.
        //für alle offenen Auftragspositionen: => Lagerbestand den Auftragspositionen zuweisen.
        OrderItem orderItem = orderItemRepo.findById(item_id).orElseThrow(OrderItemNotFound::new);

        //Produkt mit Schreibsperre laden (Blockiert Parallelzugriffe auf dieselbe Produktzeile)
        Product product = productRepo.findById(orderItem.getProduct().getId()).orElseThrow();

        //Zugeordnete Menge: Auftragsposition."IstMenge" += Minimum(Artikel."Lagerbestand", Auftragsposition."SollMenge" - Auftragsposition."IstMenge").
        //Auftragsposition."IstMenge" 2 += Minimum(Artikel."Lagerbestand" 2, Auftragsposition."SollMenge" 3- 2 Auftragsposition."IstMenge" ).
        int assignedQuantity = Math.min(product.getStock(), orderItem.getOrderedQuantity() - orderItem.getActualQuantity());
        int oldActualQuantity = orderItem.getActualQuantity();
        orderItem.increaseActualQuantity(assignedQuantity);

        //Versandauftrag anlegen wenn Artikellagerbestand > 0
        //Ohne Zuweisung von Quantity BeanValidation da quantitiy nicht Null sein darf.
        ShipmentItem shipmentItem = new ShipmentItem(-1);
        if (product.getStock() > 0) {
            //Versandposition mit Menge= zugewiesene Menge anlegen.
            shipmentItem = new ShipmentItem(assignedQuantity); // quantitiy 1
            shipmentItem.setOrderItem(orderItem);
            //angelegte Versandposition in DB speichern.
            shipmentItemRepo.save(shipmentItem);
            em.flush(); //TODO
            //angelegte Versandposition der Auftragsposition hinzufügen.
            orderItem.addShipmentItem(shipmentItem);
        }


        //Artikelbestand um zugewiesene Menge reduzieren.
        int oldStock = product.getStock();
        product.decreaseStockBy(assignedQuantity);
        productRepo.save(product);
        orderItemRepo.save(orderItem);

        //Debug Ausgabe.
        PrintHelper.print(new AssignmentResult(assignedQuantity, oldActualQuantity, oldStock, orderItem, shipmentItem).toString());
        //System.out.println(new AssignmentResult(assignedQuantity, oldActualQuantity, oldStock, orderItem, shipmentItem));

        return convertToResponse(orderItem);

    }

    public record OrderItemResponse(Integer id, Integer price, Integer orderedQuantity, Integer actualQuantity,
                                    Product product, List<OrderService.shipmentItemResponse> shipmentItems) {
    }

    public OrderItemResponse convertToResponse(OrderItem oItem) {
        List<OrderService.shipmentItemResponse> shipmentItems = new ArrayList<>();
        oItem.getShipmentItems().forEach(item -> {
            shipmentItems.add(new OrderService.shipmentItemResponse(item.getId(), item.getQuantity(), item.getShipmentOrderNumber()));
        });

        return new OrderItemResponse(oItem.getId(), oItem.getPrice(), oItem.getOrderedQuantity(), oItem.getActualQuantity(), oItem.getProduct(), shipmentItems);

    }


    public List<OrderItemResponse> convertToResponseList(List<OrderItem> oItems) {
        List<OrderItemResponse> result = new ArrayList<>();
        oItems.forEach(oItem -> {
            result.add(convertToResponse(oItem));
        });

        return result;
    }

    /**
     * Ergebnis Record.
     *
     * @param assignedQuantity zugewiesene Menge.
     * @param orderItem        Auftragsposition.
     * @param shipmentItem     Versandposition.
     */
    public record AssignmentResult(int assignedQuantity, int oldActualQuantity, int oldStock, OrderItem orderItem,
                                   ShipmentItem shipmentItem) {


        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();

            // Kopfzeile mit ID und Status
            sb.append("#Lagerbestands einer offenen Auftragsposition zuordnen:\n");
            sb.append("AuftragsPosition(ID:").append(orderItem.getId()).append("): Status => ").append(orderItem.isUnfulfilled() ? "OFFEN" : "ABGESCHLOSSEN").append("\n");

            // Mengen + Preis
            sb.append("{ Zugewiesene Menge: +").append(assignedQuantity)
                    .append(", SollMenge: ").append(orderItem.getOrderedQuantity())
                    .append(", IstMenge(alt) : ").append(oldActualQuantity)
                    .append(", IstMenge: ").append(orderItem.getActualQuantity())
                    .append(", Preis: ").append(orderItem.getPrice()).append(" }").append("\n");
            //Produkt
            sb.append("Produkt:")
                    .append(orderItem.getProduct().toString())
                    .append(" {oldStock: ").append(oldStock).append("} ")
                    .append("\n");

            // Versandposition
            if (shipmentItem.getQuantity() > 0) {
                sb.append("VersandPosition angelegt? Ja\n");
                sb.append("Angelegte Versandposition: ").append(shipmentItem);
            } else {
                sb.append("VersandPosition angelegt? Nein");
            }


            return sb.toString();
        }

    }

    /**
     * Fehlerbehandlung.
     */
    public static class OrderItemNotFound extends RuntimeException {
    }

    @ExceptionHandler({OrderItemNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleOrderItemNotFound(Exception exc) {
        return exc.toString();
    }

}
