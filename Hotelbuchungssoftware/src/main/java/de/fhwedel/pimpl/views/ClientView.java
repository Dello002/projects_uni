package de.fhwedel.pimpl.views;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyId;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.fhwedel.pimpl.model.Client;
import de.fhwedel.pimpl.repos.BookingRepo;
import de.fhwedel.pimpl.repos.ClientRepo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;


@SuppressWarnings("serial")
@SpringComponent
@UIScope
@Route("Client")
public class ClientView extends Composite<Component> {


    private final BookingRepo bookingRepo;
    private TextField clientNumber = new TextField();
    @PropertyId("firstName")
    private TextField firstName  =new TextField();
    @PropertyId("lastName")
    private TextField lastName  =new TextField();
    @PropertyId("street")
    private TextField street  =new TextField();
    @PropertyId("postalCode")
    private TextField postalCode  =new TextField();
    @PropertyId("city")
    private TextField city  =new TextField();
    @PropertyId("discount")
    private IntegerField discount  =new IntegerField();



    private FormLayout clientForm = new FormLayout();

    //Funktionen-Buttons
    private Button clientNew = new Button("Neuer Kunde", this::onClientNewClick);
    private Button clientUpdate = new Button("Kunde aktualisieren",this::onClientUpdateClick);
    private Button clientSave = new Button("Kunde sichern", this::onClientSafeClick);

    private Button supervisorActivate = new Button("Supervisor-Mode", this::onSupervisorActivateClick);

    private Button clientReset = new Button("zurück", this::onBackBtnClick);

    private Button clientDelete = new Button("Kunde löschen", this::onClientDeleteClick);

    private Button navigateBtn = new Button("Weiter zur Zimmerauswahl", this::onNavigateBtnClick);

    protected Set<Consumer<Client>> listenersContinue = new HashSet<>();

    private void listenToContinue(Consumer<Client> listener){listenersContinue.add(listener);}
    private void onNavigateBtnClick(ClickEvent<Button> nativeButtonClickEvent) {

        Dialog d = new Dialog();
        d.setCloseOnEsc(true);

        this.client.ifPresentOrElse(cl ->
                {
                    if(cl.getId() != null) {
                        listenersContinue.forEach(l -> l.accept(this.client.get()));
                    }
                }, () -> {
                             d.add(new Text("Kein Kunde ausgewählt"));
                             d.setHeaderTitle("Bitte einen Kunden auswählen, um mit der Zimmerauswahl weiter zu machen");
                             d.open();
                         }
        );



    }




    private boolean isSupervisor = false;

    private HorizontalLayout clientControl = new HorizontalLayout(clientNew,clientUpdate,clientSave, supervisorActivate, clientReset, clientDelete, navigateBtn);

    private List<Button> allClientControlButtons = new ArrayList<>(List.of(clientNew,clientUpdate,clientSave,clientReset,clientDelete,navigateBtn));

    private VerticalLayout view = new VerticalLayout(clientForm,clientControl);



    private ClientRepo clientRepo;


    Binder<Client> clientBinder = new BeanValidationBinder<>(Client.class);


    private Optional<Client> client;


    private Set<Runnable> listenersNew = new HashSet<>();



    private FormLayout.FormItem discountItem ;



    private void setAsRequired(List<TextField> fields){
        fields.forEach(f -> f.setRequired(true));
    }

    private void createClientForm(){


        //KundendatenForm
        clientNumber.setReadOnly(true);
        clientForm.addFormItem(clientNumber,"Kundennummer");
        clientForm.addFormItem(firstName,"Vorname");
        clientForm.addFormItem(lastName,"Nachname");

        discountItem = clientForm.addFormItem(discount,"Kundenrabatt");
        discountItem.setEnabled(isSupervisor);

        clientForm.addFormItem(street,"Straße");
        clientForm.addFormItem(postalCode,"PLZ");
        clientForm.addFormItem(city,"Ort");

    }

    private void configureButtons(){
       configureClientControlBtns(true, List.of(clientNew));
    }


    public ClientView (ClientRepo clientRepo, BookingRepo bookingRepo){

        this.clientRepo =  clientRepo;


        createClientForm();
        configureButtons();

        setAsRequired(List.of(clientNumber,firstName,lastName,street,city,postalCode));


         //clientBinder.forField(clientNumber).asRequired().bind(Client::getClientNumber,Client::setClientNumber);

         clientBinder.forField(firstName).asRequired().withValidator( c -> c != null && c.length() > 2,"Mindestens 2 Zeichen!").bind(Client::getFirstName, Client::setFirstName);
         clientBinder.forField(lastName).asRequired().withValidator( c -> c != null && c.length() > 2,"Mindestens 2 Zeichen").bind(Client::getLastName,Client::setLastName);
         clientBinder.forField(street).asRequired().withValidator(Objects::nonNull, "Straße darf nicht leer!").bind(Client::getStreet, Client::setStreet);
         clientBinder.forField(postalCode).asRequired().withValidator(Objects::nonNull, "Straße darf nicht leer!").bind(Client::getPostalCode, Client::setPostalCode);
         clientBinder.forField(city).asRequired().withValidator(Objects::nonNull, "Ort darf nicht leer!").bind(Client::getCity, Client::setCity);

         clientBinder.bindInstanceFields(this);
        this.bookingRepo = bookingRepo;
    }

    @Override
    protected Component initContent() {
        return view;
    }

    public void listenToNew(Runnable listener) {
        listenersNew.add(listener);
    }





    public void setClient(Optional<Client> client) {
        this.client = client.flatMap(cl -> cl.getId() != null ? clientRepo.findById(cl.getId()) : Optional.of(new Client()));


        //Wenn ein neuer Client der noch nicht in der DB ist gesetet wird
        if (this.client.isPresent() && this.client.get().getId() == null){
            //Kundennummer genenrieren
            this.client.get().generateClientNumber();
        }

        clientBinder.readBean(this.client.orElse(null));

        refreshControls();
    }

    private void refreshControls(){
        clientUpdate.setEnabled(client.map(a -> a.getId() != null).orElse(false));
        clientDelete.setEnabled(client.map(a -> a.getId() != null).orElse(false));
        navigateBtn.setEnabled(client.map(a -> a.getId() != null).orElse(false));
    }

    public Optional<Client> getClient() {
        return client;
    }




    private void onClientNewClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        configureClientControlBtns(true, List.of(clientSave,clientReset));
        Optional<Client> newClient = Optional.of(new Client());
        newClient.ifPresent(Client::generateClientNumber);
        setClient(newClient);
        //listenersNew.forEach(Runnable::run);
    }

    private void configureClientControlBtns(boolean enabled, List<Button> buttons) {
        //buttons.forEach(b -> b.setEnabled(enabled));
        allClientControlButtons.forEach(b-> {
            if (buttons.contains(b)) {
                b.setEnabled(enabled);
            } else {
                b.setEnabled(!enabled);
            }
        });
    }


    private void onClientUpdateClick(com.vaadin.flow.component.ClickEvent<Button> event){
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        //Um zu aktualisieren muss ein Client ausgewählt worden sein

        client.ifPresentOrElse((c) -> configureClientControlBtns(true, List.of(clientSave,clientReset)), () -> {
            d.add(new Text("Aktualisierung fehlgeschlagen"));
            d.setHeaderTitle("Bitte einen Kunden auswählen");
            d.open();
        });

    }
    private void onClientSafeClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        Dialog d = new Dialog();
        d.setCloseOnEsc(true);
        //ClientSaveButton wird ausgeschaltett, alle anderen Buttons an

        client.ifPresent(c -> {
            if (clientBinder.writeBeanIfValid(c)) {
                System.out.println("New Client:" + c);
                Client clientSaved = clientRepo.save(c);
                setClient(Optional.of(clientSaved));
                listenersNew.forEach(Runnable::run);
                configureClientControlBtns(false, List.of(clientSave,clientReset));
                //listenersUpdate.forEach(l -> l.accept(clientSaved));
            }else {
                d.add(new Text("Bitte Pflichtangaben machen"));
                d.setHeaderTitle("Speichern fehlgeschlagen!");
                d.open();
            }
        });
        //Alle Felder entleeren, readBean liest
        // ein leeres neues Client objekt  ein

    }

    private void onBackBtnClick(ClickEvent<Button> buttonClickEvent) {
        configureClientControlBtns(false, List.of(clientReset,clientSave,navigateBtn,clientDelete));
        //setClient(Optional.empty());
        client.ifPresent(c -> clientBinder.readBean(c));
    }





    private void onClientDeleteClick(com.vaadin.flow.component.ClickEvent<Button> event) {
        client.ifPresent(c -> {
            Dialog d = new Dialog();
            d.setCloseOnEsc(true);
            d.add(new Text("Kunde wirklich löschen?"));
            d.add(new HorizontalLayout(new Button("Ja, wirklich", ev -> {
                d.close();
                clientRepo.delete(c);
                setClient(Optional.empty());
                listenersNew.forEach(Runnable::run);
                //listenersDelete.forEach(Runnable::run);
            }), new Button("Oops, lieber doch nicht", ev -> d.close())));
            d.open();
        });
    }


    private void onSupervisorActivateClick(ClickEvent<Button> buttonClickEvent) {
        this.isSupervisor = !isSupervisor;
        discountItem.setEnabled(isSupervisor); //TODO Entfernen & Button auch
    }


    public void updateSupervisorMode(boolean supervisorMode) {
        this.isSupervisor = supervisorMode;
        discountItem.setEnabled(isSupervisor);

    }


}
