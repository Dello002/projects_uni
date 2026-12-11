package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Composite;

import com.vaadin.flow.component.ClickEvent;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Booking;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.repos.ClientRepo;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("client")
public class ClientNavigationView extends Composite<Component> {

    private TextField searchFirstName = new TextField();
    private TextField searchLastName = new TextField();
    private TextField searchClientNumber = new TextField();
    private TextField searchKeyword = new TextField();

    private Button clientSearch = new Button("Suchen", this::onClientSearchClick);
    private Button backToClient = new Button("Zurück zur Kundenansicht", this::onBackToClientClick);


    private Grid<Client> clients = new Grid<>();


    private HorizontalLayout clientSearchForm = new HorizontalLayout(searchFirstName, searchLastName, searchClientNumber, searchKeyword, clientSearch);
    private VerticalLayout clientSearchSection = new VerticalLayout(clientSearchForm, clients);


    Binder<Client> clientBinder = new BeanValidationBinder<>(Client.class);
    private ClientRepo clientRepo;

    private VerticalLayout view;


    private Optional<Client> selectedClient = Optional.empty();
    private BookingNavigateView bookingNavigateView;
    private ClientView clientView;
    private BookingView bookingView;

    private RoomView roomView;
    //protected ComponentEventListener<ClickEvent<Button>> bookingShowListener;

    //private ClickEvent<Button> event = new ClickEvent<>(bookingNavigateView.bookingShow);


    public ClientNavigationView(ClientRepo clientRepo, ClientView clientView,
                                BookingNavigateView bookingNavigateView, BookingView bookingView, RoomView roomView) {


        bookingNavigateView.listenToNew(() -> showBooking(bookingNavigateView.getSelectedBooking()));

        //clientView.listenToContinue(()->continueToRoomSelection(clientView.getClient()));


        this.bookingView = bookingView;
        this.clientView = clientView;
        this.clientRepo = clientRepo;
        this.bookingNavigateView = bookingNavigateView;
        this.roomView = roomView;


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


    @Override
    protected Component initContent() {
        return view;
    }

    private void selectClient(Optional<Client> client) {
        this.selectedClient = client;
        client.ifPresent(c -> clientView.setClient(Optional.of(c)));

        //Optional
        bookingNavigateView.setClient(client);
    }

    private void searchByKeyword(Optional<String> query) {
        List<Client> items = query.map(str ->
                clientRepo.findAll().stream()
                        .filter(c ->
                                c.getFirstName().contains(str)
                                        || c.getLastName().contains(str)
                                        || c.getClientNumber().contains(str)
                        )
                        .toList()
        ).orElse(Collections.emptyList());

        clients.setItems(DataProvider.ofCollection(items));
    }


    public void searchByFirstname(Optional<String> query) {
        List<Client> items = query.map(str -> clientRepo.findByFirstName(str)).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    public void searchByLastName(Optional<String> query) {
        List<Client> items = query.map(str -> clientRepo.findByLastName(str)).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    public void searchByClientNumber(Optional<String> query) {
        List<Client> items = query.map(str -> clientRepo.findByClientNumber(str)).orElse(
                Collections.emptyList());
        clients.setItems(DataProvider.ofCollection(items));
    }


    private void searchAll() {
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


    public void showBooking(Optional<Booking> selectedBooking) {
        view.removeAll();
        bookingView.setBooking(selectedBooking);
        view.add(backToClient, bookingView);
    }


    public void onBookingShow(ClickEvent<Button> buttonClickEvent) {
        showBooking(bookingNavigateView.getSelectedBooking());
    }


    public void onBackToClientClick(ClickEvent<Button> buttonClickEvent) {
        bookingNavigateView.selectBooking(Optional.empty());
        roomView.setClient(Optional.empty());
        view.removeAll();
        view.add(new ClientNavigationView(clientRepo, clientView, bookingNavigateView, bookingView, roomView));
        //selectBooking(Optional.empty());
    }


    protected void listenToShowBooking(Consumer<Booking> listener) {
        bookingNavigateView.listenToShowBooking(listener);
    }


}
