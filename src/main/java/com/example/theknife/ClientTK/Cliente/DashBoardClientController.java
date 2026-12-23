package com.example.theknife.ClientTK.Cliente;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.ClientTK.CommonController.LoginPageController;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;

/**
 * Controller per la dashboard del cliente.
 * Estende {@link LoginPageController} e gestisce l'interfaccia grafica per la ricerca
 * dei ristoranti secondo filtri specifici (città, cucina, prezzo, delivery, prenotazione),
 * nonché la navigazione tra le diverse schermate dell'applicazione.
 */
public class DashBoardClientController extends LoginPageController {

    /**
     * Istanza del gestore di sessione per accedere ai dati dell'utente loggato.
     */
    SessionManager session = SessionManager.getInstance();

    /**
     * Nome utente attualmente loggato.
     */
    private final String user = session.getUsername();

    /**
     * ID dell'utente attualmente loggato.
     */
    private final int id = session.getUserId();

    /**
     * Ruolo dell'utente attualmente loggato.
     */
    private final String ruolo = session.getRuolo();

    /**
     * Gestisce il logout dell'utente:
     * <ul>
     *     <li>Elimina i dati salvati nella sessione</li>
     *     <li>Reimposta i contatori</li>
     *     <li>Effettua il redirect alla pagina di login</li>
     * </ul>
     *
     * @param event l'evento generato dal pulsante di logout
     */
    public void handleLogOut(ActionEvent event) {
        if (!InputValidator.confermaAzione(
                "Conferma uscita",
                "Sei sicuro di voler uscire dal tuo account?",
                "Verrai reindirizzato alla schermata di accesso.")) {
            return;
        }
        SessionManager.getInstance().logout();
        SessionManager.counter2 = 0;
        SessionManager.counter = 0;
        try {
            super.goTo(event, "/com/example/theknife/ClientTK/Common/loginPage.fxml");
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    /**
     * Chiude in modo sicuro l'applicazione.
     *
     * @param event l'evento generato dalla richiesta di chiusura
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Inizializza la dashboard cliente:
     * <ul>
     *     <li>Imposta i filtri disponibili (cucina, prezzo, delivery, prenotazione)</li>
     *     <li>Configura l’icona del pulsante di ricerca</li>
     *     <li>Ripristina eventuali filtri salvati se si torna indietro</li>
     *     <li>Mostra i risultati filtrati o la top 10 iniziale</li>
     * </ul>
     */
    @FXML
    public void initialize() {
        SessionManager.menu = 0;
        System.out.println("Utente: "+user+ "Id: "+id+"Ruolo: "+ruolo);

        searchButton.getStyleClass().add("accent-button");
        Image lenteIngrandimento = new Image(getClass().getResource("/com/example/theknife/icone/lenteIngrandimento.png").toExternalForm());
        ImageView iconView = new ImageView();
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);
        searchButton.setGraphic(iconView);
        iconView.setImage(lenteIngrandimento);

        SessionManager.pagina = 2;

        cuisineBox.setItems(FXCollections.observableArrayList(TIPI_CUCINA));

        priceBox.setItems(FXCollections.observableArrayList(TIPI_PREZZI));

        deliveryBox.setItems(FXCollections.observableArrayList(TIPI_DELIVERY));

        bookingBox.setItems(FXCollections.observableArrayList(TIPI_BOOKING));

        starsBox.setItems(FXCollections.observableArrayList(TIPI_STELLE));

        if (SessionManager.counter2 == 1) {
            cityField.setText(SessionManager.luogoNomeStatico);
            cuisineBox.setValue(SessionManager.tipoCucinaStatico != null && !SessionManager.tipoCucinaStatico.isBlank()
                    ? SessionManager.tipoCucinaStatico : null);
            priceBox.setValue(SessionManager.prezzoStatico != null && !SessionManager.prezzoStatico.isBlank()
                    ? SessionManager.prezzoStatico : null);
            deliveryBox.setValue(SessionManager.deliveryStatico == null ? null : (SessionManager.deliveryStatico ? "Delivery" : "No delivery"));
            bookingBox.setValue(SessionManager.bookingStatico == null ? null : (SessionManager.bookingStatico ? "Booking" : "No booking online"));
            starsBox.setValue(formatMediaStelle(SessionManager.mediaStelleStatico));
            super.printListRist(
                    "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                    "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
            );

            //Azzero lo stato della barra di ricerca
            SessionManager.counter2 = 0;
            SessionManager.counter = 0;
        } else {
            super.printListRistVicini(
                    "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                    "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
            );
        }
    }

    /**
     * Esegue la ricerca dei ristoranti applicando i filtri selezionati.
     */
    @FXML
    private void onSearchClicked() {
        SessionManager.counter2 = 0;
        SessionManager.counter = 0;
        super.printListRist(
                "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml",
                "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"
        );
    }

    /**
     * Naviga alla pagina del profilo del cliente.
     *
     * @param event l'evento generato dal click sul pulsante profilo
     * @throws IOException se la pagina non può essere caricata
     */
    @FXML
    protected void onProfileClick(ActionEvent event) throws IOException {
        SessionManager.counter2 = 0;
        SessionManager.counter = 0;
        goTo(event,"profilePageClient.fxml");
    }

    /**
     * Naviga alla lista dei ristoranti per il cliente.
     *
     * @param event l'evento generato dal click sul pulsante ristoranti
     * @throws IOException se la pagina non può essere caricata
     */
    @FXML
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        SessionManager.counter2 = 0;
        SessionManager.counter = 0;
        goTo(event,"ristorantiPrefClient.fxml");
    }

    /**
     * Torna alla dashboard cliente.
     *
     * @param event l'evento generato dal click sul pulsante di ritorno
     * @throws IOException se la pagina non può essere caricata
     */
    @FXML
    protected void goBack(ActionEvent event) throws IOException {
        SessionManager.counter2 = 0;
        SessionManager.counter = 0;
        super.goTo(event, "dashBoardClient.fxml");
    }

    @FXML
    protected void onPrenotazioniClick(ActionEvent event) throws IOException {
        SessionManager.counter = 0;
        SessionManager.counter2 = 0;
        goTo(event, "prenotazioniClient.fxml");
    }

    @FXML
    protected void onRecensioniClick(ActionEvent event) throws IOException {
        SessionManager.counter = 0;
        SessionManager.counter2 = 0;
        goTo(event, "recensioniClient.fxml");
    }
}
