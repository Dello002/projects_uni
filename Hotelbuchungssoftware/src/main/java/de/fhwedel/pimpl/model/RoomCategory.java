package de.fhwedel.pimpl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name= "room_category")
public class RoomCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "cat_id")
    private Integer id;

    /**
     * Pflichtangaben.
     */
    @NotNull(message = "Pflichtangabe")
    @Column(unique = true, updatable=false, nullable = false)
    private String description;

    @NotNull(message = "Pflichtangabe")
    @Min(1)
    @Column(nullable = false)
    private Integer numberOfBeds = 1;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    @Column(nullable = false)
    private Integer nightlyPrice;

    @NotNull(message = "Pflichtangabe")
    @Min(0)
    @Column(nullable = false)
    private Integer minimumPreis; //Mindestpreis <= Übernachtungspreis.

    /**
     * Konstruktoren.
     */

    public RoomCategory(){}
    public RoomCategory (String description,Integer numberOfBeds,Integer nightlyPrice,Integer minimumPreis) {
        this.description  = description;
        this.numberOfBeds = numberOfBeds;
        this.nightlyPrice = nightlyPrice;
        this.minimumPreis = minimumPreis;
    }

    /**
     * Getter & Setter.
     */


    public Integer getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
    public Integer getNumberOfBeds() {
        return numberOfBeds;
    }
    public Integer getNightlyPrice() {
        return nightlyPrice;
    }
    public Integer getMinimumPreis() {
        return minimumPreis;
    }


    public void setDescription(String description) {
        this.description = description;
    }
    public void setNumberOfBeds(Integer numberOfBeds) {this.numberOfBeds = numberOfBeds;}
    public void setNightlyPrice(Integer nightlyPrice) {this.nightlyPrice = nightlyPrice;}



    public static List<RoomCategory> createCategories(){
        List<RoomCategory> cats = new ArrayList<>();
        //Ein Fall wo übernachtungspreis = minimumpreis
        cats.add(new RoomCategory("s",1,100,100));
        //Mindestpreis niedriger als Übernachtungspreis
        cats.add(new RoomCategory("luxus",2,250,200));
        // Standardzimmer mit Preis gleich Mindestpreis
        cats.add(new RoomCategory("Standard", 1, 80, 80));

        // Familienzimmer mit Mindestpreis unter dem Übernachtungspreis
        cats.add(new RoomCategory("Familie", 4, 180, 150));

        // Deluxe-Zimmer mit Preis gleich Mindestpreis
        cats.add(new RoomCategory("Deluxe", 2, 300, 300));

        // Suite mit Mindestpreis unter dem Übernachtungspreis
        cats.add(new RoomCategory("Suite", 3, 500, 450));

        // Einzelzimmer mit Preis gleich Mindestpreis
        cats.add(new RoomCategory("Einzel", 1, 70, 70));

        // Superior-Zimmer mit Mindestpreis unter dem Übernachtungspreis
        cats.add(new RoomCategory("Superior", 2, 220, 200));

        // Penthouse mit Preis gleich Mindestpreis
        cats.add(new RoomCategory("Penthouse", 5, 1000, 1000));

        // Doppelzimmer mit Mindestpreis unter dem Übernachtungspreis
        cats.add(new RoomCategory("Doppel", 2, 150, 130));

        // Economy-Zimmer mit Preis gleich Mindestpreis
        cats.add(new RoomCategory("Economy", 1, 60, 60));

        // King Suite mit Mindestpreis unter dem Übernachtungspreis
        cats.add(new RoomCategory("King Suite", 3, 600, 550));

        return cats;

    }

    //TODO: Frage Integritätsbedingung überprüfen hier oder gibt es dafür eine Annotation ?
    public void setMinimumPreis(Integer minimumPreis) {
        if(minimumPreis <= this.nightlyPrice){
            this.minimumPreis = minimumPreis;
        }else {
            throw new IllegalArgumentException("Minimumprice must be less or equal nightlyprice");
        }
    }

    @Override public String toString() {
        return "RoomCategory{" + "id=" + id + ", description='" + description + '\''
                + ", numberOfBeds=" + numberOfBeds + ", nightlyPrice=" + nightlyPrice
                + ", minimumPreis=" + minimumPreis + '}';
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RoomCategory that = (RoomCategory) o;
        return Objects.equals(id, that.id) && Objects.equals(description, that.description)
                && Objects.equals(numberOfBeds, that.numberOfBeds) && Objects.equals(nightlyPrice,
                that.nightlyPrice) && Objects.equals(minimumPreis, that.minimumPreis);
    }

    @Override public int hashCode() {
        return Objects.hash(id, description, numberOfBeds, nightlyPrice, minimumPreis);
    }



}
