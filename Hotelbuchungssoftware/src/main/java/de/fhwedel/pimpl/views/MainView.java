package de.fhwedel.pimpl.views;

import java.time.LocalDate;
import java.util.*;

import com.vaadin.flow.component.AbstractField;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datepicker.DatePickerVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.tabs.TabsVariant;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;

@SuppressWarnings("serial")
@Route("home")
@UIScope
@StyleSheet("styles/main-view.css")
public class MainView extends Composite<Component> {


    private Tab t1 = new Tab("Buchungsmanagement");
    private Tab t2 = new Tab("Kundenmanagement");
    private Tab t3 = new Tab("Gastmanagement");
    private Tab t4 = new Tab("Zimmermanagement");
    private Tab t5 = new Tab("Zusatzleistungen");
    private Tabs ts = new Tabs(false, t1, t2, t3, t4, t5);
    private Map<Tab, Component> tabs = new HashMap<>();


    private AppLayout appLayout = new AppLayout();

    //Views
    private BookingManagementView bookingManagementView;
    private RoomView roomView;
    private AdditionalServiceView additionalServiceView;
    private GuestView guestView;
    //private ClientNavigationView clientNavigationView; Client ist abhängig von Bookingview
    private ClientManagementView clientManagementView;

    /**
     * Components.
     */
    private DatePicker currentDate = new DatePicker("Heute");

    private Button superVisorButton = new Button("Supervisor", new Icon(VaadinIcon.USER_STAR));

    private H2 appTitle = new H2("MyApp");
    private boolean supervisorMode = false;
    //Alle Klassen die bei Datum<Heute> & Supervisormode Änderungen, informiert werden müssen.
    List<MainContextListener> mainContextListener = new ArrayList<>();

    public MainView(BookingManagementView bookingManagementView, ClientManagementView clientManagementView, RoomView roomView,
                    GuestView guestView, AdditionalServiceView additionalServiceView) {

        this.clientManagementView = clientManagementView;
        this.bookingManagementView = bookingManagementView;
        this.additionalServiceView = additionalServiceView;
        this.roomView = roomView;
        this.guestView = guestView;

        mainContextListener.addAll(List.of(clientManagementView, bookingManagementView, additionalServiceView, roomView, guestView));

        //Beim Anklicken von Buchung anlegen, weiterleitung zur Kundenansicht
        bookingManagementView.listenToNewBooking(() -> {
            ts.setSelectedTab(t2);
        });

        //Beim Anklicken von weiter zur Zimmerauswahl, weiterleitung zur Raumansicht
        clientManagementView.listenToContinue(cl -> {
                    System.out.println("Client:" + cl);
                    ts.setSelectedTab(t4);
                    roomView.setClient(Optional.of(cl));
                }
        );

        //Beim Anklicken auf weiter zur Buchung, zur Buchungsansicht wechseln
        //Alle erfassten Daten werden übernommen
        roomView.listenToContinue(() -> {
            ts.setSelectedTab(t1);
            bookingManagementView.newBooking();
            bookingManagementView.setClient(roomView.getClient());
            bookingManagementView.setRoom(roomView.getRoom());
            bookingManagementView.setRoomPrice(roomView.getRoomPrice());
            bookingManagementView.setScheduledArrival((roomView.getScheduledArrival()));
            bookingManagementView.setScheduledDeparture(roomView.getScheduledDeparture());

        });

        //Beim Doppelklick auf ein Buchungsitem weiter zur Buchungsansicht
        clientManagementView.listenToShowBooking(b -> {
            ts.setSelectedTab(t1);
            bookingManagementView.setBooking(b);
        });


        bookingManagementView.listenToAddGuest(b -> {
            ts.setSelectedTab(t3);
            guestView.setBooking(Optional.of(b));
        });


        bookingManagementView.listenToAddService(b -> {
            additionalServiceView.setBooking(b);
            ts.setSelectedTab(t5);
        });

        bookingManagementView.listenToBookingChanges(clientManagementView::updateClientBookings);

        //this.clientNavigationView = clientNavigationView;

        // Add App title and current date button to the AppBar
        tabs.put(t1, bookingManagementView);
        tabs.put(t2, clientManagementView);
        tabs.put(t3, guestView); //
        tabs.put(t4, roomView);//
        tabs.put(t5, additionalServiceView);//

        createHeader();

    }


    private void createHeader() {
        // App-Titel
        appTitle.addClassName("app-title");

        //Datumauswahl
        currentDate.setValue(LocalDate.now());
        currentDate.addValueChangeListener(this::onCurrentDateChange);
        currentDate.addClassName("current-date");
        currentDate.addThemeVariants(DatePickerVariant.LUMO_SMALL);

        //Supervisor Button mit Click-Handler
        superVisorButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        superVisorButton.addClickListener(this::onSupervisorButtonClick);
        updateSupervisorButtonStyle(); // Initial styling

        //Tabs
        ts.setOrientation(Tabs.Orientation.HORIZONTAL);
        ts.addSelectedChangeListener(this::tabChanged);
        ts.addThemeVariants(TabsVariant.LUMO_MINIMAL);

        // Layout-Bereiche
        HorizontalLayout leftSection = new HorizontalLayout(appTitle, currentDate);
        leftSection.addClassName("header-left");
        leftSection.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout centerSection = new HorizontalLayout(ts);
        centerSection.addClassName("header-center");
        centerSection.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout rightSection = new HorizontalLayout(superVisorButton);
        rightSection.addClassName("header-right");
        rightSection.setAlignItems(FlexComponent.Alignment.CENTER);

        // Haupt-Header
        HorizontalLayout header = new HorizontalLayout(leftSection, centerSection, rightSection);
        header.addClassName("main-header");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.setPadding(true);
        header.setSpacing(true);

        // Flex-Verteilung
        header.setFlexGrow(0, leftSection);
        header.setFlexGrow(1, centerSection);
        header.setFlexGrow(0, rightSection);

        appLayout.addToNavbar(header);
        ts.setSelectedTab(t1);
    }

    private void onSupervisorButtonClick(ClickEvent<Button> event) {
        String dialogTitle = supervisorMode ? "Supervisor Mode deaktivieren" : "Supervisor Mode aktivieren";
        String dialogText = supervisorMode ?
                "Möchten Sie den Supervisor Mode deaktivieren?" :
                "Möchten Sie den Supervisor Mode aktivieren?";

        ConfirmDialog confirmDialog = new ConfirmDialog();
        confirmDialog.setHeader(dialogTitle);
        confirmDialog.setText(dialogText);

        confirmDialog.setCancelable(true);
        confirmDialog.setCancelText("Abbrechen");
        confirmDialog.setConfirmText(supervisorMode ? "Deaktivieren" : "Aktivieren");

        // Unterschiedliche Button-Farben je nach Aktion.
        if (supervisorMode) {
            confirmDialog.setConfirmButtonTheme("error primary");
        } else {
            confirmDialog.setConfirmButtonTheme("success primary");
        }

        confirmDialog.addConfirmListener(e -> {
            supervisorMode = !supervisorMode;
            updateSupervisorButtonStyle();
            onSupervisorModeChanged(supervisorMode);
        });

        confirmDialog.open();
    }

    private void updateSupervisorButtonStyle() {
        // Alle Theme-Varianten entfernen.
        superVisorButton.removeThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_SUCCESS
        );

        if (supervisorMode) {
            // Aktiviert: Grüne Farbe.
            superVisorButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        } else {
            //Deaktiviert Standard.
            superVisorButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        }
    }

    private void onSupervisorModeChanged(boolean isActive) {
        Notification notification = Notification.show(
                isActive ? "Supervisor Mode aktiviert" : "Supervisor Mode deaktiviert",
                3000,
                Notification.Position.BOTTOM_CENTER
        );

        if (isActive) {
            //updateViews(); //TODO hier weitere Views ergänzen.
            //guestView.updateSuperVisorMode(isActive);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } else {
            System.out.println("Supervisor Mode DEAKTIVIERT");
            //guestView.updateSuperVisorMode(isActive);
            notification.addThemeVariants(NotificationVariant.LUMO_WARNING);
            // Hier Supervisor-Funktionen deaktivieren
        }
        mainContextListener.forEach(view -> view.onSupervisorModeChanged(isActive));

    }

    // Getter für andere Klassen
    public boolean isSupervisorMode() {
        return supervisorMode;
    }

    private void onCurrentDateChange(
            AbstractField.ComponentValueChangeEvent<DatePicker, LocalDate> datePickerLocalDateComponentValueChangeEvent) {

        mainContextListener.forEach(view -> view.onCurrDateChanged(currentDate.getValue()));

        //	bookingManagementView.updateCurrentDate(currentDate.getValue());
        //		guestView.updateCurrentDate(currentDate.getValue());
        //		roomView.updateCurrentDate(currentDate.getValue());
        //		additionalServiceView.updateCurrentDate((currentDate.getValue()));
    }

    @Override
    protected Component initContent() {
        return appLayout;
    }

    private void tabChanged(Tabs.SelectedChangeEvent event) {
        appLayout.setContent(tabs.get(event.getSelectedTab()));
    }


}
