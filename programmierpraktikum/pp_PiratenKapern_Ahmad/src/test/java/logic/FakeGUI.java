package logic;

import javafx.scene.paint.Color;
import logic.cards.CardType;
import logic.dice.DiceType;
import logic.interfaces.GUIConnector;
import logic.players.Player;
import logic.errors.Error;

import java.util.ArrayList;
import java.util.Map;

public class FakeGUI implements GUIConnector {
    @Override public void setCurrentPlayer(int idx) {

    }

    @Override public void blinkGameField() {

    }

    @Override public void updatePlayers(ArrayList<Player> players) {

    }

    @Override public void setCurrCard(CardType card) {

    }

    @Override public void clearAllFields() {

    }

    @Override public void setButtonsDisabled(boolean b) {

    }

    @Override public void setEvaluateBtnDisabled(boolean b) {

    }

    @Override public void setRollBtnDisabled(boolean b) {

    }

    @Override public void moveDiceToGameField(int diceIdx) {

    }

    @Override public void moveDiceToLockedField(int diceIdx) {

    }

    @Override public void moveDiceToSecuredField(int diceIdx) {

    }

    @Override public void alertDiceMinimum() {

    }

    @Override public void activateSkullIslandMode() {

    }

    @Override public void exitSkullIslandMode() {

    }

    @Override public void updateDice(int diceIdx, DiceType newType) {

    }

    @Override public void displayAllRolledDices(Map<Integer, DiceType> rolledDices) {

    }

    @Override public void clearGameField() {

    }

    @Override public void infoBoxSetText(String text) {

    }

    @Override public void markSkulls(int[] skulls, Color c) {

    }

    @Override public void resetEffects() {

    }

    @Override public void announceMagicWinner(String winner) {

    }

    @Override public void announceWinner(String winner, Integer points) {

    }

    @Override public void rollSkull(int diceIdx) {

    }

    @Override public void appendLogEntry(String message) {

    }

    @Override public void resetLog() {

    }

    @Override public void displayError(Error error) {

    }

    @Override public void close() {

    }

}
