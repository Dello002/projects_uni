package de.fhwedel.pimpl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Produkt.
 */
@Entity
public class Product {

    /**
     * Attribute.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "product_id")
    private Integer id;

    @NotNull(message = "Pflichtangabe")
    private String code;

    @NotNull(message = "Pflichtangabe")
    private String name;

    @NotNull(message = "Pflichtangabe")
    private Integer price;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer stock; //min 0


    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    /**
     * Konstruktoren.
     */

    public Product() {
    }

    public Product(Integer stock, Integer price, String name) {
        this(stock, price, name, null);
    }

    public Product(Integer stock, Integer price, String name, String code) {
        this.stock = stock;
        this.price = price;
        this.name = name;
        this.code = code == null ? generateProductCode() : code;
    }


    /**
     * Getter.
     */

    public Integer getId() {
        return id;
    }

    public Integer getStock() {
        return stock;
    }

    public Integer getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    /**
     * Setter.
     */

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Hilfsmethoden.
     */


    /**
     * Lagerbestand um die übergebene Menge dekrementieren.
     */

    public void decreaseStockBy(Integer amount) {
        this.stock -= amount;
    }


    /**
     * Generiert einen zufälligen Produktcode.
     *
     * @return Produktcode als String.
     */
    public String generateProductCode() {
        return "PRD" + String.format("%03d", COUNTER.getAndIncrement());
    }


    /**
     * Generiert einen zufälligen Produktnamen.
     *
     * @return Produktcode als String.
     */
    public static String generateProductName() {
        final String letters = "abcdefghijklmnopqrstuvwxyz";
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        char[] chars = new char[4];
        for (int i = 0; i < 4; i++) {
            chars[i] = letters.charAt(rnd.nextInt(letters.length()));
        }
        return new String(chars);
    }

    /**
     * generiert ein zufälliges Produkt.
     *
     * @return Produkt.
     */
    public static Product generateRandomProduct() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        return new Product(rnd.nextInt(0, 3), rnd.nextInt(1, 1000), generateProductName());
    }



    /**
     * erhöht den Lagerbestand für das aktuelle Produkt um einen zufälligen wert.
     */
    public void increaseStock(Integer increment) {
        this.stock += increment;
    }

    /**
     * hash & equals & toString.
     */

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id) && Objects.equals(code, product.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code);
    }


    @Override
    public String toString() {
        return "{id: " + id
                + ", code: " + code
                + ", name: " + name
                + ", price: " + price
                + ", stock: " + stock + "}";
    }

}
