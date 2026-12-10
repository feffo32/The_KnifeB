package com.example.the_knife.ClientTK.Ristoratore;

import com.example.the_knife.ClientTK.InputValidator;
import com.example.the_knife.ClientTK.RMIClient;
import com.example.the_knife.ClientTK.SessionManager;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.common.model.Ristorante;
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

/**
 * Controller della schermata per l'aggiunta di un nuovo ristorante da parte di un ristoratore.
 * <p>
 * Consente all'utente autenticato (ruolo Ristoratore) di inserire le informazioni
 * relative a un nuovo ristorante, validarle e salvarle sul database PostgreSQL tramite RMI.
 * </p>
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
     * Esegue il logout dell’utente corrente.
     */
    @Override
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
    }

    /**
     * Chiude il programma in modo sicuro.
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Metodo inizializzatore chiamato automaticamente al caricamento della GUI.
     */
    @FXML
    @Override
    public void initialize() {
        welcomeLabel.setText("AGGIUNGI UN RISTORANTE");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
    }

    /**
     * Torna alla schermata precedente dei ristoranti.
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        super.goTo(event, "ristorantiRist.fxml");
    }

    /**
     * Naviga alla pagina profilo del ristoratore.
     */
    @FXML
    @Override
    protected void onProfileClick(ActionEvent event) throws IOException {
        super.onProfileClick(event);
    }

    /**
     * Naviga alla lista dei ristoranti gestiti dal ristoratore.
     */
    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
    }

    /**
     * Metodo chiamato al click del pulsante "Aggiungi Ristorante".
     * Recupera i dati dal form, li valida, costruisce l'oggetto {@link Ristorante}
     * e lo invia al server tramite RMI per il salvataggio su PostgreSQL.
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

            String tel = telRist.getText().trim();
            InputValidator.validaTelefono(tel);

            String url = UrlRist.getText().trim();
            InputValidator.validaUrl(url);

            String service = serviceRist.getText().trim();
            InputValidator.validaServizio(service);

            String description = descriptionRist.getText().trim();
            InputValidator.validaDescrizione(description);

            String stars = starsRist.getText().trim();
            InputValidator.validaStelle(stars);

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
            String via = addressInput;
            String nCivico = "";
            String cap = "";
            String[] partiIndirizzo = addressInput.split(",");
            if (partiIndirizzo.length == 3) {
                // Formato "Via Roma 15, 21100, Varese" (come in LoginController.parseIndirizzo)
                String[] parsed = parseIndirizzo(addressInput);
                via = parsed[0];
                nCivico = parsed[1];
                cap = parsed[2];
                if (citta.isEmpty()) {
                    citta = parsed[3];
                }
            } else if (partiIndirizzo.length >= 2) {
                // Formato del prompt FXML "Via, NCiv, CAP Città Prov, Stato"
                via = partiIndirizzo[0].trim();
                nCivico = partiIndirizzo[1].trim();
                if (partiIndirizzo.length >= 3) {
                    String[] capECitta = partiIndirizzo[2].trim().split("\\s+");
                    if (capECitta.length > 0 && capECitta[0].matches("\\d{4,6}")) {
                        cap = capECitta[0];
                    }
                }
            }

            int stelle = Integer.parseInt(stars);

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
            nuovo.setNumPosti(0); // In newRist.fxml il campo posti non è ancora presente
            nuovo.setMediaRecensioni(0.0);
            nuovo.setNumRecensioni(0);

            boolean inserito = RMIClient.getRistoratoreService().aggiungiRistorante(nuovo);
            if (inserito) {
                handleInput();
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