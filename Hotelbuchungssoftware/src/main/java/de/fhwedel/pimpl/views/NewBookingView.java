package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyId;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.repos.BookingRepo;
import org.springframework.beans.factory.annotation.Autowired;

import java.awt.print.Book;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

@SuppressWarnings("serial")
@SpringComponent
@Route("NewBooking")
@UIScope
public class NewBookingView extends Composite<Component> {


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
    @PropertyId("roomPrice")
    private IntegerField roomPrice = new IntegerField();
    @PropertyId("licensePlate")
    private TextField licensePlate = new TextField();

    //TODO DatePciker
    private LocalDate currentDate = LocalDate.now();

    private FormLayout bookingForm = new FormLayout();

    //Buchungsfunktionen

    private Button bookingSave = new Button("Buchung speichern", this::onBookingSaveClick);

    private Button continueToGuestBtn = new Button("Weiter", this::onContinueBtnClick);

    private void onContinueBtnClick(ClickEvent<Button> buttonClickEvent) {
    }

    private Button bookingCancel = new Button("Abbruch", this::onBookingCancelClick);

    private void onBookingCancelClick(ClickEvent<Button> buttonClickEvent) {

    }


    private HorizontalLayout bookingControl = new HorizontalLayout(bookingSave, bookingCancel, continueToGuestBtn);


    private VerticalLayout view;

    private Optional<Booking> booking;
    private Binder<Booking> binder = new BeanValidationBinder<>(Booking.class);

    private BookingRepo bookingRepo;

    private boolean isSupervisor;


    private void createBookingForm() {
        //Wenn keine Buchung ausgewählt ist dann, status auf Cancelled setzen
        //Wenn Status auf Cancelled ist keine Bedingung verletzt!
        Booking.ContractStatus currentStatus = booking.isPresent() ? booking.get().getStatus() : Booking.ContractStatus.CANCELLED;

        //bis einschließlich ausgecheckt.
        boolean atMostCheckedOut = currentStatus.compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0;

        bookingForm.addFormItem(bookingNumber, "Buchungsnummer").setEnabled(false);

        //Mit Predicat Bedingungen definieren, die entschieden wer ein Feld verändern kann
        //ob beliebig oder nur der Supervisor. Für AnreiseSoll gilt:
        //im Status "Reserviert" beliebig unter Berücksichtigung relevanter
        // Geschäftsregeln manuell änderbar, ansonsten nur durch Supervisor

        Predicate<Boolean> p = o -> currentStatus.equals(Booking.ContractStatus.RESERVED);

        bookingForm.addFormItem(scheduledArrival, "Anreise-Soll").setEnabled(p.test(true) || isSupervisor);

        //manuell änderbar nur durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(reservationDate, "Reservierungsdatum")
                .setEnabled(isSupervisor && atMostCheckedOut);

        //manuell änderbar nur durch Supervisor bis einschließlich Status "Ausgecheckt".
        bookingForm.addFormItem(reservationDate, "Reservierungsdatum")
                .setEnabled(isSupervisor && atMostCheckedOut);

        bookingForm.addFormItem(actualArrival, "Anreise-Ist")
                .setEnabled(isSupervisor);

        bookingForm.addFormItem(status, "Buchungsstatus")
                .setEnabled(isSupervisor);

        p = o -> currentStatus.equals(Booking.ContractStatus.CHECKED_IN) || currentStatus.equals(Booking.ContractStatus.RESERVED);
        bookingForm.addFormItem(scheduledDeparture, "Abreise-Soll").setEnabled(p.test(true) || isSupervisor);

        p = o -> currentStatus.equals(Booking.ContractStatus.RESERVED);
        bookingForm.addFormItem(roomPrice, "Zimmerpreis")
                .setEnabled(p.test(true) || isSupervisor);

        bookingForm.addFormItem(actualDeparture, "Abreise-Ist").setEnabled(isSupervisor);

        p = o -> currentStatus.equals(Booking.ContractStatus.CHECKED_IN) || currentStatus.equals(Booking.ContractStatus.RESERVED);

        bookingForm.addFormItem(comment, "Kommentar").setEnabled(p.test(true) || isSupervisor);
        bookingForm.addFormItem(licensePlate, "Kfz-Kennzeichen").setEnabled(p.test(true) || isSupervisor);


        //statusItem.setEnabled(isSupervisor);

    }

    private void configureBinder() {
        binder.forField(scheduledArrival).withValidator(
                        d -> (d != null && reservationDate.getOptionalValue().isPresent()) && ((d.isAfter(reservationDate.getValue()) || d.isEqual(
                                reservationDate.getValue()))), "Anreise-Soll muss >= Reservierungsdatum").asRequired()
                .bind(Booking::getScheduledArrival, Booking::setScheduledArrival);
        //Anreis - ist und bei neuen Buchungen nicht erforderlich
        if (reservationDate.getOptionalValue().isPresent() && !reservationDate.getOptionalValue().get().equals(currentDate)) {
            binder.forField(actualArrival).withValidator(
                            d -> (d != null && reservationDate.getOptionalValue().isPresent()) && ((d.isAfter(reservationDate.getValue()) || d.isEqual(
                                    reservationDate.getValue()))),
                            "Anreise-ist muss >= Reservierungsdatum")
                    .bind(Booking::getActualArrival, Booking::setActualArrival);

            binder.forField(actualDeparture).withValidator(
                            (d -> (d != null && actualArrival.getOptionalValue().isPresent()) && (d.isAfter(
                                    actualArrival.getValue()))), "Abreise-ist muss > Anreise-ist")
                    .bind(Booking::getActualDeparture, Booking::setActualDeparture);
        }

        binder.forField(scheduledDeparture)
                .withValidator((d -> (d != null && scheduledArrival.getOptionalValue().isPresent())
                        && (d.isAfter(scheduledArrival.getValue()))), "Abreise-Soll muss > Anreise-Soll ")
                .asRequired()
                .bind(Booking::getScheduledDeparture, Booking::setScheduledDeparture);


        binder.bindInstanceFields(this);
    }


    private void configureStatusField() {
        status.setItems(Booking.ContractStatus.values());
        status.setItemLabelGenerator(Booking.ContractStatus::toString);
        status.setValue(Booking.ContractStatus.RESERVED);
    }


    public NewBookingView(BookingRepo bookingRepo) {
        this.bookingRepo = bookingRepo;


        Optional<Booking> newBooking = Optional.of(new Booking());
        newBooking.ifPresent(Booking::generateBookingNumber);
        newBooking.ifPresent(B -> B.setReservationDate(currentDate));
        this.booking = newBooking;
        binder.readBean(this.booking.orElse(null));
        configureStatusField();
        createBookingForm();
        configureBinder();

        view = new VerticalLayout(bookingForm, bookingControl);

    }

    @Override
    protected Component initContent() {
        return view;
    }


    private void refreshControls() {
        bookingCancel.setEnabled(booking.isPresent());
    }

    public void setBooking(Optional<Booking> booking) {
        this.booking = booking.flatMap(b -> b.getId() != null ? bookingRepo.findById(b.getId()) : Optional.of(b));

        updateFormItems();
        refreshControls();
    }


    private void onBookingSaveClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        bookingControl.remove(bookingSave);
        booking.ifPresent(b -> {
            try {
                binder.writeBean(b);
            } catch (ValidationException e) {
                Dialog d = new Dialog();
                d.setHeaderTitle("Angaben falsch");
                d.open();
            }
            Booking bookingSaved = bookingRepo.save(b);
            setBooking(Optional.of(bookingSaved));
            //listenersUpdate.forEach(l -> l.accept(customerSaved));
        });
    }

    private void onBookingNewClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        //TODO entfernne
        //bookingControl.add(bookingSave);
        Optional<Booking> newBooking = Optional.of(new Booking());

        setBooking(newBooking);
        //listenersNew.forEach(Runnable::run);
    }


    private void updateFormItems() {
        //Alle FormItems löschen und dann neu hinzufügen
        bookingForm.removeAll();
        createBookingForm();
    }


    protected void setRoomPrice(Integer roomPrice) {
        this.roomPrice.setValue(roomPrice);
    }

    protected void setScheduledArrival(LocalDate scheduledArrival) {
        this.scheduledArrival.setValue(scheduledArrival);
    }

    protected void setScheduledDeparture(LocalDate scheduledDeparture) {
        this.scheduledDeparture.setValue(scheduledDeparture);
    }


}
