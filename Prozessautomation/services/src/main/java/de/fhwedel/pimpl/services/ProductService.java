package de.fhwedel.pimpl.services;

import de.fhwedel.pimpl.PrintHelper;
import de.fhwedel.pimpl.model.Product;
import de.fhwedel.pimpl.repos.ProductRepo;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


@RestController
@RequestMapping("${spring.data.rest.basePath}/products")
public class ProductService {

    private final ProductRepo productRepo;

    public ProductService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }


    /**
     * erhöht den Lagerbestand für alle Produkte auf einmal.
     */
    @PostMapping("/increaseStock")
    public void increaseStock() {
        int increment = ThreadLocalRandom.current().nextInt(0, 11);

        List<StockChange> listOfStockChanges = new ArrayList<>();
        productRepo.findAll().forEach(product -> {
            product.increaseStock(increment);

            StockChange stockChange = new StockChange(product.getId(), product.getName(), product.getStock(), increment, product.getStock() + increment);
            listOfStockChanges.add(stockChange);
            productRepo.save(product);
        });

        StockChange.printHeader();
        listOfStockChanges.forEach(System.out::println); //Ausgabe soll übersichtlich sein.

    }


    /**
     * Erhöht den Lagerbestand eines Produktes um einen zufälligen Wert.
     * (Multi-instance Parallel Loop)
     *
     * @param product_id ID des Produktes.
     * @return Produkt.
     */

    @PostMapping("/{product_id}/increaseStock")
    public Product increaseStock(@PathVariable Integer product_id) {
        Product product = productRepo.findById(product_id).orElseThrow(ProductNotFound::new);
        int increment = ThreadLocalRandom.current().nextInt(0, 11); // 0 bis inkl. 10
        printStockChange(product, increment);
        product.increaseStock(increment);
        return productRepo.save(product);

    }

    /**
     * gibt die Bestandsänderung nach einer neuen Anlieferung aus.
     *
     * @param product   Produkt.
     * @param increment zuwachs.
     */

    public void printStockChange(Product product, int increment) {
        StockChange stockChange = new StockChange(product.getId(), product.getName(), product.getStock(), increment, product.getStock() + increment);
        //Debug Ausgabe.
        PrintHelper.printSectionStart();
        StockChange.printHeader();
        System.out.println(stockChange);
        PrintHelper.printSectionEnd();
    }

    /**
     * Record Objekt zur Repräsentation der Bestandsänderung.
     * Verwendung für die Debug-Ausgabe.
     *
     * @param id        ProduktID.
     * @param name      Produktbezeichnung.
     * @param oldStock  Alter Lagerbestand.
     * @param increment Zuwachs mit der aktuellen Lieferung.
     * @param newStock  Neuer Lagerbestand.
     */

    public record StockChange(int id, String name, int oldStock, int increment, int newStock) {

        @Override
        public String toString() {
            return String.format("%-5d %-15s %10d %+10d %10d", id, name, oldStock, increment, newStock);
        }

        public static void printHeader() {
            System.out.println("#Anlieferung: Lagerbestand wird angepasst!");
            System.out.printf("%-5s %-15s %10s %10s %10s%n", "ID", "Name", "Old", "Inc", "New");
            System.out.println("-----------------------------------------------------");
        }
    }


    /**
     * Fehlerbehandlung.
     */
    public static class ProductNotFound extends RuntimeException {
    }

    @ExceptionHandler({ProductNotFound.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleProductNotFound(Exception exc) {
        return exc.toString();
    }

}
