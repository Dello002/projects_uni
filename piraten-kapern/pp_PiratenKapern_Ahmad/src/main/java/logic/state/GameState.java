package logic.state;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import logic.dice.Dice;
import logic.dice.DiceType;
import logic.errors.Error;
import logic.players.Player;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Repräsentiert den Zustand eines laufenden Spiels.
 *
 * @author Dalshad Ahmad.
 */
public class GameState {
    /**
     * Index des aktuellen Spielers.
     */
    private final int currPlayer;
    /**
     * Liste der Spieler im Spiel.
     */
    private final List<Player> players;
    /**
     * Kartenstapel, gespeichert als Zahlenwerte.
     */
    private final List<Integer> deck;
    /**
     * Gespeicherte Erstwürfe der Spieler.
     */
    private final List<List<Integer>> castsOfDice;

    /**
     * Erstellt einen neuen Spielzustand mit den angegebenen Parametern.
     *
     * @param currPlayer  Der Index des aktuellen Spielers.
     * @param players     Die Liste der Spieler.
     * @param deck        Der Kartenstapel als Liste von Zahlenwerten.
     * @param castsOfDice Die gespeicherten Erstwürfe.
     */
    public GameState(int currPlayer, List<Player> players, List<Integer> deck,
            List<List<Integer>> castsOfDice) {
        this.currPlayer = currPlayer;
        this.players = players;
        this.deck = deck;
        this.castsOfDice = castsOfDice;

    }

    /**
     * Gibt den Index des aktuellen Spielers zurück.
     *
     * @return Der Index des aktuellen Spielers.
     */
    public int getCurrPlayer() {
        return currPlayer;
    }

    /**
     * Gibt die Liste der Spieler zurück.
     *
     * @return Eine Liste der Spieler.
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Gibt den Kartenstapel zurück.
     *
     * @return Eine Liste mit den Kartenwerten.
     */
    public List<Integer> getDeck() {
        return deck;
    }

    /**
     * Gibt die gespeicherten Würfelergebnisse als Liste von Erstwürfen zurück.
     *
     * @return Eine Liste von Würfelergebnissen, konvertiert in Dice-Objekte.
     */
    public List<List<Dice>> getCastsOfDice() {
        if (castsOfDice != null) {
            return castsOfDice.stream()
                    .map(diceArray -> diceArray.stream().map(i -> new Dice(DiceType.values()[i]))
                            .collect(Collectors.toList())).collect(Collectors.toList());
        }

        return null;
    }

    /**
     * Gibt die gespeicherten Würfelergebnisse als Liste von Integer-Listen zurück.
     *
     * @return Eine Liste von Würfelergebnissen als Integer-Werte.
     */
    public List<List<Integer>> getCastsOfDiceInt() {
        return this.castsOfDice;
    }

    /**
     * Speichert den aktuellen Spielstand in einer JSON-Datei.
     *
     * @param file Die Datei, in der der Spielstand gespeichert werden soll.
     * @return Ein Error Wert, der den Speichervorgang beschreibt.
     */
    public Error saveGameState(File file) {
        if (file == null) {
            //Keine Datei ausgewählt.
            return Error.FILE_NOT_PROVIDED;
        }
        Gson gson = new Gson();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file),
                StandardCharsets.UTF_8)) {
            gson.toJson(this, writer);
        } catch (IOException e) {
            return Error.SAVE_FAILED;
        }

        return Error.NONE;

    }

    /**
     * Lädt einen Spielstand aus einer JSON-Datei.
     *
     * @param file Die Datei, aus der der Spielstand geladen werden soll.
     * @return Ein LoadResult-Objekt mit dem geladenen Spielzustand und einem Fehlerstatus.
     */

    public static LoadResult loadGameState(File file) {
        if (file == null) {
            return new LoadResult(null, Error.FILE_NOT_PROVIDED);
        }
        Gson gson = new Gson();
        try (Reader reader = new InputStreamReader(new FileInputStream(file),
                StandardCharsets.UTF_8)) {
            //Spielstand einlesen.
            GameState state = gson.fromJson(reader, GameState.class);
            //Spielstand validieren.
            Error error = GameStateValidator.validateGameState(state);
            if (error != Error.NONE) {
                return new LoadResult(null, error);
            }
            return new LoadResult(state, error);

        } catch (JsonParseException e) {
            return new LoadResult(null, Error.INVALID_JSON_FILE);
        } catch (IOException e) {
            return new LoadResult(null, Error.FILE_LOAD_ERROR);
        }
    }

}







