package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyId;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.AdditionalService;
import de.fhwedel.pimpl.model.AdditionalServiceUsage;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.repos.AdditionalServiceRepo;
import de.fhwedel.pimpl.repos.AdditionalServiceUsageRepo;
import de.fhwedel.pimpl.repos.BookingRepo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("service")
public class AdditionalServiceView extends Composite<Component> implements MainContextListener {


    //Lokale Variablen
    private Optional<Booking> booking = Optional.empty();
    private VerticalLayout view;

    private BookingRepo bookingRepo;
    private AdditionalServiceRepo additionalServiceRepo;
    private boolean isSupervisor = false;


    private LocalDate currentDate = LocalDate.now();
    Binder<AdditionalServiceUsage> additionalServiceUsageBinder = new BeanValidationBinder<>(AdditionalServiceUsage.class);

    private Optional<AdditionalServiceUsage> additionalServiceUsage = Optional.empty();

    private AdditionalServiceUsageRepo additionalServiceUsageRepo;
    private Optional<AdditionalService> selectedAdditionalService;

    private Set<Runnable> listenersUpdate = new HashSet<>();

    private void listenToUpdate(Runnable listener) {
        listenersUpdate.add(listener);
    }


    //Inanpsruchnahme -Usageform Bereich
    @PropertyId("usageAmount")
    private IntegerField usageAmount = new IntegerField();
    @PropertyId("price")
    private IntegerField price = new IntegerField();
    @PropertyId("date")
    private DatePicker date = new DatePicker();


    private AdditionalService additionalService;

    @PropertyId("vatRate")
    private IntegerField vatRate = new IntegerField();


    //BuchungsNummer
    private TextField bookingNumber = new TextField();


    //Buttons
    private Button searchBtn = new Button("Suchen", this::onSearchBtnClick);

    private Button addUsageBtn = new Button("Zusatzleistung erfassen", this::onAddUsageBtnClick);

    private Button saveUsageBtn = new Button("Zusatzleistung zur Buchung hinzufügen", this::onSaveUsageBtnClick);
    private Button showServiceBtn = new Button("Zusatzleistungen zur Buchung anzeigen", this::onShowServiceBtnClick);
    private Button newServiceBtn = new Button("Neue Zusatzleistung", this::onNewServiceBtnClick);

    private Button activateSupervisorModeBtn = new Button("Supervisor-Mode", this::onActivateSuperVisorModeClick);


    private Grid<AdditionalService> additionalServicesGrid = new Grid<>();

    private Grid<AdditionalServiceUsage> additionalServiceUsagesGrid = new Grid<>();


    //Layouts
    private FormLayout usageForm = new FormLayout();

    private HorizontalLayout serviceControl = new HorizontalLayout(newServiceBtn, addUsageBtn);

    private HorizontalLayout bookingSearchBar = new HorizontalLayout(bookingNumber, showServiceBtn, activateSupervisorModeBtn);

    private void configureFields() {
        bookingNumber.setPlaceholder("Buchungsnummer");
        date.setValue(currentDate);
    }

    private void configureButtons() {
        boolean atMostCheckedIn = booking.isPresent() && booking.get().getStatus().compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;
        //bis einschließlich ausgecheckt.
        boolean atMostCheckedOut = booking.isPresent() && booking.get().getStatus().compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0;

        addUsageBtn.setEnabled(atMostCheckedIn || isSupervisor && atMostCheckedOut);
        saveUsageBtn.setEnabled(atMostCheckedIn || isSupervisor && atMostCheckedOut);
    }


    public AdditionalServiceView(AdditionalServiceRepo additionalServiceRepo, AdditionalServiceUsageRepo additionalServiceUsageRepo, BookingRepo bookingRepo) {
        this.additionalServiceUsageRepo = additionalServiceUsageRepo;
        this.bookingRepo = bookingRepo;
        this.additionalServiceRepo = additionalServiceRepo;

        configureFields();
        configureButtons();
        createServiceUsageGrid();
        createServiceGrid();
        createUsageForm();

        additionalServiceUsageBinder.bindInstanceFields(this);


        //listenToUpdate(this::updateVatRate);

        H1 header = new H1("Zusatzleistungen");
        H2 header2 = new H2("Verfügbare Zusatzleistungen");
        view = new VerticalLayout(header, bookingSearchBar, additionalServiceUsagesGrid, header2, additionalServicesGrid, addUsageBtn, usageForm, saveUsageBtn);
    }

    private void calcAndSetVatRate() {
        double rate = selectedAdditionalService.get().getVatRate() / 100.0;

        double result = price.getValue() * rate;

        vatRate.setHelperText("Inanspruchnahme Ust.= (Zusatzleistung.Ust(" + selectedAdditionalService.get().getVatRate() + ") /100) * Inanspruchnahmen.Preis(" + price.getValue() + ")" + "=" + Math.round(result));

        vatRate.setValue((int) Math.round(result));

    }

    @Override
    protected Component initContent() {
        return view;
    }


    private void createUsageForm() {

        usageAmountItem = usageForm.addFormItem(usageAmount, "Menge");
        priceItem = usageForm.addFormItem(price, "Preis");
        //manuell nicht änderbar.
        usageForm.addFormItem(vatRate, "Ust").setEnabled(false);
        dateItem = usageForm.addFormItem(date, "Datum");

        //Required
        usageAmount.isRequired();
        price.isRequired();
        vatRate.isRequired();
        date.isRequired();

        usageAmount.setClearButtonVisible(true);
        price.setClearButtonVisible(true);


        usageForm.setEnabled(booking.isPresent());
    }

    FormLayout.FormItem usageAmountItem;
    FormLayout.FormItem priceItem;
    FormLayout.FormItem dateItem;

    private void refreshFormItems() {
        booking.ifPresent(b -> {
            //bis einschließlich eingecheckt.
            boolean atMostCheckedIn = b.getStatus().compareTo(Booking.ContractStatus.CHECKED_IN) <= 0;
            //bis einschließlich ausgecheckt.
            boolean atMostCheckedOut = b.getStatus().compareTo(Booking.ContractStatus.CHECKED_OUT) <= 0;

            usageAmountItem.setEnabled(atMostCheckedIn || isSupervisor && atMostCheckedOut);
            dateItem.setEnabled(atMostCheckedIn || isSupervisor && atMostCheckedOut);
            priceItem.setEnabled(isSupervisor && atMostCheckedOut);
            usageForm.setEnabled(booking.isPresent());
        });
    }

    private void clearUsageForm() {
        usageAmount.clear();

        if (isSupervisor) {
            price.clear();
        }

    }

    ;


    private void createServiceGrid() {
        additionalServicesGrid.addColumn(AdditionalService::getDescription).setHeader("Bezeichnung");
        additionalServicesGrid.addColumn(AdditionalService::getPrice).setHeader("Preis");
        additionalServicesGrid.addColumn(AdditionalService::getVatRate).setHeader("Ust");
        additionalServicesGrid.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectAdditionalService(event.getFirstSelectedItem());
        });

        additionalServicesGrid.setItems(additionalServiceRepo.findAll());
    }

    private void selectAdditionalService(Optional<AdditionalService> firstSelectedItem) {
        addUsageBtn.setEnabled(true);
        this.selectedAdditionalService = firstSelectedItem; //TODO Verbessern
        this.additionalService = firstSelectedItem.get();
        //UsageForm anpassen

        price.setValue(selectedAdditionalService.get().getPrice());
        calcAndSetVatRate();
        listenersUpdate.forEach(Runnable::run);
    }

    private void createServiceUsageGrid() {

        additionalServiceUsagesGrid.addColumn(ad -> ad.getAdditionalService().getDescription()).setHeader("Zusatzleistung");
        additionalServiceUsagesGrid.addColumn(AdditionalServiceUsage::getPrice).setHeader("Inanspruchnahme Preis");
        additionalServiceUsagesGrid.addColumn(AdditionalServiceUsage::getUsageAmount).setHeader("Menge");
        additionalServiceUsagesGrid.addColumn(AdditionalServiceUsage::getVatRate).setHeader("Inanspruchnahme Ust.");
        additionalServiceUsagesGrid.addColumn(AdditionalServiceUsage::getDate).setHeader("Datum der Inanspruchnahme");

        additionalServiceUsagesGrid.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectUsage(event.getFirstSelectedItem());
        });


    }

    private void selectUsage(Optional<AdditionalServiceUsage> firstSelectedItem) {
        setAdditionalServiceUsage(firstSelectedItem);
        this.additionalService = (firstSelectedItem.get().getAdditionalService());

        usageForm.setEnabled(true);
        saveUsageBtn.setEnabled(true);
    }

    private void onNewServiceBtnClick(ClickEvent<Button> buttonClickEvent) {
    }

    private void onSearchBtnClick(ClickEvent<Button> buttonClickEvent) {
    }

    //Grid
    private void onAddUsageBtnClick(ClickEvent<Button> buttonClickEvent) {
        date.setValue(currentDate);
        usageForm.setEnabled(true);
        saveUsageBtn.setEnabled(true);
    }


    private void onSaveUsageBtnClick(ClickEvent<Button> buttonClickEvent) {
        ConfirmDialog dialog = new ConfirmDialog();

        if (bookingNumber.getOptionalValue().isEmpty()) {
            dialog.setHeader("Bitte Buchungsnummer eingeben!");
            dialog.setText("Ohne Buchungsnummer keine Zuordnung möglich");
            dialog.setConfirmText("OK");
            dialog.open();
        } else {


            double rate = selectedAdditionalService.get().getVatRate() / 100.0;
            double result = price.getValue() * rate;
            int roundedResult = (int) Math.round(result);

            String calculation = "Inanspruchnahme Ust.= (Zusatzleistung.Ust(" + selectedAdditionalService.get().getVatRate() + ") /100) * Inanspruchnahmen.Preis(" + price.getValue() + ")" + "=" + Math.round(result);
            vatRate.setHelperText(calculation);
            vatRate.setValue(roundedResult);


            AdditionalServiceUsage usage = new AdditionalServiceUsage();

            //Das Löschen einer Buchung soll dazu führen, dass auch die Zusaatzleistungen dieser Bcuhung gelscöht werden.
            try {
                //WriteBean statt writeBeanIfValid nutzen, weil AdditionalService
                // nicht als Feld existiert und manuell eingepflegt werden muss
                //WriteBean übernimmt alle vorhandenen Werte und nicht vorhandene Werte werden auf NULL gesetzt
                additionalServiceUsageBinder.writeBean(usage);
                System.out.println(usage);
                selectedAdditionalService.ifPresent(usage::setAdditionalService);
                System.out.println(usage);
                additionalServiceUsageRepo.save(usage);
                System.out.println(additionalServiceUsageRepo.findAll());
                booking.ifPresent(b -> {
                    b.addAdditionalServiceUsage(usage);
                    bookingRepo.save(b);
                });
                System.out.println(booking.get().getAdditionalServiceUsages());

                dialog.setHeader(selectedAdditionalService.get().getDescription() + " erfolgreich hinzugefügt!");
                dialog.setText("Zusatzleistung wurde der Buchung zugeordnet.\n Berechnung:\n" + calculation);
                dialog.setConfirmText("OK");
                dialog.open();

                additionalServiceUsagesGrid.setItems(booking.get().getAdditionalServiceUsages());

                AdditionalServiceUsage u = new AdditionalServiceUsage();
                u.setDate(currentDate);
                additionalServiceUsageBinder.readBean(u);

            } catch (ValidationException e) {

                dialog.setHeader("Bitte Pflichtangaben machen!");
                dialog.setText("Zusatzleistung konnte nicht hinzugefügt werden, da Pflichtangaben fehlen");
                dialog.setConfirmText("OK");
                dialog.open();
                clearUsageForm();
            }


        }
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
                price.setEnabled(true);
                activateSupervisorModeBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
            } else {
                activateSupervisorModeBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            }
        });

        dialog.open();
    }


    private void onShowServiceBtnClick(ClickEvent<Button> buttonClickEvent) {
        List<Booking> items = bookingNumber.getOptionalValue().map(str -> bookingRepo.findByBookingNumber(str)).orElse(Collections.emptyList());

        this.booking = items.stream().findFirst();


        booking.ifPresent(value -> additionalServiceUsagesGrid.setItems(DataProvider.ofCollection(booking.map(Booking::getAdditionalServiceUsages).orElse(Collections.emptySet()))));


    }


    private void setAdditionalServiceUsage(Optional<AdditionalServiceUsage> usageSaved) {
        this.additionalServiceUsage = usageSaved;
        additionalServiceUsageBinder.readBean(usageSaved.get());
    }

    public void setBooking(Booking booking) {
        this.booking = Optional.of(booking);
        this.bookingNumber.setValue(booking.getBookingNumber());
        onShowServiceBtnClick(new ClickEvent<>(showServiceBtn));
        refreshFormItems();
        configureButtons();
    }


    @Override
    public void onCurrDateChanged(LocalDate newDate) {
        this.currentDate = newDate;
        date.setValue(newDate);
    }

    @Override
    public void onSupervisorModeChanged(boolean supervisorMode) {
        this.isSupervisor = supervisorMode;
        configureButtons();
        refreshFormItems();
    }

    protected void updateCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }
}
