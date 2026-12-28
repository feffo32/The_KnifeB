/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Ristoratore;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Common.model.Ristorante;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller della schermata per l'aggiunta di un nuovo ristorante da parte di un ristoratore.
 * <p>
 * Consente all'utente autenticato (ruolo Ristoratore) di inserire le informazioni
 * relative a un nuovo ristorante, validarle e salvarle sul database PostgreSQL.
 * </p>
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class newRestaurantController extends DashBoardRistController {

    /** Etichetta di benvenuto nella schermata. */
    @FXML
    private Label welcomeLabel;

    /** Campo per il nome del ristorante. */
    @FXML
    private TextField nameRist;

    /** Campo per l'indirizzo del ristorante. */
    @FXML
    private TextField addressRist;

    /** Campo per la località ("Città, Stato"). */
    @FXML
    private TextField locationRist;

    /** Campo per il prezzo medio. */
    @FXML
    private TextField priceRist;

    /** Campo per l'email di contatto. */
    @FXML
    private TextField mailRist;

    /** Campo per il tipo di cucina. */
    @FXML
    private ComboBox<String> cousineRist;

    /** Campo per il numero di telefono. */
    @FXML
    private TextField telRist;

    /** Campo per l'URL del sito del ristorante. */
    @FXML
    private TextField UrlRist;

    /** Campo per i servizi offerti. */
    @FXML
    private TextField serviceRist;

    /** Campo per la descrizione. */
    @FXML
    private TextField descriptionRist;

    /** Campo per le stelle (valutazione). */
    @FXML
    private TextField starsRist;
    /** Campo per numero posti massimo del ristorante */
    @FXML
    private TextField postiRist;
    /** ToggleGroup per indicare se è disponibile la consegna a domicilio. */
    @FXML
    private ToggleGroup DeliveryToggleGroup;

    /** ToggleGroup per indicare se è possibile prenotare online. */
    @FXML
    private ToggleGroup BookingToggleGroup;

    /** Istanza singleton della sessione utente. */
    SessionManager session = SessionManager.getInstance();

    /** Username attuale dell’utente loggato. */
    private final String user = session.getUsername();

    /** ID univoco dell’utente loggato. */
    private final int id = session.getUserId();

    /** Ruolo dell’utente loggato. */
    private final String ruolo = session.getRuolo();

    /**
     * Esegue il logout dell'utente corrente previa finestra di conferma.
     *
     * @param event evento generato dal click su Esci
     */
    @Override
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
    }

    /**
     * Chiude il programma in modo sicuro previa finestra di conferma.
     *
     * @param event evento generato dal click su Chiudi
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Inizializza la schermata di inserimento di un nuovo ristorante.
     */
    @FXML
    @Override
    public void initialize() {
        welcomeLabel.setText("AGGIUNGI UN RISTORANTE");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
    }

    /**
     * Torna alla schermata precedente dei ristoranti del ristoratore.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        super.goTo(event, "ristorantiRist.fxml");
    }

    /**
     * Naviga alla pagina profilo del ristoratore.
     *
     * @param event evento generato dal click su Profilo
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onProfileClick(ActionEvent event) throws IOException {
        super.onProfileClick(event);
    }

    /**
     * Naviga alla lista dei ristoranti gestiti dal ristoratore.
     *
     * @param event evento generato dal click su Miei Ristoranti
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
    }

    /**
     * Raccoglie e valida tutti i campi del form, crea il nuovo {@link Ristorante}
     * e lo salva sul server.
     *
     * @param event evento generato dal click sul pulsante di conferma inserimento
     */
    @FXML
    protected void handleAddRist(ActionEvent event) {
        try {
            int idRistoratore = id;

            String name = nameRist.getText().trim();
            InputValidator.validaNomeRist(name);

            String addressInput = addressRist.getText().trim();
            InputValidator.validaIndirizzo(addressInput);

            String location = locationRist.getText().trim();
            InputValidator.validaLuogo(location);

            String price = priceRist.getText().trim();
            InputValidator.validaPrezzo(price);

            String cousine = cousineRist.getValue();
            InputValidator.validaCucina(cousine);

            String tel = telRist.getText() != null ? telRist.getText().trim().replaceAll("[\\s-]", "") : "";
            InputValidator.validaTelefono(tel);

            String url = UrlRist.getText().trim();
            InputValidator.validaUrl(url);

            String service = serviceRist.getText().trim();
            InputValidator.validaServizio(service);

            String description = descriptionRist.getText().trim();
            InputValidator.validaDescrizione(description);

            String stars = starsRist.getText().trim();
            InputValidator.validaStelle(stars);
            int stelle = Integer.parseInt(stars);

            String numPosti = postiRist.getText().trim();
            if (numPosti.isEmpty()) {
                InputValidator.handleInput("Errore", "Il campo numero posti è obbligatorio.");
                return;
            }
            int posti;
            try {
                posti = Integer.parseInt(numPosti);
            } catch (NumberFormatException ex) {
                InputValidator.handleInput("Errore", "Inserisci un numero intero valido per il numero di posti.");
                return;
            }
            InputValidator.validaNumPostiRist(posti);

            String mail = mailRist.getText().trim();
            InputValidator.validaEmail(mail);

            RadioButton delivery = (RadioButton) this.DeliveryToggleGroup.getSelectedToggle();
            boolean d = delivery != null && "Si".equalsIgnoreCase(delivery.getText());

            RadioButton booking = (RadioButton) this.BookingToggleGroup.getSelectedToggle();
            boolean b = booking != null && "Si".equalsIgnoreCase(booking.getText());

            // Estrazione Città e Stato da locationRist ("Città, Stato")
            String[] partiLuogo = location.split(",");
            String citta = partiLuogo[0].trim();
            String stato = partiLuogo.length > 1 ? partiLuogo[1].trim() : "";

            // Estrazione Via, Numero civico e CAP da addressRist
            String[] sezioni = addressInput.split(",");
            if (sezioni.length != 2) {
                InputValidator.handleInput("Formato indirizzo non valido", "Inserisci: 'Via/Piazza Civico, CAP' (es. Via Roma 15, 21100)");
                return;
            }
            String viaECivico = sezioni[0].trim();
            String cap = sezioni[1].trim();
            if (!cap.matches("\\d{5}")) {
                InputValidator.handleInput("Formato indirizzo non valido", "Il CAP deve essere composto da 5 cifre.");
                return;
            }
            Matcher m = Pattern.compile("^(.*?)\\s+(\\d+[a-zA-Z0-9/\\-]*)$").matcher(viaECivico);
            if (!m.matches()) {
                InputValidator.handleInput("Formato indirizzo non valido", "Specifica via e numero civico (es. Via Roma 15, 21100).");
                return;
            }
            String via = m.group(1).trim();
            String nCivico = m.group(2).trim();
            if (nCivico.length() > 10) {
                InputValidator.handleInput("Formato indirizzo non valido", "Il numero civico può contenere al massimo 10 caratteri.");
                return;
            }

            Ristorante nuovo = new Ristorante();
            nuovo.setIdRistoratore(idRistoratore);
            nuovo.setNome(name);
            nuovo.setCitta(citta);
            nuovo.setStato(stato);
            nuovo.setIndirizzo(via);
            nuovo.setnCivico(nCivico);
            nuovo.setCap(cap);
            nuovo.setLatitudine(0.0);
            nuovo.setLongitudine(0.0);
            nuovo.setEmail(mail);
            nuovo.setTelefono(tel);
            nuovo.setWebsiteUrl(url);
            nuovo.setDescrizione(description);
            nuovo.setServizi(service);
            nuovo.setNumeroStelle(stelle);
            nuovo.setFasciaPrezzi(price);
            nuovo.setTipoCucina(cousine);
            nuovo.setDelivery(d);
            nuovo.setPrenotazioneOnline(b);
            nuovo.setNumPosti(posti);
            nuovo.setMediaRecensioni(0.0);
            nuovo.setNumRecensioni(0);

            boolean inserito = RMIClient.getRistoratoreService().aggiungiRistorante(nuovo);
            if (inserito) {
                handleInput();
                try {
                    super.goTo(event, "ristorantiRist.fxml");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }

        } catch (RemoteException | InsertException e) {
            System.err.println("Errore durante l'inserimento del ristorante: " + e.getMessage());
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aggiungere il ristorante: " + e.getMessage());
        } catch (RuntimeException e) {
            // Gli errori di InputValidator hanno già mostrato l'Alert
            System.err.println("Validazione fallita: " + e.getMessage());
        }
    }

    /**
     * Mostra un popup di conferma dopo l’inserimento corretto del nuovo ristorante.
     */
    @Override
    protected void handleInput() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Inserimento nuovo ristorante");
        alert.setHeaderText("Ristorante aggiunto correttamente");
        alert.setContentText("I dati del ristorante sono stati salvati nel database.");
        alert.showAndWait();
    }
}