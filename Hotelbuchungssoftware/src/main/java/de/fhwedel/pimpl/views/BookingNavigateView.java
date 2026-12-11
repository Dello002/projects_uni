package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.Grid.SelectionMode;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Client;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("q")
public class BookingNavigateView extends Composite<Component> {
    //Ist in der ClientNavigation view
    private Grid<Booking> bookings = new Grid<>();
    private Optional<Booking> selectedBooking = Optional.empty();


    private VerticalLayout view;


    private Optional<Client> client = Optional.empty();

    private Set<Runnable> listenersNew = new HashSet<>();

    public void listenToNew(Runnable listener) {
        listenersNew.add(listener);
    }

    private void createBookingsGrid() {

        bookings.addColumn(Booking::getBookingNumber).setHeader("Buchungsnummer").setSortable(true);
        bookings.addColumn(Booking::getReservationDate).setHeader("Reservierungsdatum").setSortable(true);
        bookings.addColumn(Booking::getStatus).setHeader("Buchungsstatus").setSortable(true);
        bookings.addColumn(b -> b.getClient().getLastName()).setHeader("Kunde").setSortable(true);
        bookings.addColumn(Booking::getScheduledArrival).setHeader("Anreise-Soll");
        bookings.addColumn(Booking::getScheduledDeparture).setHeader("Abreise-Soll");
        bookings.addColumn(Booking::getComment).setHeader("Kommentar");
        bookings.addColumn(b -> b.getAdditionalServiceUsages() != null ? b.getAdditionalServiceUsages().size() : 0).setHeader("Zusatzleistung");
        bookings.addColumn(Booking::getLicensePlate).setHeader("Kfz-Kennzeichen");
        bookings.addColumn(Booking::getActualArrival).setHeader("Anreise-Ist");
        bookings.addColumn(Booking::getActualDeparture).setHeader("Abreise-Ist");

        bookings.setSelectionMode(SelectionMode.SINGLE);
        bookings.setHeight("300px");
        bookings.addItemDoubleClickListener(event -> showBooking(Optional.of(event.getItem())));

    }

    private Runnable listenerToSelectClient;

    private void listenToSelectClient(Runnable listener) {
        this.listenerToSelectClient = listener;
    }

    public BookingNavigateView() {

        createBookingsGrid();
        //Sobald ein neuer Client ausgewählt wird, werden seine Buchungen geladen!
        listenToSelectClient(() -> client.ifPresentOrElse(
                c -> bookings.setItems(DataProvider.ofCollection(c.getBookings())),
                () -> bookings.setItems(DataProvider.ofCollection(Collections.emptyList()))));
        view = new VerticalLayout(bookings);
    }

    protected Set<Consumer<Booking>> listenersShowBooking = new HashSet<>();

    protected void listenToShowBooking(Consumer<Booking> listener) {
        listenersShowBooking.add(listener);
    }

    private void showBooking(Optional<Booking> item) {
        listenersShowBooking.forEach(l -> l.accept(item.get()));
    }

    public void setClient(Optional<Client> c) {
        this.client = c;
        listenerToSelectClient.run();
    }

    public void selectBooking(Optional<Booking> booking) {
        this.selectedBooking = booking;
    }


    public void updateClientBookings() {
        client.ifPresentOrElse(
                c -> bookings.setItems(DataProvider.ofCollection(c.getBookings())),
                () -> bookings.setItems(DataProvider.ofCollection(Collections.emptyList())));
    }

    @Override
    protected Component initContent() {
        return view;
    }


    public Optional<Booking> getSelectedBooking() {
        return this.selectedBooking;
    }

}
