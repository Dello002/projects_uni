package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.*;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyId;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import de.fhwedel.pimpl.model.*;
import de.fhwedel.pimpl.repos.BookingRepo;
import de.fhwedel.pimpl.repos.ClientRepo;
import de.fhwedel.pimpl.repos.GuestRepo;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("BookingView")
public class BookingView extends Composite<Component> {


    private final GuestRepo guestRepo;
    private final ClientRepo clientRepo;
    @PropertyId("bookingNumber")
    private TextField bookingNumber = new TextField();
    @PropertyId("reservationDate")
    private DatePicker reservationDate = new DatePicker();
    @PropertyId("status")
    // private TextField status = new TextField("Buchungsstatus");
    private ComboBox<Booking.ContractStatus> status = new ComboBox<>();


    @PropertyId("comment")
    private TextField comment = new TextField();
    @PropertyId("scheduledArrival")
    private DatePicker scheduledArrival = new DatePicker();
    @PropertyId("actualArrival")
    private DatePicker actualArrival = new DatePicker();
    @PropertyId("scheduledDeparture")
    private DatePicker scheduledDeparture = new DatePicker();
    @PropertyId("actualDeparture")
    private DatePicker actualDeparture = new DatePicker();
    @PropertyId("cancellationDate")
    private DatePicker cancellationDate = new DatePicker(); //NEW
    @PropertyId("roomPrice")
    private IntegerField roomPrice = new IntegerField();
    @PropertyId("licensePlate")
    private TextField licensePlate = new TextField();


    private Client client;
    private Set<Guest> guests;
    private Room room;
    private Set<AdditionalServiceUsage> additionalServiceUsages;


    /**
     * Listener.
     */
    private Set<Runnable> listenersNewBooking = new HashSet<>();
    private Set<Runnable> listenersSave = new HashSet<>();


    protected Set<Consumer<Booking>> listenersAddService = new HashSet<>();
    private Consumer<Booking> listenersConfirm;

    protected void listenToConfirm(Consumer<Booking> listener) {
        listenersConfirm = listener;
    }

    public void listenToBookingChanges(Runnable listener) {
        listenersBookingChanges.add(listener);
    }

    private Set<Runnable> listenersBookingChanges = new HashSet<>();



    protected void listenToSave(Runnable listener) {
        listenersSave.add(listener);
    }

    protected void listenToNewBooking(Runnable listener) {
        listenersNewBooking.add(listener);
    }

    protected void listenToAddService(Consumer<Booking> listener) {
        listenersAddService.add(listener);
    }

    //TODO DatePicker
    private LocalDate currentDate = LocalDate.now();

    private FormLayout bookingForm = new FormLayout();

    /**
     * Buttons.
     */
    private Button bookingNew = new Button("Buchung anlegen", this::onBookingNewClick);

    private void onBookingNewClick(com.vaadin.flow.component.ClickEvent<Button> event) {

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.open();
        dialog.setHeader("Buchung anlegen!");
        dialog.setText("Sie werden zur Kundenansicht weitergeleitet!");
        dialog.setConfirmText("OK");
        dialog.setConfirmButtonTheme(ButtonVariant.LUMO_PRIMARY.getVariantName());
        dialog.addConfirmListener(e -> {
            listenersNewBooking.forEach(Runnable::run);
        });

    }


    private Button bookingCheckIn = new Button("Buchung einchecken", this::onBookingCheckInClick);

    private void onBookingCheckInClick(ClickEvent<Button> buttonClickEvent) {
        booking.ifPresent(b -> {
            b.setStatus(Booking.ContractStatus.CHECKED_IN);
            b.setActualArrival(currentDate);
            bookingRepo.save(b);
            setBooking(Optional.of(b));
            listenersBookingChanges.forEach(Runnable::run);
        });

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.open();
        dialog.setHeader("Buchung wurde eingecheckt!");
        dialog.setText("Bitte Checken Sie auch die Gäste mit ein! PERSONALAUSWEIS vergleichen");
        dialog.setConfirmText("OK");
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmButtonTheme(ButtonVariant.LUMO_PRIMARY.getVariantName());
        dialog.setCancelButtonTheme(ButtonVariant.LUMO_TERTIARY.getVariantName());
        dialog.addConfirmListener(event -> {
            listenersAddGuest.forEach(l -> l.accept(booking.get()));
        });

    }

    private Button addServiceBtn = new Button("Zusatzleistungen zur Buchung erfassen", this::onAddServiceBtnClick);

    private void onAddServiceBtnClick(ClickEvent<Button> buttonClickEvent) {
        listenersAddService.forEach(l -> l.accept(this.booking.get()));
    }


    private Button bookingCheckOut = new Button("Buchung auschecken", this::onBookingCheckOutCLick);

    private void onBookingCheckOutCLick(ClickEvent<Button> buttonClickEvent) {
        booking.ifPresent(b -> {
            b.setStatus(Booking.ContractStatus.CHECKED_OUT);
            b.setActualDeparture(currentDate);
            bookingRepo.save(b);
            setBooking(Optional.of(b));
            listenersBookingChanges.forEach(Runnable::run);
        });
    }

    private Button bookingCancel = new Button("Buchung stornieren", this::onBookingCancelClick);

    private void onBookingCancelClick(ClickEvent<Button> buttonClickEvent) {
        booking.ifPresent(b -> {
            b.setStatus(Booking.ContractStatus.CANCELLED);
            b.setCancellationDate(currentDate);
            bookingRepo.save(b);
            setBooking(Optional.of(b));
            listenersBookingChanges.forEach(Runnable::run);
        });
    }


    private Button bookingSave = new Button("Buchung speichern", this::onBookingSaveClick);

    private void onBookingSaveClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        booking.ifPresent(b -> {
            try {
                binder.writeBean(b);
                System.out.println(client);
                System.out.println(room);
                //b.setClient(client);
                //b.setRoom(room);
                //bookingControl.remove(bookingSave);//TODO
                bookingNew.setEnabled(true);//TODO
            } catch (ValidationException e) {
                Dialog d = new Dialog();
                d.setHeaderTitle("Angaben falsch");
                d.open();
            }

            Booking bookingSaved = bookingRepo.save(b);
            client.addBooking(b); //TODO
            clientRepo.save(client); //TODO
            setBooking(Optional.of(bookingSaved));

            listenersBookingChanges.forEach(Runnable::run);
        });
    }


    private Button bookingConfirm = new Button("Buchung bestätigen", this::onBookingConfirmClick);

    private void onBookingConfirmClick(ClickEvent<Button> buttonClickEvent) {
        ConfirmDialog dialog = new ConfirmDialog();

        if (booking.get().getStatus().equals(Booking.ContractStatus.RESERVED)) {

            dialog.setHeader("Buchungsbestätigung versendet");
            dialog.setText("Eine Buchungsbestätigung wurde an folgenden Kunden versendet: " + "\n" + "Kunde: " + booking.get().getClient().getFirstName() + " " + booking.get().getClient().getLastName() + ", KNr.: " + booking.get().getClient().getClientNumber());

            //Signal Senden an die BookingNavigationview,
            //Wenn CurrentDate > Anreise Soll der ausgewählten Buchung dann Notification Zeitablauf

            //listenersConfirm.forEach(l -> l.accept(this.booking.get()));
            listenersConfirm.accept(this.booking.get());
        } else {
            dialog.setHeader("Buchungsbestätigung nur bei Buchungen im Status Reserviert möglich!");
        }

        dialog.setConfirmText("OK");
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmButtonTheme(ButtonVariant.LUMO_PRIMARY.getVariantName());
        dialog.setCancelButtonTheme(ButtonVariant.LUMO_TERTIARY.getVariantName());
        dialog.open();


    }

    private Button bookingDelete = new Button("Buchung löschen", this::onBookingDeleteClick);

    private void onBookingDeleteClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        booking.ifPresent(b -> {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.add(new Text("Buchung wirklich löschen?"));
            d.add(new HorizontalLayout(new Button("Ja, wirklich", ev -> {
                d.close();
                Client client = b.getClient();
                client.removeBooking(b);
                clientRepo.save(client);

                bookingRepo.delete(b);
                setBooking(Optional.empty());
                listenersBookingChanges.forEach(Runnable::run);//TODO
            }), new Button("Oops, lieber doch nicht", ev -> d.close())));
            d.open();
        });
    }


    private Button addGuestBtn = new Button("Gast erfassen", this::onAddGuestBtnClick);

    private void onAddGuestBtnClick(ClickEvent<Button> buttonClickEvent) {

        booking.ifPresentOrElse(b -> listenersAddGuest.forEach(l -> l.accept(b)), () -> {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.add(new Text("Bitte eine Buchung auswählen!, um Gäste erfassen zu können"));
            d.open();
        });


    }

    protected Set<Consumer<Booking>> listenersAddGuest = new HashSet<>();

    protected void listenToAddGuest(Consumer<Booking> listener) {
        listenersAddGuest.add(listener);
    }

    /**
     * View Elemente.
     */

    private HorizontalLayout bookingControl = new HorizontalLayout(bookingNew, bookingCheckIn, bookingCheckOut, bookingCancel, bookingConfirm, bookingDelete, addGuestBtn, addServiceBtn, bookingSave);


    private VerticalLayout view;

    private Optional<Booking> booking;
    private Binder<Booking> binder = new BeanValidationBinder<>(Booking.class);

    private BookingRepo bookingRepo;
    private boolean isSupervisor;


    private void createBookingForm() {
        //Wenn keine Buchung ausgewählt ist dann, status auf Cancelled setzen
        //Wenn Status auf Cancelled ist keine Bedingung verletzt!

        // --- Layout: kompakt & ruhig, 2 Spalten ab 700px ---
        bookingForm.removeAll();                 // falls Methode mehrfach aufgerufen wird
        bookingForm.setWidthFull();
        bookingForm.getStyle().set("max-width", "1000px"); // begrenzen ohne CSS-Datei
        bookingForm.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("700px", 2));

        // Alle Felder auf volle Breite
        Stream.of(bookingNumber, reservationDate, cancellationDate, scheduledArrival, scheduledDeparture, actualArrival, actualDeparture, roomPrice, comment, licensePlate, status).forEach(HasSize::setWidthFull);

        H4 basics = new H4("Basisdaten");
        bookingForm.add(basics);
        bookingForm.setColspan(basics, 2);

        Booking.ContractStatus currentStatus = booking.isPresent() ? booking.get().getStatus() : Booking.ContractStatus.CANCELLED;

        List<HasValueAndElement<?, ?>> requiredFields = new ArrayList<>(List.of(bookingNumber, reservationDate, status, comment, scheduledArrival, scheduledDeparture, roomPrice));

        List<HasValueAndElement<?, ?>> optionalFields = new ArrayList<>(List.of(cancellationDate, actualArrival, actualDeparture, licensePlate));

        requiredFields.forEach(requiredField -> {
            requiredField.setRequiredIndicatorVisible(true);
        });
        bookingForm.setResponsiveSteps();
        //ReadOnly
        bookingNumber.setReadOnly(true);

        //clearButtons x
        comment.setClearButtonVisible(true);
        roomPrice.setClearButtonVisible(true);
        licensePlate.setClearButtonVisible(true);

        //bis einschließlich eingecheckt.
        boolean atMostCheckedIn = currentStatus.compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;
        //bis einschließlich ausgecheckt.
        boolean atMostCheckedOut = currentStatus.compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0;

        //nicht manuell änderbar.
        bookingForm.addFormItem(bookingNumber, "Buchungsnummer").setEnabled(false);

        //nicht manuell änderbar.
        bookingForm.addFormItem(status, "Buchungsstatus").setEnabled(false);

        //manuell änderbar nur durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(reservationDate, "Reservierungs-datum").setEnabled(isSupervisor && atMostCheckedOut);


        //im Status "Reserviert" unter Berücksichtigung relevanter Geschäftsregeln manuell änderbar,
        //durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(roomPrice, "Zimmerpreis").setEnabled(currentStatus == Booking.ContractStatus.RESERVED || isSupervisor && atMostCheckedOut);


        //bis einschließlich Status "Eingecheckt" manuell änderbar, durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(comment, "Kommentar").setEnabled(atMostCheckedIn || (isSupervisor && atMostCheckedOut));


        //bis einschließlich Status "Eingecheckt" manuell änderbar, durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(licensePlate, "Kfz-Kennzeichen").setEnabled(atMostCheckedIn || (isSupervisor && atMostCheckedOut));


        roomPrice.setSuffixComponent(new Span("€"));

        bookingForm.add(new Hr());
        bookingForm.add(new Hr());
        H4 admin = new H4("An-& Abreise");
        bookingForm.add(admin);
        bookingForm.setColspan(admin, 2);

        //im Status "Reserviert" unter Berücksichtigung relevanter Geschäftsregeln manuell änderbar,
        //wenn "Anreise Ist" noch nicht gesetzt wurde (auch der Supervisor besitzt KEINE darüber hinausgehenden Rechte).

        boolean hasActualArrival = booking.map(bo -> bo.getActualArrival() != null).orElse(false);

        bookingForm.addFormItem(scheduledArrival, "Anreise-Soll").setEnabled(currentStatus == Booking.ContractStatus.RESERVED && !hasActualArrival);

        //im Status "Reserviert" und im Status "Eingecheckt" unter Berücksichtigung relevanter Geschäftsregeln manuell änderbar,
        // wenn "Abreise Ist" noch nicht gesetzt wurde (auch der Supervisor besitzt KEINE darüber hinausgehenden Rechte)
        //TODO buchungszeitraumregeln beachten als mind 1 max 14

        boolean hasActualDeparture = booking.map(bo -> bo.getActualDeparture() != null).orElse(false);

        bookingForm.addFormItem(scheduledDeparture, "Abreise-Soll").setEnabled(atMostCheckedIn && !hasActualDeparture);


        //manuell änderbar nur durch Supervisor bis einschließlich Status "Ausgecheckt"
        bookingForm.addFormItem(actualArrival, "Anreise-Ist").setEnabled(isSupervisor && atMostCheckedOut);


        //manuell änderbar nur durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(actualDeparture, "Abreise-Ist").setEnabled(isSupervisor && atMostCheckedOut);

        //manuell änderbar nur im Status "Storniert" durch Supervisor.
        bookingForm.addFormItem(cancellationDate, "Stornierungsdatum").setEnabled(isSupervisor && currentStatus == Booking.ContractStatus.CANCELLED);

    }


    public BookingView(BookingRepo bookingRepo, GuestRepo guestRepo, ClientRepo clientRepo) {

        this.bookingRepo = bookingRepo;
        this.booking = Optional.of(new Booking());
        //Status ComboBox mit Werten füllen.
        status.setItems(Booking.ContractStatus.values());
        status.setItemLabelGenerator(Booking.ContractStatus::toString);
        status.setValue(Booking.ContractStatus.RESERVED);
        reservationDate.setValue(currentDate);

        initBtnConfig();
        createBookingForm();

        //d!=null -> Wenn das Eingabe Feld Null ist dann Exception

        //Pflichtangaben.

        //Anreise-Soll
        binder.forField(scheduledArrival).asRequired("Pflichtangabe")
                // Anreise ≥ Reservierungsdatum
                .withValidator(arrival -> {
                    LocalDate reservation = reservationDate.getValue();
                    return reservation == null || !arrival.isBefore(reservation); //arrival.isEqual(reservation) || arrivalIsAfter(reservation)
                }, "Anreise-Soll muss >= Reservierungsdatum sein!")
                //Anreise ≥ heute
                .withValidator(arrival -> !arrival.isBefore(currentDate), "Anreise-Soll muss >= Heute sein.")
                .withValidator(arrival -> scheduledDeparture.getValue() == null || !arrival.isAfter(scheduledDeparture.getValue()), "Anreise-Soll muss <= Abreise Soll.")
                //Anreise >= Abreise - 14 Tage
                .withValidator(arrival -> (scheduledDeparture.getValue() == null || (!arrival.isBefore(scheduledDeparture.getValue().minusDays(14))) || isSupervisor), "maximal 14 Übernachtungen").bind(Booking::getScheduledArrival, Booking::setScheduledArrival);

        //scheduledDeparture.getOptionalValue().ifPresentOrElse(!arrival.isAfter(scheduledDeparture.getValue()),false);

        //Abreise-Soll
        binder.forField(scheduledDeparture)
                .withValidator((d -> (d != null && scheduledArrival.getOptionalValue().isPresent())
                                && (d.isAfter(scheduledArrival.getValue()))),
                        "Abreise-Soll muss > Anreise-Soll sein!")
                .withValidator(d -> ((!d.isAfter(scheduledArrival.getValue().plusDays(14))) || isSupervisor),
                        "maximal 14 Übernachtungen")
                .asRequired()
                .bind(Booking::getScheduledDeparture, Booking::setScheduledDeparture);


        // 1) Anreise-Ist: darf null sein; wenn gesetzt, dann >= Reservierungsdatum
        binder.forField(actualArrival)
                .withValidator(val -> val == null
                                || res() == null
                                || !val.isBefore(res()),
                        "Anreise-Ist muss ≥ Reservierungsdatum sein!")
                .bind(Booking::getActualArrival, Booking::setActualArrival);

        // 2) Abreise-Ist: darf null sein; wenn gesetzt, dann > Anreise-Ist
        binder.forField(actualDeparture)
                .withValidator(val -> val == null
                                || actArr() == null
                                || val.isAfter(actArr()),
                        "Abreise-Ist muss > Anreise-Ist sein!")
                .bind(Booking::getActualDeparture, Booking::setActualDeparture);

        // 3) Stornierungsdatum: darf null sein; wenn gesetzt, dann ≥ Reservierungsdatum
        binder.forField(cancellationDate)
                .withValidator(val -> val == null
                                || res() == null
                                || !val.isBefore(res()),
                        "Stornierungsdatum muss ≥ Reservierungsdatum sein!")
                .bind(Booking::getCancellationDate, Booking::setCancellationDate);



        binder.forField(roomPrice)

                .withValidator(value -> isNewBooking() || value != null,
                        "Zimmerpreis ist erforderlich.")

                .withValidator(value -> {
                    if (value == null) return isNewBooking(); // bei neuer Buchung ok
                    if (isSupervisor) return true;           // Supervisor darf unterschreiten
                    return minRoomPrice()
                            .map(min -> value >= min)
                            .orElse(true);                   // kein Room/keine Kategorie -> nicht prüfen
                }, "Zimmerpreis muss ≥ Mindestpreis der Zimmerkategorie sein!")

                .bind(Booking::getRoomPrice, Booking::setRoomPrice);


        binder.bindInstanceFields(this);

        roomPrice.addAttachListener(e ->
                minRoomPrice().ifPresent(min -> roomPrice.setHelperText("Mindestpreis: " + formatCurrency(min))));


        Component bookingGroup = buttonGroup("Buchung", bookingNew, bookingSave, bookingDelete);

        Component statusGroup = buttonGroup("Status ändern", bookingConfirm, bookingCheckIn, bookingCheckOut, bookingCancel);

        Component extrasGroup = buttonGroup("Gäste & Leistungen", addGuestBtn, addServiceBtn);


        styleBtns();//ButtonsStyling
        HorizontalLayout upperControlBar = new HorizontalLayout(statusGroup, extrasGroup);
        view = new VerticalLayout(upperControlBar, bookingForm, bookingGroup);
        this.guestRepo = guestRepo;
        this.clientRepo = clientRepo;
    }

    private String formatCurrency(double value) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(value);
    }

    // Hilfsfunktionen
    private boolean isNewBooking() {
        return booking.map(b -> b.getId() == null).orElse(true);
    }

    private Optional<Integer> minRoomPrice() {
        return booking
                .map(Booking::getRoom)
                .map(Room::getRoomCategory)
                .map(RoomCategory::getMinimumPreis); // Double erwartet
    }


    private LocalDate res() {
        return reservationDate.getValue();
    }

    private LocalDate actArr() {
        return actualArrival.getValue();
    }

    public void configureControlButtons(boolean enabled) {
        List<Button> controlButtons = List.of(bookingCheckIn, bookingCheckOut, bookingCancel, bookingConfirm, bookingDelete, addGuestBtn, addServiceBtn);
        controlButtons.forEach(btn -> btn.setEnabled(enabled));
    }

    private void initBtnConfig() {
        configureControlButtons(false);
    }

    @Override
    protected Component initContent() {
        return view;
    }


    private void refreshControls() {
        // aktiv, wenn eine persistierte Buchung (mit ID) vorhanden ist
        boolean hasPersistedBooking = booking.filter(b -> b.getId() != null).isPresent();
        List<Button> btns = new ArrayList<>(List.of(bookingCheckIn, bookingCheckOut, bookingCancel, bookingConfirm, bookingDelete, addGuestBtn, addServiceBtn));
        btns.forEach(b -> b.setEnabled(hasPersistedBooking));
        //AddGuestBtn, vllt nur anschalten wenn Gastanzahl einer Buchung 0 ist !
    }

    public void setBooking(Optional<Booking> booking) {
        this.booking = booking.flatMap(b -> b.getId() != null ? bookingRepo.findById(b.getId()) : Optional.of(b));
        binder.readBean(this.booking.orElse(null));
        updateFormItems();
        refreshControls();
    }


    /**
     * Methode für das Erstellen einer neuen Booking
     */

    protected void newBooking() {
        Optional<Booking> newBooking = Optional.of(new Booking());
        newBooking.ifPresent(Booking::generateBookingNumber);
        newBooking.ifPresent(b -> b.setReservationDate(currentDate));

        setBooking(newBooking);
        //bookingControl.add(bookingSave);
        bookingNew.setEnabled(false);
        //TODO  SAVE BUTTON
    }


    //TODO entfernen
    public void configureSupervisorMode(boolean enabled) {
        this.isSupervisor = enabled;
        //Wenn der Supervisormode aktiviert ist, dann
        //müssen die Fleder der BookingForm angepasst werden.
        updateFormItems();
    }

    private void updateFormItems() {
        //Alle FormItems löschen und dann neu hinzufügen
        bookingForm.removeAll();
        createBookingForm();
    }

    /**
     * Setter for Injections.
     */
    protected void setRoomPrice(Integer roomPrice) {
        this.roomPrice.setValue(roomPrice);
    }

    protected void setScheduledArrival(LocalDate scheduledArrival) {
        this.scheduledArrival.setValue(scheduledArrival);
    }

    protected void setScheduledDeparture(LocalDate scheduledDeparture) {
        this.scheduledDeparture.setValue(scheduledDeparture);
    }


    public void setClient(Client client) {
        this.client = client;
        booking.get().setClient(client);
    }

    public void setGuests(Set<Guest> guests) {
        this.guests = guests;
    }

    public void setRoom(Room room) {
        this.room = room;
        booking.get().setRoom(room);
    }


    /**
     * MainContext listener für Datum und SuperVisor Mode.
     */

    public void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
        //Nur Bei neuen Buchungen, ReservierungsDatum auf Current setzen
        //Verbesserung mit optional arbeiten
        if (booking == null || this.booking.get().getId() == null) {
            reservationDate.setValue(currentDate);
        }
    }

    public void updateSupervisorMode(boolean supervisorMode) {
        this.isSupervisor = supervisorMode;
        updateFormItems();
    }


    public void styleBtns() {
        bookingCheckIn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        bookingCheckOut.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        bookingConfirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bookingCancel.addThemeVariants(ButtonVariant.LUMO_ERROR);
        bookingNew.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        bookingSave.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        bookingDelete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        addGuestBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        addServiceBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

    }

    private Component buttonGroup(String title, Component... buttons) {
        // Zeile für Buttons, wrappt bei Bedarf um.
        FlexLayout row = new FlexLayout(buttons);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.START);
        row.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        row.getStyle().set("gap", "var(--lumo-space-s)");

        Div card = new Div(new H5(title), row);
        card.addClassNames(LumoUtility.Background.CONTRAST_5, LumoUtility.BorderRadius.LARGE, LumoUtility.BoxShadow.SMALL, LumoUtility.Padding.MEDIUM, LumoUtility.Display.FLEX, LumoUtility.FlexDirection.COLUMN, LumoUtility.Gap.SMALL
                //LumoUtility.Width.FULL
        );
        return card;
    }
}
