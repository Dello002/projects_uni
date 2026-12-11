package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.Guest;
import de.fhwedel.pimpl.model.Room;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Maske zur Suche und Verwaltung von Buchungen
 */

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("BookingManagement")
public class BookingManagementView extends Composite<Component> implements MainContextListener {

    private final ClientView clientView;
    private BookingSearchView bookingSearchView;
    private BookingView bookingView;

    private boolean isSupervisor = false;

    private VerticalLayout view;
    private Set<Consumer<Boolean>> listenersSupervisor = new HashSet<>();

    public void listenToSuperVisor(Consumer<Boolean> listener) {
        listenersSupervisor.add(listener);
    }

    //Button zur Aktivierung des SupervisorModes
    private Button activateSupervisorModeBtn = new Button("Supervisor-Mode", this::onActivateSuperVisorModeClick);
    //private DatePicker currentDate  = new DatePicker("Heute");

    private Set<Booking> confirmedBookings = new HashSet();


    public BookingManagementView(BookingSearchView bookingSearchView, BookingView bookingView, ClientView clientView) {

        this.bookingSearchView = bookingSearchView;
        this.bookingView = bookingView;
        //currentDate.setValue(LocalDate.now());
        //currentDate.addValueChangeListener(this::onCurrentDateChange);
        //Alle Control Button also Buchung anlegen, einchecken usw..
        //sperren bis ein Element ausgewählt wird.
        bookingView.configureControlButtons(false);
        //Die selektierte Buchung in BookingSearchView an die BookingView weiterleiten
        //Erst Bei Selektion Sperre für ControllButtons aufheben
        bookingSearchView.listenToSelect((b) -> {
                    bookingView.setBooking(Optional.of(b));
                    bookingView.configureControlButtons(true);
                }
        );


        //Beim Anklicken von Buchung bestätigen, wird ein neuer Listener gestartet
        //Dieser Listener lauscht auf das CurrentDate, sobald das Datum verändert wird
        //Muss geguckt werden ob es Buchungen gibt deren Frist abgelaufen ist.
        bookingView.listenToConfirm((b) -> {
                    System.out.println("BMV: listenToConfirm läuft" + b);
                    System.out.println("Datum verändern!");
                    //Jede bestätigte Buchung wird hier gespeichert
                    confirmedBookings.add(b);
                }
        );


        listenToCurrentDate(() -> {
            //Sobald sich das Datum verändert, wird überprüft
            //welche Buchungen abgelaufen sind und aufgelistet in
            //der SearchView
            bookingSearchView.checkExpiredBookings(confirmedBookings);

        });
        //Bei Veränderungen in BookingView wird die Tabelle aktuallisiert
        bookingView.listenToBookingChanges(bookingSearchView::searchAll);
        //Layout erstellen, Reihenfolge wichtig
        view = new VerticalLayout(activateSupervisorModeBtn, bookingSearchView, bookingView);
        this.clientView = clientView;
    }


    private void onActivateSuperVisorModeClick(ClickEvent<Button> buttonClickEvent) {
        ConfirmDialog dialog = new ConfirmDialog();

        // Setzen des Dialog-Headers und Textes basierend auf dem aktuellen Status
        if (isSupervisor) {
            dialog.setHeader("Supervisor-Modus Deaktivieren");
            dialog.setText("Wollen Sie wirklich den Supervisormodus deaktivieren?");
        } else {
            dialog.setHeader("Supervisor-Modus Aktivieren");
            dialog.setText("Wollen Sie wirklich den Supervisormodus aktivieren?");
        }

        // Hinzufügen von Bestätigungs- und Abbrechen-Buttons
        dialog.setConfirmText("OK");
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmButtonTheme(ButtonVariant.LUMO_PRIMARY.getVariantName());
        dialog.setCancelButtonTheme(ButtonVariant.LUMO_TERTIARY.getVariantName());

        dialog.addConfirmListener(event -> {
            // Modus wechseln
            this.isSupervisor = !isSupervisor;

            // Button-Aussehen anpassen
            activateSupervisorModeBtn.removeThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SUCCESS);
            if (isSupervisor) {
                bookingView.configureSupervisorMode(true);
                activateSupervisorModeBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
            } else {
                bookingView.configureSupervisorMode(false);
                activateSupervisorModeBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            }
        });

        dialog.open();
    }

    @Override
    protected Component initContent() {
        return view;
    }


    protected void setRoomPrice(Integer roomPrice) {
        bookingView.setRoomPrice(roomPrice);
    }

    protected void setScheduledArrival(LocalDate scheduledArrival) {
        bookingView.setScheduledArrival(scheduledArrival);
    }

    protected void setScheduledDeparture(LocalDate scheduledDeparture) {
        bookingView.setScheduledDeparture(scheduledDeparture);
    }

    protected void listenToBookingChanges(Runnable listener) {
        bookingView.listenToBookingChanges(listener);
    }

    protected void newBooking() {
        bookingView.newBooking();
    }


    public void setClient(Client client) {
        bookingView.setClient(client);
    }

    public void setGuests(Set<Guest> guests) {
        bookingView.setGuests(guests);
    }

    public void setRoom(Room room) {
        bookingView.setRoom(room);
    }

    public void setBooking(Booking booking) {
        bookingView.setBooking(Optional.of(booking));
    }


    protected void listenToAddGuest(Consumer<Booking> listener) {
        bookingView.listenToAddGuest(listener);
    }

    protected void listenToAddService(Consumer<Booking> listener) {
        bookingView.listenToAddService(listener);
    }


    protected void listenToNewBooking(Runnable listener) {
        bookingView.listenToNewBooking(listener);
    }

    protected Runnable listenersCurrentDate;

    protected void listenToCurrentDate(Runnable listener) {
        listenersCurrentDate = listener;
    }

    protected void updateCurrentDate(LocalDate currentDate) {
        bookingSearchView.setCurrentDate(currentDate);
        bookingView.setCurrentDate(currentDate);

        if (listenersCurrentDate != null) {
            listenersCurrentDate.run();
        }

    }


    @Override
    public void onCurrDateChanged(LocalDate newDate) {
        bookingView.setCurrentDate(newDate);
    }

    @Override
    public void onSupervisorModeChanged(boolean supervisorMode) {
        bookingView.updateSupervisorMode(supervisorMode);
    }


}
