/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Cliente;


import com.example.theknife.ClientTK.Ristoratore.ProfilePageRistController;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;


import java.io.IOException;

/**
 * Controller della pagina profilo per la sezione Cliente.
 * Estende {@link ProfilePageRistController} per riutilizzare visualizzazione, modifica
 * ed eliminazione account tramite RMI, adattando la navigazione alle schermate cliente.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ProfilePageClientController extends ProfilePageRistController {

    /** Etichetta di benvenuto che mostra il nome utente. */
    @FXML
    private Label welcomeLabel;

    /** Layout principale della pagina contenente i dettagli dell'utente. */
    @FXML
    private GridPane grid;

    /** Riferimento al controller principale per eventuali aggiornamenti incrociati. */
    private ProfilePageRistController mainController;

    /** Istanza della sessione utente corrente. */
    SessionManager session = SessionManager.getInstance();

    /** Username dell'utente attualmente autenticato. */
    private String user = session.getUsername();

    /** ID dell'utente attualmente autenticato. */
    private int id = session.getUserId();

    /** Ruolo dell'utente attualmente autenticato. */
    private String ruolo = session.getRuolo();

    /**
     * Esegue il logout dell'utente previa conferma e torna alla schermata di login.
     *
     * @param event evento generato dal clic sul pulsante di logout
     */
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
    }
    /**
     * Chiude l'applicazione previa conferma.
     *
     * @param event evento generato dalla richiesta di chiusura
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }
    /**
     * Inizializza la schermata impostando il titolo di benvenuto e caricando
     * i dettagli aggiornati del profilo utente.
     */
    @FXML
    public void initialize() {
        welcomeLabel.setText("IL TUO PROFILO " + user.toUpperCase());
        System.out.println("Utente: "+user+ "Id: "+id+"Ruolo: "+ruolo);
        printDettaglioUtente("/com/example/theknife/ClientTK/Common/popUpProf.fxml");
    }
    /**
     * Imposta il controller principale associato alla pagina del profilo.
     *
     * @param controller controller principale da associare
     */
    public void setMainController(ProfilePageRistController controller) {
        this.mainController = controller;
    }

    /**
     * Gestisce il clic sul pulsante profilo rimanendo nella pagina corrente.
     *
     * @param event evento generato dal clic
     * @throws IOException in caso di errore durante la navigazione
     */
    @FXML
    protected void onProfileClick(ActionEvent event) throws IOException {
        super.onProfileClick(event);
    }
    /**
     * Torna alla dashboard principale del cliente.
     *
     * @param event evento generato dal clic sul pulsante indietro
     * @throws IOException in caso di errore durante la navigazione
     */
    @FXML
    protected void goBack(ActionEvent event) throws IOException {
        super.goTo(event, "dashBoardClient.fxml");
    }
    /**
     * Naviga alla pagina dei ristoranti preferiti del cliente.
     *
     * @param event evento generato dal clic sul pulsante preferiti
     * @throws IOException in caso di errore durante la navigazione
     */

    @FXML
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.goTo(event,"ristorantiPrefClient.fxml");
    }

    /**
     * Naviga alla pagina delle prenotazioni del cliente.
     *
     * @param event evento generato dal clic sul pulsante prenotazioni
     * @throws IOException in caso di errore durante la navigazione
     */
    @FXML
    protected void onPrenotazioniClick(ActionEvent event) throws IOException {
        SessionManager.counter = 0;
        SessionManager.counter2 = 0;
        super.goTo(event, "prenotazioniClient.fxml");
    }

    /**
     * Naviga alla pagina delle recensioni scritte dal cliente.
     *
     * @param event evento generato dal clic sul pulsante recensioni
     * @throws IOException in caso di errore durante la navigazione
     */
    @FXML
    protected void onRecensioniClick(ActionEvent event) throws IOException {
        SessionManager.counter = 0;
        SessionManager.counter2 = 0;
        super.goTo(event, "recensioniClient.fxml");
    }

}