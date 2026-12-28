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
import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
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
import java.util.List;

/**
 * La classe {@code RecensioniRistController} gestisce la visualizzazione delle recensioni
 * associate al ristorante del ristoratore loggato.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RecensioniRistController extends RistorantiRistController {

    /** Etichetta di benvenuto per l'intestazione della pagina. */
    @FXML
    private Label welcomeLabel;

    /** Componente ListView che mostra tutte le recensioni del ristorante. */
    @FXML
    private ListView<Recensione> listaRecLabel;

    /** Riferimento al controller principale per aggiornare i dati dopo modifiche nel popup. */
    private RecensioniRistController mainController;

    /** Istanza della sessione utente corrente. */
    SessionManager session = SessionManager.getInstance();

    /** Username dell'utente loggato. */
    private final String user = session.getUsername();

    /** ID dell'utente loggato. */
    private final int id = session.getUserId();

    /** Ruolo dell'utente loggato (es. "Ristoratore"). */
    private final String ruolo = session.getRuolo();

    /**
     * Metodo di inizializzazione chiamato automaticamente da JavaFX.
     * Inizializza l'interfaccia utente e popola la lista delle recensioni.
     */
    @FXML
    @Override
    public void initialize() {
        welcomeLabel.setText("RECENSIONI");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
        printListRec();
    }

    /**
     * Recupera e stampa le recensioni del ristorante corrente.
     * Ogni recensione è visualizzata come una cella personalizzata nella ListView.
     */
    public void printListRec() {
        try {
            Label emptyLabel = new Label("Nessuna recensione presente per questo ristorante");
            emptyLabel.getStyleClass().add("textNormal");
            listaRecLabel.setPlaceholder(emptyLabel);
            if (!listaRecLabel.getStyleClass().contains("list-rist2")) {
                listaRecLabel.getStyleClass().add("list-rist2");
            }
            listaRecLabel.setVisible(true);
            listaRecLabel.setManaged(true);

            Ristorante rist = session.getRistoranteSelezionato();
            if (rist == null && SessionManager.idRist != null) {
                rist = RMIClient.getRistoratoreService().riepilogoRistorante(SessionManager.idRist);
                session.setRistoranteSelezionato(rist);
            }

            if (rist == null) {
                welcomeLabel.setText("RECENSIONI");
                listaRecLabel.setItems(FXCollections.observableArrayList());
                return;
            }

            String nomeRist = (rist.getNome() != null && !rist.getNome().isBlank())
                    ? rist.getNome().toUpperCase()
                    : "";
            welcomeLabel.setText(nomeRist.isEmpty() ? "RECENSIONI" : "RECENSIONI - " + nomeRist);

            List<Recensione> mieRecensioni = RMIClient.getRistoratoreService()
                    .visualizzaRecensioneByRistorante(rist);
            if (mieRecensioni == null) {
                mieRecensioni = java.util.Collections.emptyList();
            }
            listaRecLabel.setItems(FXCollections.observableArrayList(mieRecensioni));

            // Caricamento icone bottoni di modifica e cestino
            Image modifica = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());
            Image elimina = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

            // Cella personalizzata
            listaRecLabel.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Recensione recensione, boolean empty) {
                    super.updateItem(recensione, empty);
                    if (empty || recensione == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        GridPane grid = new GridPane();
                        grid.setHgap(12);
                        grid.setVgap(8);
                        grid.setPadding(new Insets(12, 16, 12, 16));
                        grid.prefWidthProperty().bind(listaRecLabel.widthProperty().subtract(105));
                        grid.maxWidthProperty().bind(listaRecLabel.widthProperty().subtract(105));

                        ColumnConstraints colLabel = new ColumnConstraints();
                        colLabel.setMinWidth(155);
                        colLabel.setPrefWidth(155);
                        colLabel.setHgrow(Priority.NEVER);

                        ColumnConstraints colValore = new ColumnConstraints();
                        colValore.setMinWidth(0);
                        colValore.setHgrow(Priority.ALWAYS);

                        ColumnConstraints colAzioni = new ColumnConstraints();
                        colAzioni.setMinWidth(120);
                        colAzioni.setPrefWidth(120);
                        colAzioni.setHgrow(Priority.NEVER);

                        grid.getColumnConstraints().addAll(colLabel, colValore, colAzioni);

                        Label campoAutore = new Label("Autore:");
                        campoAutore.getStyleClass().add("textNormal");
                        Label autore = new Label(recensione.getUsername() != null ? recensione.getUsername() : "");
                        autore.getStyleClass().add("textNormal");
                        autore.setWrapText(true);

                        Label campoCommento = new Label("Commento:");
                        campoCommento.getStyleClass().add("textNormal");
                        Label commenti = new Label(recensione.getTestoRecensione() != null ? recensione.getTestoRecensione() : "");
                        commenti.getStyleClass().add("textNormal");
                        commenti.setWrapText(true);
                        commenti.setMaxWidth(Double.MAX_VALUE);

                        Label campoData = new Label("Data Pubblicazione:");
                        campoData.getStyleClass().add("textNormal");
                        Label dateRec = new Label(recensione.getDataRecensione() != null ? recensione.getDataRecensione().toString() : "");
                        dateRec.getStyleClass().add("textNormal");

                        Label campoRisposta = new Label("Risposta:");
                        campoRisposta.getStyleClass().add("textNormal");
                        boolean haRisposta = recensione.getTestoRisposta() != null && !recensione.getTestoRisposta().isBlank();
                        Label risposta = new Label(haRisposta ? recensione.getTestoRisposta() : "-");
                        risposta.getStyleClass().add("textNormal");
                        risposta.setWrapText(true);
                        risposta.setMaxWidth(Double.MAX_VALUE);

                        Button modRec = new Button();
                        modRec.getStyleClass().add("accent-button");
                        ImageView iconView = new ImageView(modifica);
                        iconView.setFitWidth(24);
                        iconView.setFitHeight(24);
                        modRec.setGraphic(iconView);

                        modRec.setOnAction(e -> {
                            session.setRecensioneSelezionata(recensione);
                            openPopupRec("Risposta");
                        });

                        HBox azioniRisposta = new HBox(10);
                        azioniRisposta.setAlignment(Pos.CENTER_RIGHT);
                        azioniRisposta.getChildren().add(modRec);

                        // Bottone elimina risposta (visibile solo se esiste già una risposta)
                        if (haRisposta) {
                            Button eliminaRisposta = new Button();
                            eliminaRisposta.getStyleClass().add("accent-button");
                            ImageView iconViewElimina = new ImageView(elimina);
                            iconViewElimina.setFitWidth(24);
                            iconViewElimina.setFitHeight(24);
                            eliminaRisposta.setGraphic(iconViewElimina);

                            eliminaRisposta.setOnAction(e -> {
                                if (!InputValidator.confermaAzione(
                                        "Conferma eliminazione",
                                        "Sei sicuro di voler eliminare la risposta a questa recensione?",
                                        "L'operazione non può essere annullata.")) {
                                    return;
                                }
                                try {
                                    RMIClient.getRistoratoreService().removeRispostaRec(recensione);
                                    printListRec();
                                } catch (DeleteException ex) {
                                    InputValidator.handleInput("Errore eliminazione", ex.getMessage());
                                } catch (RemoteException ex) {
                                    ex.printStackTrace();
                                    InputValidator.handleInput("Errore di connessione", "Impossibile rimuovere la risposta dal server.");
                                }
                            });
                            azioniRisposta.getChildren().add(eliminaRisposta);
                        }

                        Label campoRating = new Label("Rating:");
                        campoRating.getStyleClass().add("textNormal");
                        Label rating = new Label(recensione.getValutazione() + " / 5");
                        rating.getStyleClass().add("textNormal");

                        // Aggiunta componenti al layout
                        grid.add(campoAutore, 0, 0);   grid.add(autore, 1, 0);
                        grid.add(campoCommento, 0, 1); grid.add(commenti, 1, 1);
                        grid.add(campoData, 0, 2);     grid.add(dateRec, 1, 2);
                        grid.add(campoRisposta, 0, 3); grid.add(risposta, 1, 3); grid.add(azioniRisposta, 2, 3);
                        grid.add(campoRating, 0, 4);   grid.add(rating, 1, 4);

                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel caricamento delle recensioni: " + e.getMessage());
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile recuperare le recensioni dal server.");
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento delle recensioni: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gestisce il pulsante "Indietro", reindirizzando alla schermata dei ristoranti.
     *
     * @param event evento generato dal click
     * @throws IOException se il caricamento della schermata fallisce
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        session.setRistoranteSelezionato(null);
        super.goTo(event, "ristorantiRist.fxml");
    }

    /**
     * Esegue il logout dell'utente corrente previa finestra di conferma.
     *
     * @param event evento generato dal click
     */
    @Override
    public void handleLogOut(ActionEvent event) {
        super.handleLogOut(event);
    }

    /**
     * Metodo override per chiudere l'applicazione in sicurezza previa finestra di conferma.
     *
     * @param event evento generato dal sistema
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Apre un popup per permettere al ristoratore di inserire o modificare una risposta alla recensione.
     *
     * @param title titolo della finestra popup
     */
    public void openPopupRec(String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("popUpRispostaRec.fxml"));
            Parent root = loader.load();
            Stage popupStage = new Stage();

            PopUpRispostaRecController controller = loader.getController();
            controller.setMainController(this);

            popupStage.setTitle(title);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 540, 300));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (IOException e) {
            System.err.println("Errore nel caricamento del file FXML:");
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Imposta il riferimento al controller principale.
     *
     * @param controller il controller principale da associare
     */
    public void setMainController(RecensioniRistController controller) {
        this.mainController = controller;
    }
}