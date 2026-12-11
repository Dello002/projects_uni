package logic.state;

import logic.errors.Error;

/**
 * Repräsentiert das Ergebnis eines Ladevorgangs für einen Spielstand.
 * Enthält den geladenen Spielstand und mögliche Fehler.
 * @author Dalshad Ahmad.
 */
public record LoadResult(GameState gameState, Error error) {
    /**
     * Prüft, ob das Laden erfolgreich war.
     *
     * @return true, wenn kein Fehler aufgetreten ist, sonst false.
     */
    public boolean isSuccessful() {
        return error == Error.NONE;
    }

}
