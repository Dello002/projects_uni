package de.fhwedel.pimpl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "room")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "room_id")
    private Integer id;

    /**
     * Pflichtangaben.
     */

    @NotNull(message = "Pflichtangabe")
    @Column(unique = true, updatable = false, nullable = false)
    private String roomNumber; //Sekundärschlüssel.


    /**
     * Beziehungen.
     */
    @NotNull
    @ManyToOne
    private RoomCategory roomCategory; //mehrere Zimmer können einer Zimmerkategorie zugeordnet werden.


    /**
     * Konstruktoren.
     */

    public Room() {}

    public Room (String roomNumber, RoomCategory roomCategory){
      this.roomNumber = roomNumber;
      this.roomCategory = roomCategory;
    }

    /**
     * Getter & Setter.
     */

    public Integer getId(){
        return this.id;
    }
    public RoomCategory getRoomCategory() {
        return roomCategory;
    }
    public String getRoomCategoryAsString(){
        return roomCategory.getDescription();
    }
    public String getRoomNumber(){
        return this.roomNumber;
    }

    public void setRoomCategory(RoomCategory roomCategory) {
        this.roomCategory = roomCategory;
    }
    public void setRoomNumber(String roomNumber){
        this.roomNumber = roomNumber;
    }


    @Override public String toString() {
        return "Room{" + "id=" + id + ", roomNumber='" + roomNumber + '\'' + ", roomCategory="
                + roomCategory + '}';
    }


    //TODO generateRoomnumber
}
