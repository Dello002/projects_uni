package de.fhwedel.pimpl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
public class AdditionalService {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "service_id")
    private Integer id;

    /**
     * Pflichtangaben.
     */
    @NotNull(message = "Pflichtangabe")
    @Column(unique = true, updatable = false,nullable = false)
    private String description;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer price;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    private Integer vatRate = 19; //USt-Satz mit Default Wert 19.


    /**
     * Konstruktoren.
     */

    public AdditionalService(){}
    public AdditionalService(String description,  Integer price){
        this.description = description;
        this.price = price;
    }

    /**
     * Getter und Setter
     */


    public Integer getId() {
        return this.id;
    }


    public Integer getPrice() {
        return this.price;
    }

    public Integer getVatRate() {
        return this.vatRate;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description){
        this.description = description;
    }


    //hier keine Überprüfung auf != Null und > 0 notwendig
    //da Bean Validation oben
    public void setPrice(Integer price){
            this.price = price;
    }


    public void setVatRate(Integer vatRate){
        this.vatRate = vatRate;
    }

    @Override public String toString() {
        return description + '\'' + '}';
    }


    public static List<AdditionalService> createAdditionalServices (){
      return DEFAULTS;
    }


    private static final List<AdditionalService> DEFAULTS = List.of(
            new AdditionalService("Frühstück", 15),
            new AdditionalService("Parkplatz", 10),
            new AdditionalService("WLAN", 5),
            new AdditionalService("Flughafentransfer", 30),
            new AdditionalService("Zimmerservice", 25),
            new AdditionalService("Wellnesspaket", 50),
            new AdditionalService("Später Check-out", 20),
            new AdditionalService("Fitnessstudio-Zugang", 10),
            new AdditionalService("Minibar", 40),
            new AdditionalService("Wäscheservice", 15),
            new AdditionalService("Haustierfreundliches Zimmer", 20),
            new AdditionalService("Kinderbetreuung", 35)
    );
}
