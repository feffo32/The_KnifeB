package com.example.the_knife.ClientTK.Cliente;

import com.example.the_knife.ClientTK.InputValidator;
import com.example.the_knife.ClientTK.RMIClient;
import com.example.the_knife.ClientTK.SessionManager;
import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.common.model.Prenotazione;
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
import java.util.Optional;

/**
 * Controller per la pagina "Le tue prenotazioni" lato Cliente.
 * Mostra la lista delle prenotazioni effettuate con possibilità di modifica e annullamento tramite RMI.
 */
public class PrenotazioniClientController extends DashBoardClientController {

    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Prenotazione> listaPrenotazioni;

    SessionManager session = SessionManager.getInstance();

    @FXML
    @Override
    public void initialize() {
        SessionManager.menu = 0;
        welcomeLabel.setText("LE TUE PRENOTAZIONI");
        printListPrenotazioni();
    }

    public void printListPrenotazioni() {
        try {
            Label emptyLabel = new Label("Non hai ancora effettuato nessuna prenotazione");
            emptyLabel.getStyleClass().add("textNormal");
            listaPrenotazioni.setPlaceholder(emptyLabel);

            if (!listaPrenotazioni.getStyleClass().contains("list-rist3")) {
                listaPrenotazioni.getStyleClass().add("list-rist3");
            }

            List<Prenotazione> risultati = RMIClient.getClienteService()
                    .visualizzaPrenotazioniByCliente(session.getUserId());
            if (risultati == null) {
                risultati = Collections.emptyList();
            }

            listaPrenotazioni.setItems(FXCollections.observableArrayList(risultati));

            Image iconaModifica = new Image(getClass().getResource("/com/example/the_knife/icone/modifica.png").toExternalForm());
            Image iconaElimina = new Image(getClass().getResource("/com/example/the_knife/icone/cestino.png").toExternalForm());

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

    private void apriPopupModifica(Prenotazione p) {
        try {
            session.setPrenotazioneSelezionata(p);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/the_knife/ClientTK/Cliente/popUpPrenotazione.fxml"));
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

    private void handleAnnullaPrenotazione(Prenotazione p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Annulla prenotazione");
        confirm.setHeaderText("Vuoi davvero annullare questa prenotazione?");
        confirm.setContentText("L'operazione libererà i posti prenotati");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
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

    private Label creaLabel(String testo) {
        Label label = new Label(testo != null ? testo : "");
        label.getStyleClass().add("textNormal");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
    }

    @FXML
    @Override
    protected void onProfileClick(ActionEvent event) throws IOException {
        super.onProfileClick(event);
    }

    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        super.goBack(event);
    }

    @FXML
    @Override
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
    }

    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }
}