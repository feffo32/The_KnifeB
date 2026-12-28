/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Cliente;

import com.example.theknife.ClientTK.CommonController.PopUpPrenotazioneController;
import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Common.model.Prenotazione;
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
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Controller per la pagina "Le tue prenotazioni" lato Cliente.
 * Mostra la lista delle prenotazioni effettuate con possibilità di modifica e annullamento.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PrenotazioniClientController extends DashBoardClientController {

    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Prenotazione> listaPrenotazioni;

    SessionManager session = SessionManager.getInstance();

    /**
     * Inizializza la schermata impostando il titolo e caricando l'elenco delle prenotazioni del cliente.
     */
    @FXML
    @Override
    public void initialize() {
        SessionManager.menu = 0;
        welcomeLabel.setText("LE TUE PRENOTAZIONI");
        printListPrenotazioni();
    }

    /**
     * Visualizza nella {@code ListView} tutte le prenotazioni del cliente loggato,
     * fornendo i pulsanti per la modifica e l'annullamento.
     */
    public void printListPrenotazioni() {
        try {
            Label emptyLabel = new Label("Non hai ancora effettuato nessuna prenotazione");
            emptyLabel.getStyleClass().add("textNormal");
            listaPrenotazioni.setPlaceholder(emptyLabel);

            List<Prenotazione> risultati = RMIClient.getClienteService()
                    .visualizzaPrenotazioniByCliente(session.getUserId());
            if (risultati == null) {
                risultati = Collections.emptyList();
            }

            listaPrenotazioni.setItems(FXCollections.observableArrayList(risultati));

            Image iconaModifica = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());
            Image iconaElimina = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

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
                        colAzioni.setMinWidth(120);
                        colAzioni.setPrefWidth(120);
                        colAzioni.setHgrow(Priority.NEVER);

                        grid.getColumnConstraints().addAll(colLabel, colValore, colAzioni);

                        String nomeRist = (p.getNomeRistorante() != null && !p.getNomeRistorante().isBlank())
                                ? p.getNomeRistorante() : "Ristorante #" + p.getIdRistorante();
                        String dataStr = p.getData() != null ? p.getData().toString() : "";
                        String oraStr = p.getOra() != null ? ORA_FMT.format(p.getOra().toLocalTime()) : "";
                        String fasciaStr = p.getFasciaOraria() != null ? p.getFasciaOraria() : "";
                        String infoStr = (p.getInfoAggiuntive() != null && !p.getInfoAggiuntive().isBlank())
                                ? p.getInfoAggiuntive() : "-";

                        grid.add(creaLabel("Ristorante:"), 0, 0);     grid.add(creaLabel(nomeRist), 1, 0);
                        grid.add(creaLabel("Data e ora:"), 0, 1);     grid.add(creaLabel(dataStr + "  -  " + oraStr + " (" + fasciaStr + ")"), 1, 1);
                        grid.add(creaLabel("Persone:"), 0, 2);        grid.add(creaLabel(String.valueOf(p.getNumeroPersone())), 1, 2);
                        grid.add(creaLabel("Nominativo:"), 0, 3);     grid.add(creaLabel(p.getNominativo() + "  (" + p.getTelefono() + ")"), 1, 3);
                        grid.add(creaLabel("Note:"), 0, 4);           grid.add(creaLabel(infoStr), 1, 4);

                        // Bottone Modifica
                        Button modBtn = new Button();
                        modBtn.getStyleClass().add("accent-button");
                        ImageView iconMod = new ImageView(iconaModifica);
                        iconMod.setFitWidth(24);
                        iconMod.setFitHeight(24);
                        modBtn.setGraphic(iconMod);
                        modBtn.setOnAction(e -> apriPopupModifica(p));

                        // Bottone Elimina / Annulla prenotazione
                        Button delBtn = new Button();
                        delBtn.getStyleClass().add("accent-button");
                        ImageView iconDel = new ImageView(iconaElimina);
                        iconDel.setFitWidth(24);
                        iconDel.setFitHeight(24);
                        delBtn.setGraphic(iconDel);
                        delBtn.setOnAction(e -> handleAnnullaPrenotazione(p));

                        HBox azioni = new HBox(10, modBtn, delBtn);
                        azioni.setAlignment(Pos.CENTER_RIGHT);
                        grid.add(azioni, 2, 1, 1, 2);

                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore di connessione", "Impossibile recuperare le tue prenotazioni dal server.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Apre la finestra popup per modificare la prenotazione selezionata.
     *
     * @param p prenotazione da modificare
     */
    private void apriPopupModifica(Prenotazione p) {
        try {
            session.setPrenotazioneSelezionata(p);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/theknife/ClientTK/Common/popUpPrenotazione.fxml"));
            Parent root = loader.load();

            PopUpPrenotazioneController controller = loader.getController();
            controller.setMainController(this);

            Stage popupStage = new Stage();
            popupStage.setTitle("Modifica prenotazione");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 540, 560));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aprire la finestra di modifica prenotazione.");
        }
    }

    /**
     * Annulla la prenotazione indicata previa finestra di conferma e aggiorna la lista.
     *
     * @param p prenotazione da annullare
     */
    private void handleAnnullaPrenotazione(Prenotazione p) {
        if (InputValidator.confermaAzione(
                "Conferma annullamento",
                "Sei sicuro di voler annullare questa prenotazione?",
                "L'operazione libererà i posti prenotati e non può essere annullata.")) {
            try {
                RMIClient.getClienteService().annullaPrenotazione(p);
                printListPrenotazioni();
            } catch (DeleteException ex) {
                InputValidator.handleInput("Errore", ex.getMessage());
            } catch (RemoteException ex) {
                ex.printStackTrace();
                InputValidator.handleInput("Errore di connessione", "Impossibile annullare la prenotazione sul server.");
            }
        }
    }

    /**
     * Crea una {@code Label} formattata con stile {@code textNormal}
     * e a capo automatico per facilitare il riutilizzo nella griglia JavaFx.
     *
     * @param testo testo da visualizzare nell'etichetta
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
     * Naviga alla pagina dei ristoranti preferiti del cliente.
     *
     * @param event evento generato dal clic sul pulsante preferiti
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
    }

    /**
     * Naviga alla pagina del profilo del cliente.
     *
     * @param event evento generato dal clic sul pulsante profilo
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onProfileClick(ActionEvent event) throws IOException {
        super.onProfileClick(event);
    }

    /**
     * Torna alla dashboard del cliente.
     *
     * @param event evento generato dal clic sul pulsante indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        super.goBack(event);
    }

    /**
     * Esegue il logout del cliente previa conferma.
     *
     * @param event evento generato dal clic sul pulsante di logout
     */
    @FXML
    @Override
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
}