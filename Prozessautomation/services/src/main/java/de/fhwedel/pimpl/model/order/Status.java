package de.fhwedel.pimpl.model.order;

/**
 * Enum zur Repräsentation des Auftragsstatus.
 */
public enum Status {
    /**
     * Ausführung.
     */
    IN_PROGRESS,
    /**
     * Storniert.
     */
    CANCELLED,
    /**
     * Abgeschlossen.
     */
    COMPLETED;

}
