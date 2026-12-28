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
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.interfaces.RistoratoreInterface;
import com.example.theknife.Common.model.Ristorante;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.rmi.RemoteException;

/**
 * Controller per la visualizzazione e modifica dei dettagli di un ristorante
 * gestito dal ristoratore attualmente loggato.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class DettaglioRistController extends RistorantiRistController {

    /** Etichetta per il titolo della schermata. */
    @FXML
    private Label welcomeLabel;

    /** Griglia principale in cui vengono disposti dinamicamente i dati del ristorante. */
    @FXML
    private GridPane grid;

    /** Pulsante per consultare le prenotazioni ricevute dal ristorante (visibile se il booking è attivo). */
    @FXML
    private Button prenotazioniButton;

    /** Istanza della sessione utente corrente. */
    private final SessionManager session = SessionManager.getInstance();

    /** Username dell’utente loggato. */
    private final String user = session.getUsername();

    /** ID dell’utente loggato. */
    private final int id = session.getUserId();

    /** Ruolo dell’utente loggato (es. "Ristoratore"). */
    private final String ruolo = session.getRuolo();

    /** ID del ristorante da visualizzare e modificare. */
    protected Integer idRist;

    /** Ristorante attualmente caricato dal server. */
    private Ristorante ristoranteCorrente;

    /**
     * Metodo inizializzatore della vista. Carica i dettagli del ristorante selezionato
     * e li mostra nella griglia.
     */
    @FXML
    @Override
    public void initialize() {
        idRist = SessionManager.idRist;
        if (idRist == null && session.getRistoranteSelezionato() != null) {
            idRist = session.getRistoranteSelezionato().getIdRistorante();
        }

        welcomeLabel.setText("DETTAGLI DEL RISTORANTE");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
        System.out.println("Id ristorante dettagliato: " + idRist);
        printDettagliRist();
    }

    /**
     * Recupera i dati aggiornati del ristorante selezionato e popola la griglia
     * con etichette, valori e controlli di modifica.
     */
    public void printDettagliRist() {
        try {
            grid.getChildren().clear();
            grid.getColumnConstraints().clear();

            if (idRist == null) {
                InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                return;
            }

            RistoratoreInterface ristoratoreService = RMIClient.getRistoratoreService();
            Ristorante rist = ristoratoreService.riepilogoRistorante(idRist);
            if (rist == null) {
                rist = session.getRistoranteSelezionato();
            }
            if (rist == null) {
                InputValidator.handleInput("Errore", "Impossibile recuperare i dettagli del ristorante.");
                return;
            }

            this.ristoranteCorrente = rist;
            session.setRistoranteSelezionato(rist);

            boolean bookingAttivo = rist.isPrenotazioneOnline();
            if (prenotazioniButton != null) {
                prenotazioniButton.setVisible(bookingAttivo);
                prenotazioniButton.setManaged(bookingAttivo);
            }

            Image iconaModifica = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());

            int row = 0;
            row = addRow(row, "Nome: ", safe(rist.getNome()), createModifyButton(iconaModifica, 1, "Cambia nome"));
            row = addRow(row, "Indirizzo: ", formatIndirizzo(rist), createModifyButton(iconaModifica, 2, "Cambia indirizzo"));
            row = addRow(row, "Città: ", safe(rist.getCitta()), createModifyButton(iconaModifica, 3, "Cambia città"));
            row = addRow(row, "Stato: ", safe(rist.getStato()), createModifyButton(iconaModifica, 12, "Cambia stato"));
            row = addRow(row, "Cucina: ", safe(rist.getTipoCucina()), createModifyButton(iconaModifica, 4, "Cambia tipo cucina"));
            row = addRow(row, "Telefono: ", safe(rist.getTelefono()), createModifyButton(iconaModifica, 5, "Cambia numero di telefono"));
            row = addRow(row, "Email: ", safe(rist.getEmail()), createModifyButton(iconaModifica, 6, "Cambia email"));
            row = addRow(row, "Url: ", safe(rist.getWebsiteUrl()), createModifyButton(iconaModifica, 7, "Cambia Url"));
            row = addRow(row, "Descrizione: ", safe(rist.getDescrizione()), createModifyButton(iconaModifica, 8, "Cambia descrizione"));
            row = addRow(row, "Prezzo: ", safe(rist.getFasciaPrezzi()), createModifyButton(iconaModifica, 9, "Cambia prezzo"));
            row = addRow(row, "Numero di stelle: ",
                    rist.getNumeroStelle() != null ? String.valueOf(rist.getNumeroStelle()) : "",
                    createModifyButton(iconaModifica, 10, "Cambia numero di stelle"));
            row = addRow(row, "Servizi: ", safe(rist.getServizi()), createModifyButton(iconaModifica, 11, "Cambia servizi"));
            row = addRow(row, "Numero posti: ", String.valueOf(rist.getNumPosti()), createModifyButton(iconaModifica, 13, "Cambia numero posti"));
            row = addRow(row, "Valutazione media: ", rist.getMediaRecensioni() + " (" + rist.getNumRecensioni() + " recensioni)", null);

            // RADIO BUTTON DELIVERY
            Label deliveryLabel = new Label("Delivery: ");
            deliveryLabel.getStyleClass().add("textNormal");

            ToggleGroup groupDelivery = new ToggleGroup();
            RadioButton deliverySi = new RadioButton("Si");
            deliverySi.setToggleGroup(groupDelivery);
            deliverySi.setUserData(Boolean.TRUE);
            deliverySi.getStyleClass().add("radio-button");

            RadioButton deliveryNo = new RadioButton("No");
            deliveryNo.setToggleGroup(groupDelivery);
            deliveryNo.setUserData(Boolean.FALSE);
            deliveryNo.getStyleClass().add("radio-button");

            if (rist.isDelivery()) {
                deliverySi.setSelected(true);
            } else {
                deliveryNo.setSelected(true);
            }

            groupDelivery.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
                if (newToggle != null) {
                    boolean nuovoValore = (Boolean) newToggle.getUserData();
                    aggiornaValoreBooleano("delivery", nuovoValore);
                }
            });

            HBox deliveryBox = new HBox(20, deliverySi, deliveryNo);
            grid.add(deliveryLabel, 0, row);
            grid.add(deliveryBox, 1, row);
            row++;

            // RADIO BUTTON BOOKING ONLINE
            Label bookingOnlineLabel = new Label("Booking online: ");
            bookingOnlineLabel.getStyleClass().add("textNormal");

            ToggleGroup groupBooking = new ToggleGroup();
            RadioButton bookingSi = new RadioButton("Si");
            bookingSi.setToggleGroup(groupBooking);
            bookingSi.setUserData(Boolean.TRUE);
            bookingSi.getStyleClass().add("radio-button");

            RadioButton bookingNo = new RadioButton("No");
            bookingNo.setToggleGroup(groupBooking);
            bookingNo.setUserData(Boolean.FALSE);
            bookingNo.getStyleClass().add("radio-button");

            if (rist.isPrenotazioneOnline()) {
                bookingSi.setSelected(true);
            } else {
                bookingNo.setSelected(true);
            }

            groupBooking.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
                if (newToggle != null) {
                    boolean nuovoValore = (Boolean) newToggle.getUserData();
                    aggiornaValoreBooleano("booking", nuovoValore);
                }
            });

            HBox bookingBox = new HBox(20, bookingSi, bookingNo);
            grid.add(bookingOnlineLabel, 0, row);
            grid.add(bookingBox, 1, row);

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setPercentWidth(25);
            col1.setMinWidth(165);
            ColumnConstraints col2 = new ColumnConstraints();
            col2.setPercentWidth(63);
            col2.setMinWidth(0);
            ColumnConstraints col3 = new ColumnConstraints();
            col3.setPercentWidth(12);
            col3.setHalignment(HPos.RIGHT);
            grid.getColumnConstraints().addAll(col1, col2, col3);

            grid.setPrefWidth(Double.MAX_VALUE);
            grid.setMaxWidth(Double.MAX_VALUE);
            grid.setHgap(15);
            grid.setVgap(12);
            grid.setPadding(new Insets(20));
            if (!grid.getStyleClass().contains("list-rist")) {
                grid.getStyleClass().add("list-rist");
            }

        } catch (RemoteException e) {
            System.err.println("Errore RMI nel caricamento dei dettagli del ristorante: " + e.getMessage());
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile contattare il server per i dettagli del ristorante.");
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento dei dettagli del ristorante: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Aggiorna il campo booleano (delivery o prenotazioneOnline) sul database.
     *
     * @param campo       "delivery" oppure "booking".
     * @param nuovoValore Il nuovo valore booleano da salvare.
     */
    protected void aggiornaValoreBooleano(String campo, boolean nuovoValore) {
        if (ristoranteCorrente == null) {
            return;
        }

        boolean vecchioDelivery = ristoranteCorrente.isDelivery();
        boolean vecchioBooking = ristoranteCorrente.isPrenotazioneOnline();

        if ("delivery".equalsIgnoreCase(campo)) {
            if (vecchioDelivery == nuovoValore) {
                return;
            }
            ristoranteCorrente.setDelivery(nuovoValore);
        } else if ("booking".equalsIgnoreCase(campo)) {
            if (vecchioBooking == nuovoValore) {
                return;
            }
            ristoranteCorrente.setPrenotazioneOnline(nuovoValore);
        } else {
            return;
        }

        try {
            RMIClient.getRistoratoreService().modificaRistorante(ristoranteCorrente);
            session.setRistoranteSelezionato(ristoranteCorrente);
            if (prenotazioniButton != null) {
                boolean bookingAttivo = ristoranteCorrente.isPrenotazioneOnline();
                prenotazioniButton.setVisible(bookingAttivo);
                prenotazioniButton.setManaged(bookingAttivo);
            }
        } catch (RemoteException | ModificaException ex) {
            // Ripristina i valori precedenti in memoria se il salvataggio fallisce
            ristoranteCorrente.setDelivery(vecchioDelivery);
            ristoranteCorrente.setPrenotazioneOnline(vecchioBooking);
            System.err.println("Errore durante l'aggiornamento del ristorante: " + ex.getMessage());
            ex.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aggiornare il ristorante: " + ex.getMessage());
        }
    }

    /**
     * Aggiunge una riga etichetta-valore alla griglia dei dettagli, con pulsante di modifica opzionale.
     *
     * @param row indice della riga corrente nella griglia
     * @param etichetta nome del campo da mostrare
     * @param valore valore del campo
     * @param modifyButton pulsante di modifica, oppure {@code null} per campi in sola lettura
     * @return indice della riga successiva
     */
    private int addRow(int row, String etichetta, String valore, Button modifyButton) {
        Label keyLabel = new Label(etichetta);
        keyLabel.getStyleClass().add("textNormal");
        keyLabel.setWrapText(true);

        Label valueLabel = new Label(valore);
        valueLabel.getStyleClass().add("textNormal");
        valueLabel.setWrapText(true);
        valueLabel.setMaxWidth(Double.MAX_VALUE);
        GridPane.setFillWidth(valueLabel, true);

        grid.add(keyLabel, 0, row);
        grid.add(valueLabel, 1, row);
        if (modifyButton != null) {
            grid.add(modifyButton, 2, row);
        }
        return row + 1;
    }

    /**
     * Crea un pulsante con icona che apre il popup di modifica per un campo specifico del ristorante.
     *
     * @param icona immagine da mostrare nel pulsante
     * @param idScelta codice identificativo del campo da modificare
     * @param popupTitle titolo della finestra popup
     * @return pulsante configurato
     */
    private Button createModifyButton(Image icona, int idScelta, String popupTitle) {
        Button button = new Button();
        button.getStyleClass().add("accent-button");
        ImageView iconView = new ImageView(icona);
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);
        button.setGraphic(iconView);
        button.setOnAction(e -> {
            SessionManager.idScelta = idScelta;
            super.openPopup(popupTitle);
        });
        return button;
    }

    /**
     * Compone in un'unica stringa via, numero civico e CAP del ristorante.
     *
     * @param rist ristorante da formattare
     * @return indirizzo completo formattato
     */
    private String formatIndirizzo(Ristorante rist) {
        StringBuilder sb = new StringBuilder();
        if (rist.getIndirizzo() != null && !rist.getIndirizzo().isBlank()) {
            sb.append(rist.getIndirizzo());
        }
        if (rist.getnCivico() != null && !rist.getnCivico().isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(rist.getnCivico());
        }
        if (rist.getCap() != null && !rist.getCap().isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(rist.getCap());
        }
        return sb.toString();
    }

    /**
     * Restituisce una stringa vuota al posto di {@code null} per la visualizzazione sicura nella UI.
     *
     * @param value stringa da verificare
     * @return {@code value} se non nullo, altrimenti stringa vuota
     */
    private String safe(String value) {
        return value != null ? value : "";
    }

    /**
     * Torna alla schermata dei ristoranti del ristoratore.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        session.setRistoranteSelezionato(null);
        super.goTo(event, "ristorantiRist.fxml");
    }

    /**
     * Chiude in modo sicuro l'applicazione previa finestra di conferma.
     *
     * @param event evento generato dal click su Chiudi
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Apre la schermata delle prenotazioni ricevute per il ristorante corrente.
     *
     * @param event evento generato dal click su Prenotazioni
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    private void onPrenotazioniClick(ActionEvent event) throws IOException {
        if (ristoranteCorrente != null) {
            session.setRistoranteSelezionato(ristoranteCorrente);
        }
        super.goTo(event, "prenotazioniRist.fxml");
    }
}