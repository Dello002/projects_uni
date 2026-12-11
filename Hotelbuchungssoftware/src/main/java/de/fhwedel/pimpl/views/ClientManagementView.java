package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.repos.ClientRepo;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("ClientManagement")
public class ClientManagementView extends Composite<Component> implements MainContextListener {

    //Lokale Variablen
    private Optional<Client> selectedClient = Optional.empty();

    //Suchfelder
    private final TextField searchFirstName = new TextField();
    private final TextField searchLastName = new TextField();
    private final TextField searchClientNumber = new TextField();
    private TextField searchKeyword = new TextField();
    //Buttons
    private final Button clientSearchBtn = new Button("Suchen", this::onClientSearchClick);


    //private Button backToClient = new Button("Zurück zur Kundenansicht", this::onBackToClientClick);


    //Layouts
    private final Grid<Client> clients = new Grid<>();

    private final HorizontalLayout clientSearchForm = new HorizontalLayout(searchFirstName, searchLastName, searchClientNumber, searchKeyword, clientSearchBtn);
    private VerticalLayout clientSearchSection = new VerticalLayout(clientSearchForm, clients);

    private final VerticalLayout view;

    private final BookingNavigateView bookingNavigateView;
    private final ClientView clientView;


    Binder<Client> clientBinder = new BeanValidationBinder<>(Client.class);
    private final ClientRepo clientRepo;


    public ClientManagementView(ClientRepo clientRepo, ClientView clientView, BookingNavigateView bookingNavigateView) {


        //bookingNavigateView.listenToNew(()-> showBooking(bookingNavigateView.getSelectedBooking()));

        //clientView.listenToContinue(()->continueToRoomSelection(clientView.getClient()));


        this.bookingNavigateView = bookingNavigateView;
        this.clientView = clientView;
        this.clientRepo = clientRepo;


        //Kundentabelle mit Suchfunktion
        clients.addColumn(Client::getClientNumber).setHeader("Kundennummer").setSortable(true);
        clients.addColumn(Client::getFirstName).setHeader("Vorname").setSortable(true);
        clients.addColumn(Client::getLastName).setHeader("Nachname").setSortable(true);
        clients.addColumn(Client::getStreet).setHeader("Straße").setSortable(true);
        clients.addColumn(Client::getPostalCode).setHeader("PLZ").setSortable(true);
        clients.addColumn(Client::getCity).setHeader("Ort").setSortable(true);
        clients.addColumn(Client::getDiscount).setHeader("Rabatt").setSortable(true);
        //Auswahlodul einzeln
        clients.setSelectionMode(Grid.SelectionMode.SINGLE);
        //Auswahlevent
        clients.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) selectClient(event.getFirstSelectedItem());
        });
        //Anpassungen
        //clientSearchForm.setSpacing(false);
        searchFirstName.setPlaceholder("Vorname");
        searchLastName.setPlaceholder("Nachname");
        searchClientNumber.setPlaceholder("Kundennummer");
        searchKeyword.setPlaceholder("SchlüsselWort");


        selectClient(Optional.empty());
        //Beim Einfügen von neuen Kunden oder aktualisieren eines Kunden
        //Einen refresh der Kundenliste durchführen
        clientView.listenToNew(this::searchAll);

        //View, Kundensuchbereich, Kundendatenpflege, Buchungen zum Kunden
        view = new VerticalLayout(clientSearchSection, clientView, bookingNavigateView);


    }

    private void continueToRoomSelection(Optional<Client> client) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);

        Optional<Client> c = clientView.getClient().flatMap(cl -> cl.getId() != null ? clientRepo.findById(cl.getId()) : Optional.of(cl));

        c.ifPresentOrElse(cl -> {
            ///                  view.removeAll();
            //                   roomView.setClient(Optional.of(cl));
            //                  view.add(backToClient,roomView);
        }, () -> {
            d.add(new Text("Kein Kunde ausgewählt"));
            d.setHeaderTitle("Bitte einen Kunden auswählen, um mit der Zimmerauswahl weiter zu machen");
            d.open();
        });

    }

    @Override
    protected Component initContent() {
        return view;
    }

    protected void selectClient(Optional<Client> client) {
        this.selectedClient = client;
        client.ifPresent(c -> clientView.setClient(Optional.of(c)));

        //Optional
        bookingNavigateView.setClient(client);
    }

    private void searchByKeyword(Optional<String> query) {
        List<Client> items = query.map(str ->
                clientRepo.findAll().stream()
                        .filter(c ->
                                c.getFirstName().toLowerCase().contains(str.toLowerCase())
                                        || c.getLastName().toLowerCase().contains(str.toLowerCase())
                                        || c.getClientNumber().toLowerCase().contains(str.toLowerCase())
                        )
                        .toList()
        ).orElse(Collections.emptyList());

        clients.setItems(DataProvider.ofCollection(items));
    }


    protected void searchByFirstname(Optional<String> query) {
        List<Client> items = query.map(clientRepo::findByFirstNameContaining).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    protected void searchByLastName(Optional<String> query) {
        List<Client> items = query.map(clientRepo::findByLastNameContaining).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    protected void searchByClientNumber(Optional<String> query) {
        List<Client> items = query.map(clientRepo::findByClientNumber).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    protected void searchAll() {
        clients.setItems(DataProvider.ofCollection(clientRepo.findAll()));
    }

    private void onClientSearchClick(ClickEvent<Button> event) {

        if (searchKeyword.getOptionalValue().isPresent()) {
            searchByKeyword(searchKeyword.getOptionalValue());
        } else if (searchFirstName.getOptionalValue().isPresent()) {
            searchByFirstname(searchFirstName.getOptionalValue());
        } else if (searchLastName.getOptionalValue().isPresent()) {
            searchByLastName(searchLastName.getOptionalValue());
        } else if (searchClientNumber.getOptionalValue().isPresent()) {
            searchByClientNumber(searchClientNumber.getOptionalValue());
        } else {
            searchAll();
        }
    }


    protected void listenToContinue(Consumer<Client> listener) {
        clientView.listenersContinue.add(listener);
    }

    protected void listenToShowBooking(Consumer<Booking> listener) {
        bookingNavigateView.listenToShowBooking(listener);
    }


    public void updateClientBookings() {
        bookingNavigateView.updateClientBookings();
    }


    @Override
    public void onSupervisorModeChanged(boolean supervisorMode) {
        clientView.updateSupervisorMode(supervisorMode);
    }

}

