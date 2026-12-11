package de.fhwedel.pimpl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;


@Entity
public class AdditionalServiceUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "usage_id")
    private Integer id;

    /**
     * Pflichtangaben.
     */

    @NotNull(message = "Pflichtangabe")
    @Min(1)
    private Integer usageAmount=1;
    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer price;
    @Column(updatable = false)
    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer vatRate = 19;
    @NotNull(message = "Pflichtangabe")
    private LocalDate date;

    /**
     * Beziehungen.
     */

    @ManyToOne
    private AdditionalService additionalService; //mehrere Inanspruchnahmen können einer Zusatzleistung zugeordnet werden.

    /**
     * Konstrukturen.
     */

    public AdditionalServiceUsage(){}

    public AdditionalServiceUsage(Integer usageAmount, Integer price, LocalDate  date, AdditionalService additionalService) {
        this.usageAmount = usageAmount;
        this.price = price;
        this.date = date;
        this.additionalService = additionalService;
    }


    /**
     * Getter und Setter.
     */

    public Integer getId() {
        return id;
    }
    public Integer getPrice() {return price;}
    public Integer getVatRate() {return vatRate;}
    public Integer getUsageAmount() {return usageAmount;}
    public LocalDate  getDate() {return date;}
    public AdditionalService getAdditionalService() {return additionalService;}


    public void setDate(LocalDate  date) {this.date = date;}
    public void setUsageAmount(Integer usageAmount) {this.usageAmount = usageAmount;}
    public void setVatRate(Integer vatRate){this.vatRate = vatRate;}
    public void setPrice(Integer price) {this.price = price;}
    public void setAdditionalService(AdditionalService additionalService) {this.additionalService = additionalService;}

    @Override public String toString() {
        return "AdditionalServiceUsage{" + "usageAmount=" + usageAmount + ", price=" + price
                + ", vatRate=" + vatRate + ", date=" + date + ", additionalService="
                + additionalService + '}';
    }
}
