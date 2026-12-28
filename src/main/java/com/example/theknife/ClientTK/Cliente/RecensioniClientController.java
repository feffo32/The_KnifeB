/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Cliente;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Common.model.Recensione;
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
 * Controller per la pagina "Le tue recensioni" lato Cliente.
 * Mostra i ristoranti recensiti dal cliente loggato e le relative recensioni,
 * consentendone modifica ed eliminazione.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RecensioniClientController extends DashBoardClientController {

    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Recensione> listaRecensioni;

    SessionManager session = SessionManager.getInstance();

    /**
     * Inizializza la schermata impostando il titolo e caricando l'elenco delle recensioni del cliente.
     */
    @FXML
    @Override
    public void initialize() {
        SessionManager.menu = 0;
        welcomeLabel.setText("LE TUE RECENSIONI");
        printListRecensioni();
    }

    /**
     * Visualizza nella {@code ListView} tutte le recensioni pubblicate dal cliente,
     * fornendo i pulsanti per la modifica e l'eliminazione.
     */
    public void printListRecensioni() {
        try {
            Label emptyLabel = new Label("Non hai ancora inserito nessuna recensione");
            emptyLabel.getStyleClass().add("textNormal");
            listaRecensioni.setPlaceholder(emptyLabel);

            List<Recensione> risultati = RMIClient.getClienteService()
                    .visualizzaRecensioniByCliente(session.getUserId());
            if (risultati == null) {
                risultati = Collections.emptyList();
            }

            listaRecensioni.setItems(FXCollections.observableArrayList(risultati));

            Image iconaModifica = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());
            Image iconaElimina = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

            listaRecensioni.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Recensione rec, boolean empty) {
                    super.updateItem(rec, empty);
                    if (empty || rec == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        GridPane grid = new GridPane();
                        grid.setHgap(12);
                        grid.setVgap(8);
                        grid.setPadding(new Insets(12, 16, 12, 16));
                        grid.prefWidthProperty().bind(listaRecensioni.widthProperty().subtract(105));
                        grid.maxWidthProperty().bind(listaRecensioni.widthProperty().subtract(105));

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

                        String nomeRist = (rec.getNomeRistorante() != null && !rec.getNomeRistorante().isBlank())
                                ? rec.getNomeRistorante() : "Ristorante #" + rec.getIdRistorante();
                        String dataStr = rec.getDataRecensione() != null ? DATA_FMT.format(rec.getDataRecensione()) : "";
                        String rispostaStr = (rec.getTestoRisposta() != null && !rec.getTestoRisposta().isBlank())
                                ? rec.getTestoRisposta() : "-";

                        grid.add(creaLabel("Ristorante:"), 0, 0);   grid.add(creaLabel(nomeRist), 1, 0);
                        grid.add(creaLabel("Valutazione:"), 0, 1);  grid.add(creaLabel(rec.getValutazione() + " / 5"), 1, 1);
                        grid.add(creaLabel("Data:"), 0, 2);         grid.add(creaLabel(dataStr), 1, 2);
                        grid.add(creaLabel("Commento:"), 0, 3);     grid.add(creaLabel(rec.getTestoRecensione()), 1, 3);
                        grid.add(creaLabel("Risposta:"), 0, 4);     grid.add(creaLabel(rispostaStr), 1, 4);

                        // Bottone Modifica recensione
                        Button modBtn = new Button();
                        modBtn.getStyleClass().add("accent-button");
                        ImageView iconMod = new ImageView(iconaModifica);
                        iconMod.setFitWidth(24);
                        iconMod.setFitHeight(24);
                        modBtn.setGraphic(iconMod);
                        modBtn.setOnAction(e -> apriPopupModifica(rec));

                        // Bottone Elimina recensione
                        Button delBtn = new Button();
                        delBtn.getStyleClass().add("accent-button");
                        ImageView iconDel = new ImageView(iconaElimina);
                        iconDel.setFitWidth(24);
                        iconDel.setFitHeight(24);
                        delBtn.setGraphic(iconDel);
                        delBtn.setOnAction(e -> handleEliminaRecensione(rec));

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
            InputValidator.handleInput("Errore di connessione", "Impossibile recuperare le tue recensioni dal server.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Apre la finestra popup per modificare la recensione selezionata e aggiorna la lista al termine.
     *
     * @param rec recensione da modificare
     */
    private void apriPopupModifica(Recensione rec) {
        try {
            session.setRecensioneSelezionata(rec);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/theknife/ClientTK/Cliente/popUpModificaRec.fxml"));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Modifica recensione");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 580, 360));
            popupStage.setResizable(false);
            popupStage.showAndWait();

            session.setRecensioneSelezionata(null);
            printListRecensioni();
        } catch (Exception e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aprire la finestra di modifica recensione.");
        }
    }

    /**
     * Elimina la recensione indicata previa finestra di conferma e aggiorna la lista.
     *
     * @param rec recensione da eliminare
     */
    private void handleEliminaRecensione(Recensione rec) {
        if (InputValidator.confermaAzione(
                "Conferma eliminazione",
                "Sei sicuro di voler eliminare questa recensione?",
                "L'operazione non può essere annullata.")) {
            try {
                RMIClient.getClienteService().removeRecensione(rec);
                printListRecensioni();
            } catch (DeleteException ex) {
                InputValidator.handleInput("Errore", ex.getMessage());
            } catch (RemoteException ex) {
                ex.printStackTrace();
                InputValidator.handleInput("Errore di connessione", "Impossibile eliminare la recensione sul server.");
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
     * Naviga alla pagina delle prenotazioni del cliente.
     *
     * @param event evento generato dal clic sul pulsante prenotazioni
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onPrenotazioniClick(ActionEvent event) throws IOException {
        super.onPrenotazioniClick(event);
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
