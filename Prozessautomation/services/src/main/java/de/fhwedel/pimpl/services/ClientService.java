package de.fhwedel.pimpl.services;


import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.order.Order;
import de.fhwedel.pimpl.repos.ClientRepo;
import de.fhwedel.pimpl.repos.OrderItemRepo;
import de.fhwedel.pimpl.repos.OrderRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${spring.data.rest.basePath}/clients")
public class ClientService {
    private OrderRepo orderRepo;

    public ClientService(OrderRepo orderRepo) {
        this.orderRepo = orderRepo;
    }

    /**
     * Ermittelt zu einem übergebenen AuftragsID den Kunden.
     * @param orderID AuftragsID.
     * @return Kunde.
     */
    @GetMapping("/getClient")
    public ClientResponse getClient(@RequestParam("oid") Integer orderID) {
        Order order = orderRepo.findById(orderID).orElseThrow(OrderService.OrderNotFound::new);
        return convertToResponse(order.getClient());
    }

    /**
     * Record zur Repräsentation eines Kunden.
     * @param cid KundenID.
     * @param name Kundennamen.
     * @param address Kundenadresse (zusammengesetzt).
     */
    public record ClientResponse(Integer cid, String name, String address) {
    }


    /**
     * Konvertiert ein Kundenobjekt in ein ResponseObjekt.
     * @param client Kundenobjekt.
     * @return ResponseObjekt für Kunde.
     */
    public static ClientResponse convertToResponse(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getStreet() + "," + client.getZip() + " " + client.getCity());
    }
}
