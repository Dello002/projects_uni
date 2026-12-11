package de.fhwedel.pimpl.views;

import com.sun.tools.javac.Main;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.dialog.DialogVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.model.Room;
import de.fhwedel.pimpl.model.RoomCategory;
import de.fhwedel.pimpl.repos.BookingRepo;
import de.fhwedel.pimpl.repos.ClientRepo;
import de.fhwedel.pimpl.repos.RoomCategoryRepo;
import de.fhwedel.pimpl.repos.RoomRepo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("Room")
public class RoomView extends Composite<Component> implements HasUrlParameter<String>, MainContextListener {

    //Suchfelder
    private TextField searchRoomNumber = new TextField();
    private TextField searchRoomCat = new TextField();
    private IntegerField searchMinBeds = new IntegerField();

    //AnzeigeFeld für die ausgewählte Kategorie
    private TextField selectedCategoryField = new TextField();

    //Buttons
    private Button searchButton = new Button("Suchen", this::onSearchClick);
    private Button selectRoomCatBtn = new Button("Zimmerkategorie wählen", this::onSelectCatClick);
    private Button submitBookingPeriodBtn = new Button("Buchungszeitraum bestätigen", this::onSubmitBookingPeriod);

    private Button checkAvailableRoomsBtn = new Button("Verfügbare Zimmer ermittelen", this::onCheckAvailableRoomsBtnClick);
    private Button selectAvailableRoomBtn = new Button("Zimmer übernehmen", this::onSelectAvailableRoomBtnClick);

    private LocalDate currentDate = LocalDate.now();

    private void onSelectAvailableRoomBtnClick(ClickEvent<Button> buttonClickEvent) {
        if (this.client != null) {
            view.add(createPriceSection());
        } else {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.addThemeVariants(DialogVariant.MATERIAL_NO_PADDING);
            d.add(new Text("Bitte Geben Sie die Kundennummer ein, um den Kundenrabatt bestimmen zu können!"));
            d.open();
        }
        //Preisbestimmungsview packen
    }

    //BookingRepo

    private BookingRepo bookingRepo;

    private ClientRepo clientRepo;
    private Optional<Room> selectedAvailableRoom;

    private List<Room> checkAvailableRooms() {
        //Nicht verfügbare Räume der gewünschten Kategorie ermitteln
        List<Room> unavailableRooms = new java.util.ArrayList<>(bookingRepo.findAll().stream()
                .filter(b -> b.getRoom().getRoomCategory().equals(selectedRoomCategory.get())
                        && (b.getStatus().equals(Booking.ContractStatus.RESERVED)
                        || b.getStatus().equals(Booking.ContractStatus.CHECKED_IN)))
                .filter(this::isRoomUnavailable).map(Booking::getRoom).distinct().toList());


        List<String> unAvailable = unavailableRooms.stream().map(r -> r.getRoomCategory().getDescription()).toList();


        List<Room> availableRooms =
                roomRepo.findAll().stream()
                        .filter(r -> r.getRoomCategory().equals(selectedRoomCategory.get()))
                        .filter(r -> !unAvailable.contains(r.getRoomCategory().getDescription()))
                        .toList();
        System.out.println(roomRepo.findAll().stream().filter(r -> r.getRoomCategory().equals(selectedRoomCategory.get())));

        return availableRooms;
    }

    private boolean isRoomUnavailable(Booking booking) {
        LocalDate scheduledArrival = this.scheduledArrival;
        LocalDate scheduledDeparture = this.scheduledDeparture;


        LocalDate actualArrival = booking.getActualArrival();
        LocalDate actualDeparture = booking.getActualDeparture();

        if (actualDeparture != null && actualArrival != null) {
            return !(!actualDeparture.isAfter(scheduledArrival) || !actualArrival.isBefore(scheduledDeparture));
        } else {
            return !(!booking.getScheduledDeparture().isAfter(scheduledArrival)
                    || !booking.getScheduledArrival().isBefore(scheduledDeparture));

        }

    }

    private void onCheckAvailableRoomsBtnClick(ClickEvent<Button> buttonClickEvent) {
        this.availableRooms = checkAvailableRooms();
        view.remove(availableRoomsGrid);
        //Wenn es kein verfügabares Zimmer gibt, Fehlermeldung
        if (availableRooms.isEmpty()) {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.addThemeVariants(DialogVariant.MATERIAL_NO_PADDING);
            d.add(new Text("Kein Passendes Zimmer gefunden! Reservierung"));
            d.open();
        }
        availableRoomsGrid.setItems(availableRooms);

        //AvailableRoomsGrid
        view.add(availableRoomsGrid, selectAvailableRoomBtn);
    }


    //Lokale variablen
    private LocalDate scheduledArrival;
    private LocalDate scheduledDeparture;
    private RoomCategory roomCategory;

    private List<Room> availableRooms;


    //Buchungszeitraum
    private DatePicker scheduledArrivalField = new DatePicker();
    private DatePicker scheduledDepartureField = new DatePicker();
    private IntegerField numberOfNightsField = new IntegerField();

    //Buchungspreis bestimemen
    H2 headerPriceSection = new H2("Preis bestimmen:");
    private IntegerField nightlyPriceField = new IntegerField("Übernachtungspreis");
    private IntegerField minimumPriceField = new IntegerField("Mindespreis");
    private IntegerField discountField = new IntegerField("Kundenrabatt");
    private IntegerField listedPriceField = new IntegerField("Listenpreis");

    private Button negotiateBtn = new Button("Preis verhandeln", this::onNegotiateBtnClick);
    private Button savePriceBtn = new Button("Preis übernehmen", this::onSavePriceBtnCLick);

    private Button continueToBookingBtn = new Button("Weiter zu Buchung", this::onContinueBtnCLick);

    private Set<Runnable> listenersContinue = new HashSet<>();

    public void listenToContinue(Runnable listener) {
        listenersContinue.add(listener);
    }

    private void onContinueBtnCLick(ClickEvent<Button> buttonClickEvent) {
        //Weiterleitung zur Buchungsmanagmentmaske
        listenersContinue.forEach(Runnable::run);

        newBookingView.setRoomPrice(this.roomPrice.get());
        newBookingView.setScheduledArrival(this.scheduledArrival);
        newBookingView.setScheduledDeparture(this.scheduledDeparture);

        //Weiterleitung zu NewBooking
        //this.getUI().ifPresent(ui -> ui.navigate(NewBookingView.class));

        //bookingManagementView.setRoomPrice(this.roomPrice.get());
        //bookingManagementView.setScheduledArrival(this.scheduledArrival);
        //bookingManagementView.setScheduledDeparture(this.scheduledDeparture);
        //view.add();
        //this.getUI().ifPresent(ui -> ui.navigate(BookingManagementView.class));
    }

    private Client client;


    private Optional<Integer> roomPrice;


    private void onSavePriceBtnCLick(ClickEvent<Button> buttonClickEvent) {
        if (isValidNegotiatedPrice()) {
            this.roomPrice = listedPriceField.getOptionalValue();
            System.out.println(this.roomPrice);
            listedPriceField.setEnabled(false);
            negotiateBtn.setEnabled(true);
            continueToBookingBtn.setEnabled(true);
        }
    }

    private Boolean isValidNegotiatedPrice() {

        Integer negotiatedPrice =
                listedPriceField.getOptionalValue().isPresent() ?
                        listedPriceField.getOptionalValue().get() : null;

        Integer minPrice = minimumPriceField.getOptionalValue().get();

        if (negotiatedPrice != null && !isSupervisor && (negotiatedPrice < minPrice)) {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.add(new Text("Fehler: Verhandelter Listenpreis muss >= Mindestpreis sein"));
            d.open();
            return false;
        }

        return true;
    }

    private Integer calculateDiscountPrice() {
        RoomCategory rCat = this.selectedRoomCategory.get();
        return Math.max(rCat.getNightlyPrice() * (1 - (client.getDiscount() / 100)), rCat.getMinimumPreis());

    }

    private void setValueOfPriceFields() {
        RoomCategory rCat = selectedRoomCategory.get();
        //BindingTODO
        nightlyPriceField.setValue(rCat.getNightlyPrice());
        minimumPriceField.setValue(rCat.getMinimumPreis());
        //ClientÜbergabe //TODO
        discountField.setValue(client.getDiscount());
        listedPriceField.setValue(calculateDiscountPrice());
    }

    private VerticalLayout createPriceSection() {
        HorizontalLayout priceInfoSection = new HorizontalLayout(
                headerPriceSection,
                nightlyPriceField,
                minimumPriceField,
                discountField,
                listedPriceField
        );

        HorizontalLayout priceControls = new HorizontalLayout(
                negotiateBtn,
                savePriceBtn,
                continueToBookingBtn
        );
        setValueOfPriceFields();
        return new VerticalLayout(priceInfoSection, priceControls);
    }


    private void onNegotiateBtnClick(ClickEvent<Button> buttonClickEvent) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        if (!isSupervisor) {
            d.add(new Text("Zimmerpreis bis >= mindestpreis verhandelbar!"));
            d.open();
        } else {
            d.setCloseOnEsc(true);
            d.add(new Text("Zimmerpreis auch bis < mindestpreis verhandelbar"));
            d.open();
        }
        //Listenpreisfeld enablen und zeigen, dass es zu bearbeiten ist
        listedPriceField.setEnabled(true);
        listedPriceField.setRequiredIndicatorVisible(true);
        listedPriceField.setValue(0);
        negotiateBtn.setEnabled(false);

    }


    //Layouts
    private FormLayout bookingPeriodForm = new FormLayout();

    //Suchbar
    private HorizontalLayout searchForm = new HorizontalLayout(searchRoomNumber, searchRoomCat, searchMinBeds, searchButton);

    private HorizontalLayout categoryForm = new HorizontalLayout(selectedCategoryField, selectRoomCatBtn);

    //Repos
    private RoomRepo roomRepo;
    private RoomCategoryRepo roomCategoryRepo;

    private Optional<Booking> selectedBooking;

    //Grids
    private Grid<Room> rooms = new Grid<>();

    private Grid<Room> availableRoomsGrid = new Grid<>();
    private Grid<RoomCategory> categories = new Grid<>();
    private Optional<Room> selectedRoom;
    private Optional<RoomCategory> selectedRoomCategory;

    private VerticalLayout view;
    //Supervisor-Modus
    private boolean isSupervisor;


    private void configureFields() {
        searchRoomNumber.setPlaceholder("Zimmernummer");
        searchRoomCat.setPlaceholder("ZimmerKategorie");
        searchMinBeds.setPlaceholder("Mindestanzahl Betten");
        selectedCategoryField.setEnabled(false);
        nightlyPriceField.setEnabled(false);
        minimumPriceField.setEnabled(false);
        discountField.setEnabled(false);
        listedPriceField.setEnabled(false);
        continueToBookingBtn.setEnabled(false);


    }

    private void configureButtons() {
        //Buttonsconfiguration
        selectRoomCatBtn.setEnabled(false);
        submitBookingPeriodBtn.setEnabled(false);
        checkAvailableRoomsBtn.setEnabled(false);
        selectAvailableRoomBtn.setEnabled(false);
    }


    private void createRoomGrid() {
        //Spalten erstellen
        rooms.addColumn(Room::getRoomNumber).setHeader("Zimmernummer").setSortable(true);
        rooms.addColumn(Room::getRoomCategoryAsString).setHeader("Zimmerkategorie").setSortable(true);
        //Selektionsmodus
        rooms.setSelectionMode(Grid.SelectionMode.SINGLE);
        rooms.setHeight("300px");
        //Ereignis beim Selektieren
        rooms.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectRoom(event.getFirstSelectedItem());
        });
    }

    private void createAvailableRoomsGrid() {
        availableRoomsGrid.addColumn(Room::getRoomNumber).setHeader("Zimmernummer").setSortable(true);
        availableRoomsGrid.addColumn(Room::getRoomCategoryAsString).setHeader("Zimmerkategorie").setSortable(true);
        //Selektionsmodus
        availableRoomsGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
        availableRoomsGrid.setHeight("300px");
        //Ereignis beim Selektieren
        availableRoomsGrid.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectAvailableRoom(event.getFirstSelectedItem());
        });
    }

    private void selectAvailableRoom(Optional<Room> firstSelectedItem) {
        selectAvailableRoomBtn.setEnabled(true);
        this.selectedAvailableRoom = firstSelectedItem;
    }

    private void createRoomCategoryGrid() {
        categories.addColumn(RoomCategory::getDescription).setHeader("Zimmerkategorie");
        categories.addColumn(RoomCategory::getMinimumPreis).setHeader("Mindestpreis").setSortable(true);
        categories.addColumn(RoomCategory::getNightlyPrice).setHeader("Übernachtungspreis").setSortable(true);
        categories.addColumn(RoomCategory::getNumberOfBeds).setHeader("Anzahl Betten").setSortable(true);

        categories.setSelectionMode(Grid.SelectionMode.SINGLE);
        categories.setHeight("300px");
        categories.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectCategory(event.getFirstSelectedItem());
        });
    }


    private void createBookingPeriodForm() {
        scheduledArrivalField.setRequired(true);
        scheduledDepartureField.setRequired(true);
        bookingPeriodForm.addFormItem(scheduledArrivalField, "Anreisedatum");
        bookingPeriodForm.addFormItem(scheduledDepartureField, "Abreisedatum");
        bookingPeriodForm.addFormItem(numberOfNightsField, "Anzahl Übernachtungen").setEnabled(false);
        bookingPeriodForm.setEnabled(false);
    }


    private NewBookingView newBookingView;


    public RoomView(RoomRepo roomRepo, BookingRepo bookingRepo, ClientRepo clientRepo, RoomCategoryRepo roomCategoryRepo, NewBookingView newBookingView) {

        this.newBookingView = newBookingView;
        this.clientRepo = clientRepo;
        this.bookingRepo = bookingRepo;
        this.roomCategoryRepo = roomCategoryRepo;
        this.roomRepo = roomRepo;

        configureFields();
        configureButtons();
        createRoomGrid();
        createRoomCategoryGrid();
        createBookingPeriodForm();
        createAvailableRoomsGrid();
        //Headers
        H2 header1 = new H2("Zimmerauswahl:");
        H3 header2 = new H3("Buchungszeitraum:");


        //view
        view = new VerticalLayout(header1, searchForm, rooms, categories, categoryForm, header2,
                bookingPeriodForm, submitBookingPeriodBtn, checkAvailableRoomsBtn);

        searchAllRooms();
        searchAllCategories();

    }


    @Override
    protected Component initContent() {
        return view;
    }

    //Button Click Events


    private void onSearchClick(ClickEvent<Button> buttonClickEvent) {
        //Room
        if (searchRoomNumber.getOptionalValue().isPresent()) {
            searchByRoomNumber(searchRoomNumber.getOptionalValue());
        } else {
            searchAllRooms();
        }

        if (searchRoomCat.getOptionalValue().isPresent()) {
            searchByMinBedAndRoomCat(searchMinBeds.getOptionalValue(), searchRoomCat.getOptionalValue());

        } else if (searchMinBeds.getOptionalValue().isPresent()) {
            searchByMinBed(searchMinBeds.getOptionalValue());

        } else {
            searchAllCategories();

            // if (searchRoomCat.getOptionalValue().isPresent()) {
            //searchByRoomCat(searchRoomCat.getOptionalValue());
            //}

// if(searchMinBeds.getOptionalValue().isEmpty() && searchRoomCat.getOptionalValue().isEmpty()){
//                      searchAllCategories();
//                   }


        } //TODO Wenn keine Elemente kurze notification.

    }

    private void searchByMinBedAndRoomCat(Optional<Integer> minBedCount, Optional<String> roomCategory) {
        Integer bedCount = minBedCount.orElse(0);
        List<RoomCategory> items = roomCategory.map(str -> roomCategoryRepo.findByDescriptionContains(str)).orElse(
                Collections.emptyList());
        System.out.println(items);
        items = items.stream().filter(roomCat -> roomCat.getNumberOfBeds() >= bedCount).collect(Collectors.toList());
        System.out.println("HIER" + items);
        categories.setItems(DataProvider.ofCollection(items));
    }


    private void onSelectCatClick(ClickEvent<Button> buttonClickEvent) {
        bookingPeriodForm.setEnabled(true);
        submitBookingPeriodBtn.setEnabled(true);
        this.roomCategory = selectedRoomCategory.get();
        selectedCategoryField.setValue(this.selectedRoomCategory.get().getDescription());
    }

    private void searchByMinBed(Optional<Integer> minBeds) {
        List<RoomCategory> items = minBeds.map(min -> roomCategoryRepo.findByNumberOfBedsGreaterThanEqual(min)).orElse(
                Collections.emptyList());
        categories.setItems(DataProvider.ofCollection(items));

    }

    private void searchAllCategories() {
        categories.setItems(DataProvider.ofCollection(roomCategoryRepo.findAll()));
    }

    private void searchAllRooms() {
        rooms.setItems(DataProvider.ofCollection(roomRepo.findAll()));
    }


    public void searchByRoomNumber(Optional<String> roomNumber) {
        List<Room> items = roomNumber.map(str -> roomRepo.searchByRoomNumber(str)).orElse(
                Collections.emptyList());
        rooms.setItems(DataProvider.ofCollection(items));
    }

    public void searchByRoomCat(Optional<String> roomCategory) {
        List<RoomCategory> items = roomCategory.map(str -> roomCategoryRepo.findByDescriptionContains(str)).orElse(
                Collections.emptyList());
        System.out.println(items);
        categories.setItems(DataProvider.ofCollection(items));
    }

    private void selectCategory(Optional<RoomCategory> selectedRoomCategory) {
        selectRoomCatBtn.setEnabled(true);
        this.selectedRoomCategory = selectedRoomCategory;
    }

    private void selectRoom(Optional<Room> selectedRoom) {
        this.selectedRoom = selectedRoom;
    }


    private void onSubmitBookingPeriod(ClickEvent<Button> buttonClickEvent) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        if (scheduledDepartureField.isEmpty() || scheduledArrivalField.isEmpty()) {
            d.add(new Text("Fehler: Pflichtangaben machen"));
            d.open();

        } else {
            LocalDate from = scheduledArrivalField.getValue();
            LocalDate to = scheduledDepartureField.getValue();

            if (from.isAfter(to)) {
                d.add(new Text("Fehler: AnreiseDatum muss <= Abreisedatum!"));
                d.open();
            } else if (from.isBefore(currentDate)) {
                d.add(new Text("Fehler: AnreiseDatum muss >= Heute "));
                d.open();
            } else if ((to.isAfter(from.plusDays(14)) && !isSupervisor)) {
                d.add(new Text("Maximal 14 Übernachtungen"));
                d.open();
            } else if (from.isEqual(to)) {
                d.add(new Text("Anreise und Abreise dürfen nicht am selben Tag erfolgen!"));
                d.open();

            } else {
                numberOfNightsField.setValue(countNumberOfNights(from, to));
                d.add(new Text("Buchungszeitraum bestätigt"));
                d.open();
                //Buchungszeitraum speichern
                this.scheduledArrival = from;
                this.scheduledDeparture = to;
                //Verfügbare Zimmer ermittlen
                checkAvailableRoomsBtn.setEnabled(true);
            }
        }


    }


    private int countNumberOfNights(LocalDate from, LocalDate to) {
        return (int) ChronoUnit.DAYS.between(from, to);
    }

    public void setClient(Optional<Client> client) {
        this.client = client.get();
    }

    /**
     * Querymethode zur Übernahme von Queryparamtern
     *
     * @param beforeEvent  irgendeinEvent
     * @param clientNumber übergebener Parameter
     */
    @Override
    public void setParameter(BeforeEvent beforeEvent, String clientNumber) {
        this.setClient(clientRepo.findByClientNumberIs(clientNumber));
    }

    /**
     * Alle Getter, um hier erfasste Daten an weitere Views zu übergeben
     */

    protected LocalDate getScheduledArrival() {
        return this.scheduledArrival;
    }

    protected LocalDate getScheduledDeparture() {
        return this.scheduledDeparture;
    }


    protected Client getClient() {
        return this.client;
    }

    protected Integer getRoomPrice() {
        return roomPrice.get();
    }

    protected Room getRoom() {
        return this.selectedAvailableRoom.get();
    }


    @Override
    public void onCurrDateChanged(LocalDate newDate) {
        this.currentDate = newDate;
    }

    @Override
    public void onSupervisorModeChanged(boolean supervisorMode) {
        this.isSupervisor = supervisorMode;
    }
}
