/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Cliente.PrenotazioniClientController;
import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller per il popup di creazione e modifica di una prenotazione lato Cliente.
 * Supporta inoltre la modalità di sola lettura per la consultazione del dettaglio lato Ristoratore.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PopUpPrenotazioneController {

    private static final List<String> ORARI_PRANZO = List.of("12:00", "12:30", "13:00", "13:30", "14:00", "14:30");
    private static final List<String> ORARI_CENA = List.of("19:00", "19:30", "20:00", "20:30", "21:00", "21:30", "22:00", "22:30");
    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private Label titleLabel;
    @FXML private DatePicker dataPicker;
    @FXML private ComboBox<String> fasciaBox;
    @FXML private ComboBox<String> oraBox;
    @FXML private TextField personeField;
    @FXML private TextField nominativoField;
    @FXML private TextField telefonoField;
    @FXML private TextArea infoArea;
    @FXML private Button okButton;
    @FXML private Button noButton;

    private final SessionManager session = SessionManager.getInstance();
    private Prenotazione prenotazioneDaModificare;
    private PrenotazioniClientController mainController;

    /**
     * Inizializza il popup configurando il selettore data (solo date da oggi in poi),
     * le fasce e gli orari disponibili e precompilando i campi in modalità creazione o modifica.
     */
    @FXML
    public void initialize() {
        prenotazioneDaModificare = session.getPrenotazioneSelezionata();

        // Disabilita date nel passato sul DatePicker
        LocalDate oggi = LocalDate.now();
        dataPicker.setShowWeekNumbers(false);
        dataPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null || date.isBefore(oggi)) {
                    setDisable(true);
                    setVisible(false);
                } else {
                    setDisable(false);
                    setVisible(true);
                }
            }
        });

        // Popola fascia oraria e aggiorna gli orari disponibili quando cambia
        fasciaBox.setItems(FXCollections.observableArrayList("Pranzo", "Cena"));
        fasciaBox.valueProperty().addListener((obs, oldVal, newVal) -> aggiornaOrariPerFascia(newVal));

        if (prenotazioneDaModificare != null) {
            titleLabel.setText("Modifica Prenotazione");
            dataPicker.setValue(prenotazioneDaModificare.getData());
            fasciaBox.setValue(prenotazioneDaModificare.getFasciaOraria());
            aggiornaOrariPerFascia(prenotazioneDaModificare.getFasciaOraria());
            oraBox.setValue(ORA_FMT.format(prenotazioneDaModificare.getOra().toLocalTime()));
            personeField.setText(String.valueOf(prenotazioneDaModificare.getNumeroPersone()));
            nominativoField.setText(prenotazioneDaModificare.getNominativo());
            telefonoField.setText(prenotazioneDaModificare.getTelefono());
            if (prenotazioneDaModificare.getInfoAggiuntive() != null) {
                infoArea.setText(prenotazioneDaModificare.getInfoAggiuntive());
            }
        } else {
            Ristorante rist = session.getRistoranteSelezionato();
            titleLabel.setText(rist != null ? "Prenota: " + rist.getNome() : "Nuova Prenotazione");
            dataPicker.setValue(oggi);
            fasciaBox.setValue("Cena");
            personeField.setText("2");

            Utente u = session.getUtenteLoggato();
            if (u != null) {
                String nom = ((u.getNome() != null ? u.getNome() : "") + " "
                        + (u.getCognome() != null ? u.getCognome() : "")).trim();
                if (nom.length() > 30) nom = nom.substring(0, 30);
                nominativoField.setText(nom);
                if (u.getTelefono() != null) {
                    telefonoField.setText(u.getTelefono());
                }
            }
        }
    }

    /**
     * Aggiorna gli orari selezionabili nella {@code ComboBox} in base alla fascia scelta
     * ({@code "Pranzo"} o {@code "Cena"}).
     *
     * @param fascia fascia oraria selezionata
     */
    private void aggiornaOrariPerFascia(String fascia) {
        String oraCorrente = oraBox.getValue();
        if ("Pranzo".equalsIgnoreCase(fascia)) {
            oraBox.setItems(FXCollections.observableArrayList(ORARI_PRANZO));
            if (oraCorrente == null || !ORARI_PRANZO.contains(oraCorrente)) {
                oraBox.setValue("12:30");
            }
        } else if ("Cena".equalsIgnoreCase(fascia)) {
            oraBox.setItems(FXCollections.observableArrayList(ORARI_CENA));
            if (oraCorrente == null || !ORARI_CENA.contains(oraCorrente)) {
                oraBox.setValue("20:00");
            }
        }
    }

    /**
     * Valida i campi del form e salva o aggiorna la prenotazione,
     * aggiornando la lista del controller chiamante e chiudendo il popup in caso di successo.
     *
     * @param event evento generato dal clic sul pulsante di conferma
     */
    @FXML
    private void handleConferma(ActionEvent event) {
        try {
            LocalDate data = dataPicker.getValue();
            if (data == null || data.isBefore(LocalDate.now())) {
                InputValidator.handleInput("Errore", "Seleziona una data valida (da oggi in poi).");
                return;
            }

            String fascia = fasciaBox.getValue();
            if (fascia == null || fascia.isBlank()) {
                InputValidator.handleInput("Errore", "Seleziona la fascia oraria (Pranzo o Cena).");
                return;
            }

            String oraStr = oraBox.getValue();
            if (oraStr == null || oraStr.isBlank()) {
                InputValidator.handleInput("Errore", "Seleziona un orario.");
                return;
            }
            Time ora = Time.valueOf(oraStr + ":00");

            int numeroPersone;
            try {
                numeroPersone = Integer.parseInt(personeField.getText().trim());
                if (numeroPersone < 1) {
                    InputValidator.handleInput("Errore", "Il numero di persone deve essere almeno 1.");
                    return;
                }
            } catch (NumberFormatException ex) {
                InputValidator.handleInput("Errore", "Inserisci un numero intero valido di persone.");
                return;
            }

            String nominativo = nominativoField.getText() != null ? nominativoField.getText().trim() : "";
            if (nominativo.isEmpty() || nominativo.length() > 30) {
                InputValidator.handleInput("Errore", "Il nominativo è obbligatorio (max 30 caratteri).");
                return;
            }

            String telefono = telefonoField.getText() != null ? telefonoField.getText().trim().replaceAll("[\\s-]", "") : "";
            InputValidator.validaTelefono(telefono);
            if (telefono.length() > 20) {
                InputValidator.handleInput("Errore", "Il telefono può contenere al massimo 20 caratteri.");
                return;
            }

            String info = infoArea.getText() != null ? infoArea.getText().trim() : "";
            InputValidator.validaInfoAggiuntive(info);

            if (prenotazioneDaModificare != null) {
                Prenotazione aggiornata = new Prenotazione(
                        prenotazioneDaModificare.getIdPrenotazione(),
                        prenotazioneDaModificare.getIdCliente(),
                        prenotazioneDaModificare.getIdRistorante(),
                        data, ora, nominativo, telefono, info, fascia, numeroPersone
                );
                RMIClient.getClienteService().modificaPrenotazione(prenotazioneDaModificare, aggiornata);
                mostraInfo("Prenotazione modificata", "La prenotazione è stata aggiornata correttamente.");
            } else {
                Ristorante rist = session.getRistoranteSelezionato();
                if (rist == null) {
                    InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                    return;
                }
                Prenotazione nuova = new Prenotazione(
                        0, session.getUserId(), rist.getIdRistorante(),
                        data, ora, nominativo, telefono, info, fascia, numeroPersone
                );
                RMIClient.getClienteService().prenota(nuova);
                mostraInfo("Prenotazione confermata", "La tua prenotazione presso " + rist.getNome() + " è stata salvata!");
            }

            session.setPrenotazioneSelezionata(null);
            if (mainController != null) {
                mainController.printListPrenotazioni();
            }
            chiudi(event);
        } catch (InsertException | ModificaException ex) {
            InputValidator.handleInput("Prenotazione non consentita", ex.getMessage());
        } catch (RemoteException ex) {
            ex.printStackTrace();
            InputValidator.handleInput("Errore di connessione", "Impossibile comunicare con il server per la prenotazione.");
        } catch (RuntimeException ignored) {
            // Eventuale alert già mostrato da InputValidator
        }
    }

    /**
     * Configura il popup in modalità sola lettura (usata dal Ristoratore).
     * I campi restano leggibili ma non modificabili, e il pulsante di conferma viene nascosto.
     */
    public void abilitaSolaLettura() {
        titleLabel.setText("Dettaglio Prenotazione");

        dataPicker.setEditable(false);
        dataPicker.setMouseTransparent(true);
        dataPicker.setFocusTraversable(false);

        fasciaBox.setMouseTransparent(true);
        fasciaBox.setFocusTraversable(false);

        oraBox.setMouseTransparent(true);
        oraBox.setFocusTraversable(false);

        personeField.setEditable(false);
        personeField.setFocusTraversable(false);

        nominativoField.setEditable(false);
        nominativoField.setFocusTraversable(false);

        telefonoField.setEditable(false);
        telefonoField.setFocusTraversable(false);

        infoArea.setEditable(false);
        infoArea.setFocusTraversable(false);

        okButton.setVisible(false);
        okButton.setManaged(false);
    }

    /**
     * Annulla l'operazione corrente pulendo la prenotazione selezionata in sessione e chiudendo il popup.
     *
     * @param event evento generato dal clic sul pulsante annulla
     */
    @FXML
    private void handleAnnulla(ActionEvent event) {
        session.setPrenotazioneSelezionata(null);
        chiudi(event);
    }

    /**
     * Chiude la finestra popup associata all'evento indicato.
     *
     * @param event evento generato dal pulsante che richiede la chiusura
     */
    private void chiudi(ActionEvent event) {
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
    }

    /**
     * Mostra una finestra informativa di conferma all'utente.
     *
     * @param titolo titolo e intestazione dell'avviso
     * @param messaggio contenuto informativo da mostrare
     */
    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(titolo);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * Imposta il controller principale delle prenotazioni per aggiornare la lista al termine della modifica.
     *
     * @param controller controller della schermata prenotazioni cliente
     */
    public void setMainController(PrenotazioniClientController controller) {
        this.mainController = controller;
    }
}