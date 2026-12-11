package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.repos.BookingRepo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("Buchungssuche")
public class BookingSearchView extends Composite<VerticalLayout> {

    private TextField searchBookingNumber = new TextField();
    private DatePicker searchDate = new DatePicker();
    private Button searchButton = new Button("Suchen", this::onSearchClick);

    private HorizontalLayout bookingSearchForm = new HorizontalLayout(searchBookingNumber, searchDate, searchButton);
    private Grid<Booking> bookings = new Grid<>();
    private Optional<Booking> selectedBooking = Optional.empty();
    private VerticalLayout view;

    private BookingRepo bookingRepo;


    protected Set<Runnable> listenersCurrentDate = new HashSet<>();
    private LocalDate currentDate = LocalDate.now();
    private Set<Booking> confirmedBookings = new HashSet<>();

    protected void listenToCurrentDate(Runnable listener) {
        listenersCurrentDate.add(listener);
    }


    //Wir erstellen Listener, damit andere Views auf bestimmte
    //Aktionen dieser Klasse lauschen und reagieren können
    //In diesem fall nutzen wir Set<Consumer<Booking>> Mit Consumer wollen wir lauschenden VIews
    //einen Paramter vom Typ Booking liefern siehe z.B. Klasse BookingmanagmenetView
    private Set<Consumer<Booking>> listenersSelect = new HashSet<>();

    //Mit dieser öffentlichen Methode können andere Views von außen auf Veränderungen in dieser
    //Klasse reagieren. z.B. in BookingManagmentView wird diese Methode genutzt, damit die aktuell
    //selektierte Buchung an die BookingView weitergeleitet wird.
    public void listenToSelect(Consumer<Booking> listener) {
        listenersSelect.add(listener);
    }

    private void setPlaceholders() {
        searchDate.setPlaceholder("Datum");
        searchBookingNumber.setPlaceholder("Buchungsnummer");
    }


    private void createBookingGrid() {

        //An sich werden diese Daten beim Auswahl einer Buchung schon gezeigt, :>
        bookings.addColumn(Booking::getBookingNumber).setHeader("BNr.").setSortable(true);

        bookings.addColumn(b -> b.getClient() != null ? b.getClient().getLastName() : "--").setHeader("Kunde").setSortable(true);
        //Neue Infos zur Buchung, !=null weil manchmal eingepflegte Buchungen keine Räume bzw. CLients haben
        bookings.addColumn(b -> b.getRoom() != null ? b.getRoom().getRoomNumber() : "--").setHeader("Zimmer");
        bookings.addColumn(b -> b.getRoom() != null ? b.getRoom().getRoomCategory().getDescription() : "--").setHeader("Kategorie");
        bookings.addColumn(b -> b.getGuests() != null ? b.getGuests().size() : "--").setHeader("Gäste");
        bookings.addColumn(b -> b.getAdditionalServiceUsages() != null ? b.getAdditionalServiceUsages().isEmpty() ? "Nein" : "Ja" : "--").setHeader("Extras");
        bookings.addColumn(Booking::getStatus).setHeader("Status").setSortable(true);

        bookings.addColumn(Booking::getReservationDate).setHeader("Reservierungsdatum").setSortable(true);
        bookings.addColumn(Booking::getScheduledArrival).setHeader("Anreise-Soll");
        bookings.addColumn(Booking::getScheduledDeparture).setHeader("Abreise-Soll");
        bookings.addColumn(Booking::getActualArrival).setHeader("Anreise-Ist");
        bookings.addColumn(Booking::getActualDeparture).setHeader("Abreise-Ist");
        bookings.addColumn(Booking::getComment).setHeader("Kommentar");
        bookings.addColumn(Booking::getLicensePlate).setHeader("Kfz-Kennzeichen");


        bookings.setSelectionMode(Grid.SelectionMode.SINGLE);
        bookings.setHeight("300px");
        bookings.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectBooking(event.getFirstSelectedItem());
        });

    }

    public BookingSearchView(BookingRepo bookingRepo) {
        this.bookingRepo = bookingRepo;
        setPlaceholders();
        createBookingGrid();
        view = new VerticalLayout(bookingSearchForm, bookings);
    }


    @Override
    protected VerticalLayout initContent() {
        return view;
    }


    public void selectBooking(Optional<Booking> booking) {
        //Alle Listener, die auf die select Aktion lauschen
        //mit listenToSelect.add((booking) -> (machen damit was sie wollen))
        // bekommen die ausgewählte Booking per Consumer mit
        booking.ifPresent(b -> listenersSelect.forEach(l -> l.accept(b)));
        this.selectedBooking = booking;

    }

    public Optional<Booking> getSelectedBooking() {
        return this.selectedBooking;
    }


    private void onSearchClick(ClickEvent<com.vaadin.flow.component.button.Button> event) {
        if (searchBookingNumber.getOptionalValue().isPresent()) {
            searchByBookingNumber(searchBookingNumber.getOptionalValue());
        } else if (searchDate.getOptionalValue().isPresent()) {
            searchByDate(searchDate.getOptionalValue());
        } else {
            searchAll();
        }
    }

    private void searchByBookingNumber(Optional<String> query) {
        List<Booking> items = query.map(str -> bookingRepo.findByBookingNumber(str)).orElse(Collections.emptyList());
        bookings.setItems(DataProvider.ofCollection(items));
    }

    private void searchByDate(Optional<LocalDate> query) {
        LocalDate date = query.get();
        List<Booking> allItems = new ArrayList<>(bookingRepo.findAll());
        //Anreise-Soll <= Datum && Abreise-Soll >= Datum TODO DONE
        // Anreise-Soll > Datum || Abreise-Soll < Datum löschen

        allItems.removeIf(b ->
                date.isBefore(b.getScheduledArrival())     //date < arrival
                || date.isAfter(b.getScheduledDeparture())); //date > departure
        bookings.setItems(DataProvider.ofCollection(allItems));
    }

    protected void searchAll() {
        bookings.setItems(DataProvider.ofCollection(bookingRepo.findAll()));
    }

    public void checkExpiredBookings(Set<Booking> confirmedBookings) {
        // this.confirmedBookings.add(booking);
        System.out.println("CONFIRMED BOOKINGS: " + confirmedBookings);
        List<Booking> expiredBookings = confirmedBookings.stream().filter(b -> b.getStatus().equals(
                Booking.ContractStatus.RESERVED) && currentDate.isAfter(b.getScheduledArrival().plusDays(1))).toList();

        System.out.println("CHECKEXPIREDBOOKING");
        System.out.println(expiredBookings);
        if (!expiredBookings.isEmpty()) {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.open();
            dialog.setHeader("Die Buchungsfrist ist für (" + expiredBookings.size() + ") Buchung/en abgelaufen!");
            dialog.setText("Diese Buchungen sind aufgelistet und sollten storniert werden!");
            bookings.setItems(expiredBookings);
        }


    }


    protected void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }
}
