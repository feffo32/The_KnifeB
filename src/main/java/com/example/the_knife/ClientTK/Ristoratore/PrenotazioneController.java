package com.example.the_knife.ClientTK.Ristoratore;

import com.example.the_knife.ClientTK.Utente.SessionManager;
import com.example.the_knife.ClientTK.common.model.Prenotazione;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;

public class PrenotazioneController extends DashBoardRistController{

    /** Etichetta di benvenuto per l'intestazione della pagina. */
    @FXML
    private Label welcomeLabel;

    /** Istanza della sessione utente corrente. */
    SessionManager session = SessionManager.getInstance();

    /** Username dell'utente loggato. */
    private final String user = session.getUsername();

    /** ID dell'utente loggato. */
    private final int id = session.getUserId();

    /** Ruolo dell'utente loggato (es. "ristoratore"). */
    private final String ruolo = session.getRuolo();

    /**
     * Metodo di inizializzazione chiamato automaticamente da JavaFX.
     * Inizializza l'interfaccia utente e popola la lista delle recensioni.
     */
    public void initialize() {
        welcomeLabel.setText("LE RECENSIONI AL RISTORANTE");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
    }

    /**
     * Gestisce il pulsante "Indietro", reindirizzando alla schermata dei ristoranti.
     *
     * @param event evento generato dal click
     * @throws IOException se il caricamento della schermata fallisce
     */
    @FXML
    protected void goBack(ActionEvent event) throws IOException {
        SessionManager.idRist = null;
        super.goTo(event, "dashBoardRist.fxml");
    }

}
