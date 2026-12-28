/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Cliente.PopUpModificaRecController;
import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Ristoratore.RecensioniRistController;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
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
import java.util.Collections;
import java.util.List;

/**
 * Controller della schermata di visualizzazione delle recensioni di un ristorante
 * accessibile da ricerca o preferiti.
 * Solo gli utenti loggati con ruolo {@code Cliente} possono inserire, modificare o eliminare
 * le proprie recensioni (al massimo una per ristorante); per gli utenti Guest
 * l'autore viene mostrato in forma anonima ({@code user_anonimo}).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RecensioneRistSearchController extends RecensioniRistController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Recensione> listaRecLabel;

    @FXML
    private Button ButtonRecensione;

    @FXML
    private TextField CommentoFiled;

    @FXML
    private TextField RatingField;

    @FXML
    private GridPane grigliaRec;

    SessionManager session = SessionManager.getInstance();

    private RecensioneRistSearchController mainController;

    /**
     * Inizializza la schermata mostrando il form di inserimento recensione solo per i clienti
     * autenticati e caricando l'elenco delle recensioni del ristorante selezionato.
     */
    @FXML
    @Override
    public void initialize() {
        welcomeLabel.setText("RECENSIONI");

        // Solo il Cliente può scrivere recensioni (vincolo V_2)
        if (session.isCliente()) {
            grigliaRec.setVisible(true);
            grigliaRec.setManaged(true);

            ButtonRecensione.setOnAction(e -> {
                try {
                    String commento = CommentoFiled.getText() != null ? CommentoFiled.getText().trim() : "";
                    InputValidator.validaCommento(commento);
                    String rating = RatingField.getText() != null ? RatingField.getText().trim() : "";
                    InputValidator.validaRating(rating);
                    int valutazione = Integer.parseInt(rating);

                    Ristorante rist = session.getRistoranteSelezionato();
                    if (rist == null && SessionManager.idRist != null) {
                        rist = RMIClient.getRistoratoreService().riepilogoRistorante(SessionManager.idRist);
                        session.setRistoranteSelezionato(rist);
                    }
                    if (rist == null) {
                        handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }

                    Recensione newRec = new Recensione(
                            0,
                            session.getUserId(),
                            rist.getIdRistorante(),
                            session.getUsername(),
                            commento,
                            valutazione,
                            LocalDate.now(),
                            null
                    );

                    RMIClient.getClienteService().aggiungiRecensione(newRec);

                    RatingField.clear();
                    CommentoFiled.clear();
                    printListRec();
                } catch (InsertException ex) {
                    handleInput("Recensione già presente", ex.getMessage());
                } catch (RuntimeException ignored) {
                    // Alert già mostrato da InputValidator
                } catch (Exception ex) {
                    ex.printStackTrace();
                    handleInput("Errore", "Impossibile aggiungere la recensione: " + ex.getMessage());
                }
            });
        } else {
            grigliaRec.setVisible(false);
            grigliaRec.setManaged(false);
        }

        printListRec();
    }

    /**
     * Visualizza nella {@code ListView} tutte le recensioni del ristorante selezionato,
     * oscurando lo username per gli utenti non autenticati e abilitando modifica/eliminazione
     * sulle sole recensioni del cliente loggato.
     */
    @Override
    public void printListRec() {
        try {
            Label emptyLabel = new Label("Nessuna recensione presente per questo ristorante");
            emptyLabel.getStyleClass().add("textNormal");
            listaRecLabel.setPlaceholder(emptyLabel);
            if (!listaRecLabel.getStyleClass().contains("list-rist2")) {
                listaRecLabel.getStyleClass().add("list-rist2");
            }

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

            List<Recensione> mieRecensioni = RMIClient.getUtenteService()
                    .visualizzaRecensioneByRistorante(rist);
            if (mieRecensioni == null) {
                mieRecensioni = Collections.emptyList();
            }

            listaRecLabel.setItems(FXCollections.observableArrayList(mieRecensioni));

            Image iconaModifica = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());
            Image iconaElimina = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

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
                        grid.getColumnConstraints().addAll(colLabel, colValore);

                        Label campoAutore = new Label("Autore:");
                        campoAutore.getStyleClass().add("textNormal");
                        String testoAutore = !session.isLoggedIn()
                                ? "user_anonimo"
                                : (recensione.getUsername() != null ? recensione.getUsername() : "");
                        Label autore = new Label(testoAutore);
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
                        String testoRisp = (recensione.getTestoRisposta() != null && !recensione.getTestoRisposta().isBlank())
                                ? recensione.getTestoRisposta() : "-";
                        Label risposta = new Label(testoRisp);
                        risposta.getStyleClass().add("textNormal");
                        risposta.setWrapText(true);
                        risposta.setMaxWidth(Double.MAX_VALUE);

                        Label campoRating = new Label("Rating:");
                        campoRating.getStyleClass().add("textNormal");
                        Label rating = new Label(recensione.getValutazione() + " / 5");
                        rating.getStyleClass().add("textNormal");

                        grid.add(campoAutore, 0, 0);   grid.add(autore, 1, 0);
                        grid.add(campoCommento, 0, 1); grid.add(commenti, 1, 1);
                        grid.add(campoData, 0, 2);     grid.add(dateRec, 1, 2);
                        grid.add(campoRisposta, 0, 3); grid.add(risposta, 1, 3);
                        grid.add(campoRating, 0, 4);   grid.add(rating, 1, 4);

                        if (session.isCliente() && recensione.getIdCliente() == session.getUserId()) {
                            Button modifica = new Button();
                            modifica.getStyleClass().add("accent-button");
                            ImageView iconView = new ImageView(iconaModifica);
                            iconView.setFitWidth(24);
                            iconView.setFitHeight(24);
                            modifica.setGraphic(iconView);
                            modifica.setOnAction(e -> {
                                session.setRecensioneSelezionata(recensione);
                                openPopup("Modifica recensione");
                            });

                            Button elimina = new Button();
                            elimina.getStyleClass().add("accent-button");
                            ImageView iconView2 = new ImageView(iconaElimina);
                            iconView2.setFitWidth(24);
                            iconView2.setFitHeight(24);
                            elimina.setGraphic(iconView2);
                            elimina.setOnAction(e -> {
                                if (!InputValidator.confermaAzione(
                                        "Conferma eliminazione",
                                        "Sei sicuro di voler eliminare questa recensione?",
                                        "L'operazione non può essere annullata.")) {
                                    return;
                                }
                                try {
                                    RMIClient.getClienteService().removeRecensione(recensione);
                                    printListRec();
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                    handleInput("Errore", "Impossibile rimuovere la recensione: " + ex.getMessage());
                                }
                            });

                            HBox azioniBox = new HBox(12, modifica, elimina);
                            grid.add(azioniBox, 1, 5);
                        }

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
     * Torna alla schermata di provenienza (pagina iniziale, dashboard o preferiti)
     * in base allo stato di navigazione salvato in {@link SessionManager}.
     *
     * @param event evento generato dal clic sul pulsante indietro
     * @throws IOException se la schermata di destinazione non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        if (SessionManager.pagina == 0) {
            if (SessionManager.counter != 1) SessionManager.counter = 0;
            super.goTo(event, "/com/example/theknife/ClientTK/Common/startPage.fxml");
        } else if (SessionManager.pagina == 2) {
            if (SessionManager.menu == 1) {
                super.goTo(event, "/com/example/theknife/ClientTK/Cliente/ristorantiPrefClient.fxml");
            } else {
                super.goTo(event, "/com/example/theknife/ClientTK/Cliente/dashBoardClient.fxml");
            }
        } else if (SessionManager.pagina == 1) {
            if (SessionManager.menu == 1) {
                super.goTo(event, "/com/example/theknife/ClientTK/Ristoratore/ristorantiPrefRist.fxml");
            } else {
                super.goTo(event, "/com/example/theknife/ClientTK/Ristoratore/dashBoardRist.fxml");
            }
        }
    }

    /**
     * Chiude l'applicazione previa finestra di conferma.
     *
     * @param event evento generato dalla richiesta di chiusura
     */
    @Override
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Apre la finestra popup modale per modificare la recensione selezionata in sessione.
     *
     * @param title titolo della finestra popup
     */
    @Override
    public void openPopup(String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/theknife/ClientTK/Cliente/popUpModificaRec.fxml"));
            Parent root = loader.load();
            Stage popupStage = new Stage();

            PopUpModificaRecController controller = loader.getController();
            controller.setMainController(this);

            popupStage.setTitle(title);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 580, 360));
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
     * Imposta il riferimento al controller principale delle recensioni.
     *
     * @param controller istanza del controller principale
     */
    public void setMainController(RecensioneRistSearchController controller) {
        this.mainController = controller;
    }
}