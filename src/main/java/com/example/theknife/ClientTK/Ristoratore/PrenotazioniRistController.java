/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Ristoratore;

import com.example.theknife.ClientTK.CommonController.PopUpPrenotazioneController;
import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Controller per la visualizzazione delle prenotazioni ricevute da un ristorante lato Ristoratore.
 * Consente il filtro per giorno e fascia oraria, mostra i posti rimasti e permette la sola lettura del dettaglio.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PrenotazioniRistController extends DashBoardRistController {

    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Label welcomeLabel;
    @FXML private Label postiDettaglioLabel;
    @FXML private Label postiRimastiLabel;
    @FXML private DatePicker dataPicker;
    @FXML private ComboBox<String> fasciaBox;
    @FXML private Button searchButton;
    @FXML private ListView<Prenotazione> listaPrenotazioni;

    private final SessionManager session = SessionManager.getInstance();
    private Ristorante ristoranteCorrente;

    /**
     * Inizializza la schermata delle prenotazioni del ristorante impostando i filtri
     * su data odierna e fascia "Cena" e caricando l'elenco iniziale.
     */
    @FXML
    @Override
    public void initialize() {
        caricaRistoranteCorrente();

        String nomeRist = (ristoranteCorrente != null && ristoranteCorrente.getNome() != null)
                ? ristoranteCorrente.getNome().toUpperCase()
                : "RISTORANTE";
        welcomeLabel.setText("PRENOTAZIONI - " + nomeRist);

        // Icona lente sul bottone di ricerca
        Image lente = new Image(getClass().getResource("/com/example/theknife/icone/lenteIngrandimento.png").toExternalForm());
        ImageView iconView = new ImageView(lente);
        iconView.setFitWidth(22);
        iconView.setFitHeight(22);
        searchButton.setGraphic(iconView);

        // DatePicker (con date passate)
        LocalDate oggi = LocalDate.now();
        dataPicker.setShowWeekNumbers(false);
        dataPicker.setValue(oggi);

        // Fascia oraria: Pranzo / Cena
        fasciaBox.setItems(FXCollections.observableArrayList("Pranzo", "Cena"));
        fasciaBox.setValue("Cena");

        // Aggiorna automaticamente anche al cambio diretto dei filtri
        dataPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) printListPrenotazioni();
        });
        fasciaBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) printListPrenotazioni();
        });

        printListPrenotazioni();
    }

    /**
     * Recupera dalla sessione il ristorante selezionato e ne aggiorna i dati.
     */
    private void caricaRistoranteCorrente() {
        ristoranteCorrente = session.getRistoranteSelezionato();
        Integer idRist = SessionManager.idRist != null
                ? SessionManager.idRist
                : (ristoranteCorrente != null ? ristoranteCorrente.getIdRistorante() : null);

        if (idRist != null) {
            try {
                Ristorante aggiornato = RMIClient.getRistoratoreService().riepilogoRistorante(idRist);
                if (aggiornato != null) {
                    ristoranteCorrente = aggiornato;
                    session.setRistoranteSelezionato(aggiornato);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Avvia la ricerca delle prenotazioni secondo il giorno e la fascia oraria selezionati,
     * al click del bottone.
     */
    @FXML
    private void onSearchClicked() {
        printListPrenotazioni();
    }

    /**
     * Recupera le prenotazioni del ristorante per i filtri attivi,
     * aggiorna il conteggio dei posti rimasti e popola la lista.
     */
    public void printListPrenotazioni() {
        if (ristoranteCorrente == null) {
            InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
            return;
        }

        LocalDate data = dataPicker.getValue();
        String fascia = fasciaBox.getValue();
        if (data == null || fascia == null || fascia.isBlank()) {
            InputValidator.handleInput("Errore", "Seleziona sia il giorno sia la fascia oraria (Pranzo o Cena).");
            return;
        }

        try {
            Label emptyLabel = new Label("Non ci sono prenotazioni per questi filtri");
            emptyLabel.getStyleClass().add("textNormal");
            listaPrenotazioni.setPlaceholder(emptyLabel);


            List<Prenotazione> risultati = RMIClient.getRistoratoreService()
                    .visualizzaPrenotazioniByRistorante(
                            ristoranteCorrente.getIdRistorante(),
                            session.getUserId(),
                            data,
                            fascia
                    );
            if (risultati == null) {
                risultati = Collections.emptyList();
            }

            // Calcolo e aggiornamento posti rimasti in cima alla pagina
            int postiTotali = ristoranteCorrente.getNumPosti();
            int postiOccupati = risultati.stream().mapToInt(Prenotazione::getNumeroPersone).sum();
            int postiRimasti = Math.max(0, postiTotali - postiOccupati);

            String labelPren = risultati.size() == 1 ? "prenotazione" : "prenotazioni";

            postiRimastiLabel.setText("Posti rimasti: " + postiRimasti + " su " + postiTotali);
            postiDettaglioLabel.setText(
                    DATA_FMT.format(data) + " · " + fascia + " — "
                            + postiOccupati + " posti prenotati (" + risultati.size() + " " + labelPren + ")"
            );

            listaPrenotazioni.setItems(FXCollections.observableArrayList(risultati));

            Image iconaDettaglio = new Image(getClass().getResource("/com/example/theknife/icone/dettaglio.png").toExternalForm());

            listaPrenotazioni.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Prenotazione p, boolean empty) {
                    super.updateItem(p, empty);
                    if (empty || p == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        GridPane grid = new GridPane();
                        grid.setHgap(12);
                        grid.setVgap(8);
                        grid.setPadding(new Insets(12, 16, 12, 16));
                        grid.prefWidthProperty().bind(listaPrenotazioni.widthProperty().subtract(105));
                        grid.maxWidthProperty().bind(listaPrenotazioni.widthProperty().subtract(105));

                        ColumnConstraints colLabel = new ColumnConstraints();
                        colLabel.setMinWidth(145);
                        colLabel.setPrefWidth(145);
                        colLabel.setHgrow(Priority.NEVER);

                        ColumnConstraints colValore = new ColumnConstraints();
                        colValore.setMinWidth(0);
                        colValore.setHgrow(Priority.ALWAYS);

                        ColumnConstraints colAzioni = new ColumnConstraints();
                        colAzioni.setMinWidth(75);
                        colAzioni.setPrefWidth(75);
                        colAzioni.setHgrow(Priority.NEVER);

                        grid.getColumnConstraints().addAll(colLabel, colValore, colAzioni);

                        String dataStr = p.getData() != null ? DATA_FMT.format(p.getData()) : "";
                        String oraStr = p.getOra() != null ? ORA_FMT.format(p.getOra().toLocalTime()) : "";
                        String fasciaStr = p.getFasciaOraria() != null ? p.getFasciaOraria() : "";
                        String infoStr = (p.getInfoAggiuntive() != null && !p.getInfoAggiuntive().isBlank())
                                ? p.getInfoAggiuntive() : "-";

                        grid.add(creaLabel("Data e ora:"), 0, 0);  grid.add(creaLabel(dataStr + "  -  " + oraStr + " (" + fasciaStr + ")"), 1, 0);
                        grid.add(creaLabel("Persone:"), 0, 1);     grid.add(creaLabel(String.valueOf(p.getNumeroPersone())), 1, 1);
                        grid.add(creaLabel("Nominativo:"), 0, 2);  grid.add(creaLabel(p.getNominativo() + "  (" + p.getTelefono() + ")"), 1, 2);
                        grid.add(creaLabel("Note:"), 0, 3);        grid.add(creaLabel(infoStr), 1, 3);

                        // Unico bottone: Dettaglio (sola lettura)
                        Button dettBtn = new Button();
                        dettBtn.getStyleClass().add("accent-button");
                        ImageView iconDett = new ImageView(iconaDettaglio);
                        iconDett.setFitWidth(24);
                        iconDett.setFitHeight(24);
                        dettBtn.setGraphic(iconDett);
                        dettBtn.setOnAction(e -> apriPopupDettaglio(p));

                        HBox azioni = new HBox(dettBtn);
                        azioni.setAlignment(Pos.CENTER_RIGHT);
                        grid.add(azioni, 2, 1, 1, 2);

                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore di connessione", "Impossibile recuperare le prenotazioni dal server.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Apre il popup di dettaglio della prenotazione in modalità sola lettura.
     *
     * @param p prenotazione da visualizzare
     */
    private void apriPopupDettaglio(Prenotazione p) {
        try {
            session.setPrenotazioneSelezionata(p);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/theknife/ClientTK/Common/popUpPrenotazione.fxml"));
            Parent root = loader.load();

            PopUpPrenotazioneController controller = loader.getController();
            controller.abilitaSolaLettura();

            Stage popupStage = new Stage();
            popupStage.setTitle("Dettaglio prenotazione");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 540, 560));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aprire il dettaglio della prenotazione.");
        }
    }

    /**
     * Crea una {@link Label} stilizzata con testo a capo automatico per le celle della lista.
     *
     * @param testo contenuto testuale da visualizzare
     * @return etichetta configurata
     */
    private Label creaLabel(String testo) {
        Label label = new Label(testo != null ? testo : "");
        label.getStyleClass().add("textNormal");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    /**
     * Torna alla schermata di dettaglio del ristorante corrente.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        // Non azzeriamo SessionManager.idRist così dettaglioRist.fxml si ricarica sullo stesso ristorante
        super.goTo(event, "dettaglioRist.fxml");
    }

    /**
     * Esegue il logout dell'utente corrente previa finestra di conferma.
     *
     * @param event evento generato dal click su Esci
     */
    @FXML
    @Override
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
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
}
