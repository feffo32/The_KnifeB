/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Ristoratore;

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
 * Controller per la dashboard principale del ristoratore.
 *
 * <p>Questa classe gestisce l'interfaccia iniziale mostrata dopo il login
 * di un utente con ruolo "ristoratore". Permette l'accesso rapido alle funzionalità
 * principali come la gestione dei ristoranti, la modifica del profilo, la ricerca
 * con filtri avanzati e l'aggiunta di nuovi ristoranti.</p>
 *
 * <p>Estende {@link LoginPageController} per riutilizzare le funzionalità comuni
 * come il cambio schermata o l’uscita dal programma.</p>
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class DashBoardRistController extends LoginPageController {

    /** Gestore della sessione corrente. */
    SessionManager session = SessionManager.getInstance();

    /** Username dell’utente loggato. */
    private String user = session.getUsername();

    /** ID dell’utente loggato. */
    private int id = session.getUserId();

    /** Ruolo dell’utente loggato. */
    private String ruolo = session.getRuolo();

    /**
     * Esegue il logout dell'utente e reindirizza alla schermata di login previa finestra di conferma.
     *
     * @param event Evento del click sul pulsante logout.
     */
    public void handleLogOut(ActionEvent event) {
        if (!InputValidator.confermaAzione(
                "Conferma uscita",
                "Sei sicuro di voler uscire dal tuo account?",
                "Verrai reindirizzato alla schermata di accesso.")) {
            return;
        }
        SessionManager.getInstance().logout();//cancello i dati dalla sessione
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        SessionManager.counter2 = 0;
        try {
            super.goTo(event, "/com/example/theknife/ClientTK/Common/loginPage.fxml");//metto il path relativo intero per uscire e tornare alla login che si trova in una cartella meno profonda di quella dei ristoratori
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    /**
     * Chiude l'applicazione in maniera sicura previa finestra di conferma.
     *
     * @param event Evento associato alla chiusura.
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }
    /**
     * Inizializza la dashboard del ristoratore configurando i filtri di ricerca e
     * caricando i ristoranti vicini al domicilio (oppure l'ultima ricerca effettuata).
     *
     * @throws IOException se si verifica un errore nel caricamento iniziale
     */
    @FXML
    public void initialize() throws IOException {
        SessionManager.menu = 0;
        System.out.println("Utente: "+user+ "Id: "+id+"Ruolo: "+ruolo);


        //ICONA LENTE INGRANDIMENTO
        searchButton.getStyleClass().add("accent-button");
        Image lenteIngrandimento = new Image(getClass().getResource("/com/example/theknife/icone/lenteIngrandimento.png").toExternalForm());
        ImageView iconView = new ImageView();//creo l'immagine visibile in nel bottone quando poi gli assegnerò le due immagini
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);//setto il ridimensionamento
        searchButton.setGraphic(iconView);
        iconView.setImage(lenteIngrandimento);


        SessionManager.pagina = 1;
        cuisineBox.setItems(FXCollections.observableArrayList(TIPI_CUCINA));


        priceBox.setItems(FXCollections.observableArrayList(TIPI_PREZZI));


        deliveryBox.setItems(FXCollections.observableArrayList(TIPI_DELIVERY));


        bookingBox.setItems(FXCollections.observableArrayList(TIPI_BOOKING));

        starsBox.setItems(FXCollections.observableArrayList(TIPI_STELLE));

        // Ripristino dei filtri se si sta tornando indietro
        if (SessionManager.counter1 == 1) {
            cityField.setText(SessionManager.luogoNomeStatico);
            cuisineBox.setValue(SessionManager.tipoCucinaStatico != null && !SessionManager.tipoCucinaStatico.isBlank()
                    ? SessionManager.tipoCucinaStatico : null);
            priceBox.setValue(SessionManager.prezzoStatico != null && !SessionManager.prezzoStatico.isBlank()
                    ? SessionManager.prezzoStatico : null);
            deliveryBox.setValue(SessionManager.deliveryStatico == null ? null : (SessionManager.deliveryStatico ? "Delivery" : "No delivery"));
            bookingBox.setValue(SessionManager.bookingStatico == null ? null : (SessionManager.bookingStatico ? "Booking" : "No booking online"));
            starsBox.setValue(formatMediaStelle(SessionManager.mediaStelleStatico));
            super.printListRist("/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml", "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"); // mostra la lista con i filtri precedenti
            SessionManager.counter = 0;
            SessionManager.counter1 = 0;
        } else {
            super.printListRistVicini("/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml", "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml"); // mostra i ristoranti vicini al domicilio
        }
    }
    /**
     * Avvia la ricerca filtrata dei ristoranti in base ai parametri selezionati al click del bottone.
     */
    @FXML
    private void onSearchClicked() {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.printListRist("/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml", "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml");
    }
    /**
     * Reindirizza alla schermata del profilo utente.
     *
     * @param event Evento di click sul pulsante profilo.
     * @throws IOException se la schermata non può essere caricata.
     */
    @FXML
    protected void onProfileClick(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.goTo(event,"profilePageRist.fxml");
    }
    /**
     * Reindirizza alla schermata dei ristoranti gestiti dal ristoratore.
     *
     * @param event Evento di click.
     * @throws IOException se la schermata non può essere caricata.
     */
    @FXML
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.goTo(event,"ristorantiRist.fxml");
    }
    /**
     * Reindirizza alla lista dei ristoranti preferiti.
     *
     * @param event Evento di click.
     * @throws IOException se la schermata non può essere caricata.
     */
    @FXML
    protected void onPreferitiClick(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.goTo(event,"ristorantiPrefRist.fxml");
    }
    /**
     * Torna alla schermata della dashboard ristoratore.
     *
     * @param event Evento di click.
     * @throws IOException se la schermata non può essere caricata.
     */
    @FXML
    protected void goBack(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.goTo(event, "dashBoardRist.fxml");
    }
    /**
     * Reindirizza alla schermata per l'aggiunta di un nuovo ristorante.
     *
     * @param event Evento di click.
     * @throws IOException se la schermata non può essere caricata.
     */
    @FXML
    protected void onAddRistClick(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        SessionManager.counter = 0;
        super.goTo(event,"newRestaurant.fxml");
    }


}
