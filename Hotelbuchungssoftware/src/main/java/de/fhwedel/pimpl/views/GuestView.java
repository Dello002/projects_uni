package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.*;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyId;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Guest;
import de.fhwedel.pimpl.repos.BookingRepo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import de.fhwedel.pimpl.repos.GuestRepo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("guest")
public class GuestView extends Composite<Component> implements MainContextListener {


    private Optional<Guest> guest = Optional.empty();
    private Optional<Booking> booking;


    private Binder<Guest> binder = new BeanValidationBinder<>(Guest.class);

    /**
     * Repos.
     */
    private GuestRepo guestRepo;
    private BookingRepo bookingRepo;

    private boolean isSupervisor = false;

    private VerticalLayout view;


    private boolean isInEditMode = false;

    //GuestForm
    @PropertyId("firstName")
    private TextField firstName = new TextField();

    @PropertyId("lastName")
    private TextField lastName = new TextField();

    @PropertyId("dateOfBirth")
    private DatePicker dateOfBirth = new DatePicker();

    @PropertyId("checkedIn")
    private DatePicker checkedIn = new DatePicker();

    @PropertyId("checkedOut")
    private DatePicker checkedOut = new DatePicker();

    private TextField bookingNumber = new TextField();
    //GuestForm
    private FormLayout guestForm = new FormLayout();


    /**
     * Buttons.
     */
    private Button newGuestBtn = new Button("Neuer Gast", this::onNewGuestBtnClick);

    private Button editGuestBtn = new Button("Gast bearbeiten", this::onEditGuestBtnClick);

    private Button checkInGuestBtn = new Button("Gast Einchecken", this::onCheckInGuestBtnClick);

    private Button checkOutGuestBtn = new Button("Gast Auschecken", this::onCheckOutGuestBtnClick);

    private Button saveGuestBtn = new Button("Gast speichern", this::onSaveGuestBtnClick);


    private Button deleteGuestBtn = new Button("Gast löschen", this::onDeleteBtnClick);

    private void onDeleteBtnClick(ClickEvent<Button> buttonClickEvent) {
        // Buchung über Buchungsnummer laden
        Optional<Booking> opt = bookingNumber.getOptionalValue()
                .filter(bnr -> !bnr.isBlank())
                .flatMap(bnr -> bookingRepo.findByBookingNumberIs(bnr));

        if (opt.isEmpty()) {
            notifyError("Bitte eine gültige Buchung auswählen (Buchungsnummer fehlt/ungültig).");
            return;
        }

        Booking b = opt.get();

        // Erlaubnis: normal bis inkl. Eingecheckt, Supervisor bis inkl. Ausgecheckt
        boolean allowed = isSupervisor
                ? b.getStatus().compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0
                : b.getStatus().compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;

        if (allowed) {
            guest.ifPresent(c -> {
                Dialog d = new Dialog();
                d.setCloseOnEsc(true);
                d.add(new Text("Gast wirklich löschen?"));
                d.add(new HorizontalLayout(new Button("Ja, wirklich", ev -> {
                    d.close();


                    b.removeGuest(guest.get());
                    bookingRepo.save(b);

                    guestRepo.delete(c);

                    setGuest(Optional.empty());
                    searchAll();
                    //
                    // listenersDelete.forEach(Runnable::run);
                }), new Button("Oops, lieber doch nicht", ev -> d.close())));
                d.open();
            });
        } else {
            notifyError(isSupervisor
                    ? "Löschen nicht erlaubt: Für SuperVisor nur bis einschließlich 'Ausgecheckt' erlaubt!"
                    : "Löschen nicht erlaubt: Für Normaluser nur bis einschließlich 'Eingecheckt' erlaubt!");
        }

    }

    //Aktuelles Datum setzen
    private LocalDate currentDate = LocalDate.now();


    //Suchbereich
    private TextField bookingNumberField = new TextField();
    private TextField firstNameField = new TextField();
    private DatePicker dateOfBirthField = new DatePicker();

    //Grid
    private Grid<Guest> guests = new Grid<>();

    //Suchbutton
    private Button searchBtn = new Button("Suchen", this::onSearchBtnClick);

    private Button resetBtn = new Button("Zurück", this::onResetBtnClick);
    private List<Button> allGuestControlButtons = new ArrayList<>(List.of(newGuestBtn, editGuestBtn, checkInGuestBtn, checkOutGuestBtn, saveGuestBtn, resetBtn));
    private HorizontalLayout guestControls = new HorizontalLayout(newGuestBtn, editGuestBtn, checkInGuestBtn, checkOutGuestBtn, saveGuestBtn, resetBtn, deleteGuestBtn);


    //Searchbar
    private HorizontalLayout searchBar = new HorizontalLayout(bookingNumberField, firstNameField, dateOfBirthField, searchBtn);

    //FormItems, die im Supervisormodus enabled werden müssen
    FormLayout.FormItem checkedInItem;
    FormLayout.FormItem checkedOutItem;
    FormLayout.FormItem bookingNumberItem;
    FormLayout.FormItem firstNameItem;
    FormLayout.FormItem dateOfBirthItem;
    FormLayout.FormItem lastNameItem;

    private void createGuestForm() {

        firstName.setClearButtonVisible(true);
        lastName.setClearButtonVisible(true);
        guestForm.setWidthFull();
        guestForm.getStyle().set("max-width", "1000"); // begrenzen ohne CSS-Datei
        guestForm.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("350px", 2));

        H4 basics = new H4("Persönliche Daten:");
        guestForm.add(basics);
        guestForm.setColspan(basics, 2);


        firstNameItem = guestForm.addFormItem(firstName, "Vorname");
        lastNameItem = guestForm.addFormItem(lastName, "Nachname");
        dateOfBirthItem = guestForm.addFormItem(dateOfBirth, "Geburtsdatum");

        guestForm.setColspan(dateOfBirthItem, 2);
        guestForm.add(new Hr());
        guestForm.add(new Hr());
        H4 h2 = new H4("Buchungsdaten:");
        guestForm.add(h2);
        guestForm.setColspan(h2, 2);

        checkedInItem = guestForm.addFormItem(checkedIn, "Eingecheckt");
        checkedOutItem = guestForm.addFormItem(checkedOut, "Ausgecheckt");
        bookingNumberItem = guestForm.addFormItem(bookingNumber, "Buchungsnummer");

        //Wenn ein Gast gewählt wurde, werden seine Daten in der Form angezeigt
        guestForm.getChildren().forEach(c -> c.getElement().setEnabled(false));
    }


    private void createGuestGrid() {
        guests.addColumn(Guest::getFirstName).setHeader("Vorname").setSortable(true);
        guests.addColumn(Guest::getLastName).setHeader("Nachname").setSortable(true);
        guests.addColumn(Guest::getDateOfBirth).setHeader("Geburtsdatum").setSortable(true);
        guests.addColumn(Guest::getCheckedIn).setHeader("Eingecheckt").setSortable(true);
        guests.addColumn(Guest::getCheckedOut).setHeader("Ausgecheckt").setSortable(true);
        guests.addColumn(g -> g.getBooking() != null ? g.getBooking().getBookingNumber() : "--").setHeader("Buchungsnummer").setSortable(true);
        guests.addColumn(g -> g.getBooking() != null ? g.getBooking().getRoom() != null ? g.getBooking().getRoom().getRoomNumber() : "--" : "--").setHeader("Zimmer");
        guests.addColumn(g -> g.getBooking() != null ? g.getBooking().getRoom() != null ? g.getBooking().getRoom().getRoomCategory().getNumberOfBeds() : "--" : "--").setHeader("Bettanzahl");

        guests.setSelectionMode(Grid.SelectionMode.SINGLE);
        guests.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectGuest(event.getFirstSelectedItem());
        });


    }

    private void selectGuest(Optional<Guest> selectedGuest) {
        this.guest = selectedGuest;
        setGuest(selectedGuest);
        saveGuestBtn.setEnabled(false);
        refreshControls();
        //Buchungsnummer kann nicht gebindet werden! muss manuell eingepflegt werden
        bookingNumber.setValue(guest.get().getBooking() != null ?
                guest.get().getBooking().getBookingNumber() :
                "--");
    }

    private void refreshControls() {
        //Nur wenn der ausgewählte Gast auch in der DB existiert, also eine ID besitzt
        //Da ID von der DB generiert wird und vergeben wird.
        boolean b = guest.map(a -> a.getId() != null).orElse(false);
        editGuestBtn.setEnabled(b);
        checkInGuestBtn.setEnabled(b);
        checkOutGuestBtn.setEnabled(b);

        deleteGuestBtn.setEnabled(b);
    }

    private void configureGuestControlBtns(boolean enabled, List<Button> buttons) {
        //buttons.forEach(b -> b.setEnabled(enabled));
        allGuestControlButtons.forEach(b -> {
            if (buttons.contains(b)) {
                b.setEnabled(enabled);
            } else {
                b.setEnabled(!enabled);
            }
        });
    }

    private void configureFields() {
        bookingNumberField.setPlaceholder("Buchungsnummer");
        firstNameField.setPlaceholder("Vorname");
        dateOfBirthField.setPlaceholder("Geburtsdatum");

    }


    private void configureBinder() {
        binder.forField(firstName)
                .asRequired()
                .withValidator(n -> n != null && !n.isEmpty(), "Vorname ungültig!")
                .bind(Guest::getFirstName, Guest::setFirstName);

        binder.forField(lastName)
                .asRequired()
                .withValidator(n -> n != null && !n.isEmpty(), "Nachname ungültig!")
                .bind(Guest::getLastName, Guest::setLastName);


        binder.forField(dateOfBirth)
                .asRequired()
                .bind(Guest::getDateOfBirth, Guest::setDateOfBirth);


        //NULLPOINTER
        if (checkedIn.getOptionalValue().isPresent()) {
            binder.forField(checkedIn).bind(Guest::getCheckedIn, Guest::setCheckedIn);

        }

        if (checkedIn.getOptionalValue().isPresent() && checkedOut.getOptionalValue().isPresent()) {
            binder.forField(checkedOut).withValidator(c -> checkedIn.getOptionalValue().get().isBefore(c),
                    "AuscheckDateum muss > EincheckDatum sein").bind(Guest::getDateOfBirth, Guest::setDateOfBirth);
        }


    }

    /**
     * @param guestRepo
     * @param bookingRepo
     */
    public GuestView(GuestRepo guestRepo, BookingRepo bookingRepo) {
        this.guestRepo = guestRepo;
        this.bookingRepo = bookingRepo;
        //refreshControls();
        configureFields();
        createGuestGrid();
        createGuestForm();
        configureBinder();
        configureGuestControlBtns(true, List.of(newGuestBtn));

        binder.bindInstanceFields(this);
        view = new VerticalLayout(searchBar, guests, guestForm, guestControls);
    }


    @Override
    protected Component initContent() {
        return view;
    }

    private void onSearchBtnClick(ClickEvent<Button> buttonClickEvent) {
        if (firstNameField.getOptionalValue().isPresent()) {
            searchByFirstname(firstNameField.getOptionalValue());
        } else if (dateOfBirthField.getOptionalValue().isPresent()) {
            searchByBirthDate(dateOfBirthField.getOptionalValue());
        } else if (bookingNumberField.getOptionalValue().isPresent()) {
            searchByBookingNumber(bookingNumberField.getOptionalValue());
        } else {
            searchAll();
        }
    }


    //Suchmethoden
    public void searchByFirstname(Optional<String> query) {
        List<Guest> items = query.map(str -> guestRepo.findByFirstName(str)).orElse(
                Collections.emptyList());
        checkIfEmpty(items);
        guests.setItems(DataProvider.ofCollection(items));
    }

    private void checkIfEmpty(List<Guest> guests) {
        if (guests.isEmpty()) {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.add(new Text("Zu der aktuellen Buchung wurde noch keine Gäste erfasst!"));
            d.open();
        }
    }


    public void searchByBirthDate(Optional<LocalDate> query) {
        List<Guest> items = query.map(str -> guestRepo.findByDateOfBirth(str)).orElse(
                Collections.emptyList());
        guests.setItems(DataProvider.ofCollection(items));
    }


    public void searchByBookingNumber(Optional<String> query) {

        List<Booking> bookings = query.map(str -> bookingRepo.findByBookingNumber(str)).orElse(
                Collections.emptyList());

        List<Guest> items = bookings.stream()
                .map(Booking::getGuests)
                .flatMap(Set::stream).toList();

        guests.setItems(DataProvider.ofCollection(items));
    }

    private void searchAll() {
        guests.setItems(DataProvider.ofCollection(guestRepo.findAll()));
    }




    private void onNewGuestBtnClick(ClickEvent<Button> buttonClickEvent) {

        // Buchung über Buchungsnummer laden
        Optional<Booking> opt = bookingNumber.getOptionalValue()
                .filter(bnr -> !bnr.isBlank())
                .flatMap(bnr -> bookingRepo.findByBookingNumberIs(bnr));

        if (opt.isEmpty()) {
            notifyError("Bitte eine gültige Buchung auswählen (Buchungsnummer fehlt/ungültig).");
            return;
        }

        Booking b = opt.get();

        // Erlaubnis: normal bis inkl. Eingecheckt, Supervisor bis inkl. Ausgecheckt
        boolean allowed = isSupervisor
                ? b.getStatus().compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0
                : b.getStatus().compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;

        if (allowed) {
            Optional<Guest> newGuest = Optional.of(new Guest());
            setGuest(newGuest);
            clearAllFormItems();
            guestForm.getChildren().forEach(c -> c.getElement().setEnabled(true));
            configureGuestControlBtns(true, List.of(saveGuestBtn, resetBtn));
            refreshFormItems();

            //listenersNew.forEach(Runnable::run);
        } else {
            notifyError(isSupervisor
                    ? "Hinzufügen nicht erlaubt: Für SuperVisor nur bis einschließlich 'Ausgecheckt' erlaubt!"
                    : "Hinzufügen nicht erlaubt: Für Normaluser nur bis einschließlich 'Eingecheckt' erlaubt!");
        }
    }


    private void notifyOk(String msg) {
        Notification.show(msg, 1500, Notification.Position.BOTTOM_CENTER);
    }

    private void notifyError(String msg) {
        Notification n = Notification.show(msg, 2500, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private void refreshFormItems() {
        List<FormLayout.FormItem> optionalFormItems = new ArrayList<>(List.of(checkedInItem, checkedOutItem));
        List<FormLayout.FormItem> requiredFormItems = new ArrayList<>(List.of(firstNameItem, lastNameItem, dateOfBirthItem));

        // Buchung über Buchungsnummer laden
        Optional<Booking> opt = bookingNumber.getOptionalValue()
                .filter(bnr -> !bnr.isBlank())
                .flatMap(bnr -> bookingRepo.findByBookingNumberIs(bnr));

        if (opt.isEmpty()) {
            //notifyError("Bitte eine gültige Buchung auswählen (Buchungsnummer fehlt/ungültig).");
            return;
        }

        Booking b = opt.get();


        //bis einschließlich eingecheckt.
        boolean atMostCheckedIn = b.getStatus().compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;
        //bis einschließlich ausgecheckt.
        boolean atMostCheckedOut = b.getStatus().compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0;

        bookingNumberItem.setEnabled(guest.isEmpty() || guest.get().getId() == null);
        //manuell änderbar nur durch Supervisor bis einschließlich Buchung.Status "Ausgecheckt".
        optionalFormItems.forEach(optItem -> {
            optItem.setEnabled(isSupervisor && atMostCheckedOut);
        });

        //bis einschließlich Buchung.Status "Eingecheckt" manuell änderbar, durch Supervisor bis einschließlich Buchung.Status "Ausgecheckt".
        requiredFormItems.forEach(optItem -> {
            optItem.setEnabled(atMostCheckedIn || isSupervisor && atMostCheckedOut);
        });


        //checkedIn.setEnabled(isSupervisor);
        //        checkedOutItem.setEnabled(isSupervisor);
        //        checkedOut.setEnabled(isSupervisor);
        //        checkedInItem.setEnabled(isSupervisor);

    }

    private void clearAllFormItems() {
        firstName.clear();
        lastName.clear();
        dateOfBirth.clear();
        checkedIn.clear();
        checkedOut.clear();
    }

    private void onEditGuestBtnClick(ClickEvent<Button> buttonClickEvent) {
        isInEditMode = true;
        guestForm.getChildren().forEach(c -> c.getElement().setEnabled(true));
        refreshFormItems();
        configureGuestControlBtns(true, List.of(
                saveGuestBtn,
                resetBtn
        ));
    }


    private void onCheckInGuestBtnClick(ClickEvent<Button> buttonClickEvent) {
        this.guest.get().setCheckedIn(currentDate);
        guestRepo.save(guest.get());
        searchAll();

    }

    private void onCheckOutGuestBtnClick(ClickEvent<Button> buttonClickEvent) {
        this.guest.get().setCheckedOut(currentDate);
        guestRepo.save(guest.get());
        searchAll();
    }

    //CheckOut  AllGUests
    private void onSaveGuestBtnClick(ClickEvent<Button> buttonClickEvent) {
        isInEditMode = false;
        configureGuestControlBtns(true, List.of(
                newGuestBtn,
                editGuestBtn,
                checkInGuestBtn,
                checkOutGuestBtn
        ));

        saveGuest(this.guest);
    }

    //TODO formitems immer an, wenn ein Gast ausgewählt dann buchungsnummer da lassen
    private void saveGuest(Optional<Guest> g) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        g.ifPresentOrElse(guest -> {
            //Buchung des Gastes ermitteln
            this.booking = bookingNumber.getOptionalValue().flatMap(bNr -> bookingRepo.findByBookingNumberIs(bNr));
            //Beim Aktualisieren, einchecken und auschecken
            if (guest.getId() != null) {
                System.out.println("Gast gespeichert");
                save(guest);
            } else {
                //Buchungsnummer Prüfen

                //Falls Buchung existiert, bNr korrekt,
                if (booking.isPresent() && booking.get().getId() != null) {
                    int maxBedCount = booking.get().getRoom().getRoomCategory().getNumberOfBeds();
                    int guestCount = booking.get().getGuests() != null ?
                            booking.get().getGuests().size() :
                            0;
                    if (isSupervisor || guestCount < maxBedCount) {
                        //Vor dem Speichern die Bedingung GuestCount <= BedCount sichern
                        save(guest);
                    } else {

                        d.add(new Text("Maximale Anzahl an Gästen erreicht!" + "\n" + "Buchungsnummer: " + booking.get().getBookingNumber() + "\n"
                                + "Anzahl Gäste: " + guestCount + "=" + " Anzahl Betten:" + maxBedCount));
                        d.open();
                    }

                } else {
                    d.add(new Text("Buchungsnummer Ungültig!"));
                    d.open();
                }

            }
        }, () -> {
            d.add(new Text("Gast konnte nicht gespeichert werden!, Bitte einen Gast auswählen"));
            d.open();

        });

        guestForm.getChildren().forEach(c -> c.getElement().setEnabled(false));
        configureGuestControlBtns(false, List.of(saveGuestBtn));

    }


    private void save(Guest guest) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        try {
            binder.writeBean(guest);
            //Bei neuen Gästen auch die Buchung setzen
            //Guest guestSaved = guestRepo.save(guest); //doppelt Sepicherung einmal reicht TODO

            booking.get().addGuest(guest);
            bookingRepo.save(booking.get());
            setGuest(Optional.of(guest));
            searchAll();
            //listenersUpdate.forEach(l -> l.accept(customerSaved));

        } catch (ValidationException e) {
            d.add(new Text("Gast konnte nicht gespeichert werden!, Angaben inkorrekt"));
            d.open();
        }
    }

    /**
     * Diese Methode wird ausschließlich von Außen genutzt
     *
     * @param booking
     */
    public void setBooking(Optional<Booking> booking) {
        //Optional um funktionale Methoden anwenden zu können
        this.booking = booking;
        //Neuen Gast erstellen
        Optional<Guest> newGuest = Optional.of(new Guest());
        //Buchung setzen
        newGuest.get().setBooking(booking.get());
        setGuest(newGuest);
        String bNr = booking.get().getBookingNumber();
        //Buchungsnummerfeld mit bNr belegen.
        bookingNumber.setValue(bNr);
        //GuestForm anpassen
        guestForm.getChildren().forEach(c -> c.getElement().setEnabled(true));
        refreshFormItems();
        //GuestControl Anpassen
        configureGuestControlBtns(true, List.of(saveGuestBtn, resetBtn));
        //Alle Gäste der Buchung anzeigen!
        searchByBookingNumber(Optional.of(bNr));
        //Suchfeld mit Buchungsnummer belegen
        bookingNumberField.setValue(bNr);
    }


    //DIE BUTTONS SOLLTEN IMMER AN SEIN !
    private void setGuest(Optional<Guest> selectedGuest) {
        this.guest = selectedGuest;
        binder.readBean(this.guest.orElse(null));
    }


    private void onResetBtnClick(ClickEvent<Button> buttonClickEvent) {
        configureGuestControlBtns(true, List.of(newGuestBtn));
        binder.readBean(new Guest());
    }


    @Override
    public void onCurrDateChanged(LocalDate newDate) {
        this.currentDate = newDate;
    }

    @Override
    public void onSupervisorModeChanged(boolean supervisorMode) {
        this.isSupervisor = supervisorMode;
        refreshFormItems();
        editGuestBtn.click();
    }
}

