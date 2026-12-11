package de.fhwedel.pimpl.views;

import java.time.LocalDate;

public interface MainContextListener {
    default void onCurrDateChanged(LocalDate newDate) {}
    default void onSupervisorModeChanged(boolean supervisorMode) {}
}
