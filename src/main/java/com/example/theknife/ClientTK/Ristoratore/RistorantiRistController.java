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
import com.example.theknife.Common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.Collections;
import java.util.List;

/**
 * Controller per la visualizzazione e gestione dei ristoranti associati
 * a un ristoratore loggato.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RistorantiRistController extends DashBoardRistController {

    /** Etichetta di benvenuto con il titolo della pagina. */
    @FXML
    private Label welcomeLabel;

    /** Lista visiva dei ristoranti mostrati all’utente. */
    @FXML
    private ListView<Ristorante> listaRistLabel;

    /** Istanza della sessione dell’utente attualmente loggato. */
    SessionManager session = SessionManager.getInstance();

    /**
     * Inizializza la schermata impostando il titolo e caricando i ristoranti del ristoratore loggato.
     *
     * @throws IOException in caso di errore nel caricamento iniziale
     */
    @Override
    public void initialize() throws IOException {
        String currentUser = session.getUsername() != null ? session.getUsername() : "";
        welcomeLabel.setText("I TUOI RISTORANTI " + currentUser.toUpperCase());
        printListRist();
    }

    /**
     * Recupera i ristoranti di proprietà del ristoratore e popola la lista
     * con la valutazione media e i pulsanti di dettaglio, recensioni ed eliminazione.
     */
    public void printListRist() {
        try {
            List<Ristorante> mieiRistoranti = RMIClient.getRistoratoreService()
                    .getRistoranteByIdRistoratore(session.getUserId());
            if (mieiRistoranti == null) {
                mieiRistoranti = Collections.emptyList();
            }

            Label emptyLabel = new Label("Non hai ancora registrato nessun ristorante");
            emptyLabel.getStyleClass().add("textNormal");
            listaRistLabel.setPlaceholder(emptyLabel);

            listaRistLabel.setItems(FXCollections.observableArrayList(mieiRistoranti));

            Image iconaDettaglio = new Image(getClass().getResource("/com/example/theknife/icone/dettaglio.png").toExternalForm());
            Image iconaRecensioni = new Image(getClass().getResource("/com/example/theknife/icone/recensioni.png").toExternalForm());
            Image iconaElimina = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

            if (!listaRistLabel.getStyleClass().contains("list-rist2")) {
                listaRistLabel.getStyleClass().add("list-rist2");
            }

            listaRistLabel.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Ristorante ristorante, boolean empty) {
                    super.updateItem(ristorante, empty);
                    if (empty || ristorante == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        GridPane grid = new GridPane();
                        grid.setHgap(10);
                        grid.setVgap(5);
                        grid.setPadding(new Insets(5));

                        Label nomeLabel = new Label(ristorante.getNome());
                        nomeLabel.getStyleClass().add("textNormal3");

                        Label indirizzoLabel = new Label(ristorante.getCitta());
                        indirizzoLabel.getStyleClass().add("textNormal3");

                        Label cucinaLabel = new Label(ristorante.getTipoCucina());
                        cucinaLabel.getStyleClass().add("textNormal3");

                        Label ratingLabel = new Label(String.valueOf(ristorante.getMediaRecensioni()));
                        ratingLabel.getStyleClass().add("textNormal3");

                        Button dettaglioButton = new Button();
                        dettaglioButton.getStyleClass().add("accent-button");
                        ImageView iconView = new ImageView(iconaDettaglio);
                        iconView.setFitWidth(24);
                        iconView.setFitHeight(24);
                        dettaglioButton.setGraphic(iconView);
                        dettaglioButton.setOnAction(e -> {
                            try {
                                SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                                goTo(e, "dettaglioRist.fxml");
                            } catch (IOException ex) {
                                throw new RuntimeException(ex);
                            }
                        });

                        Button recensioneButton = new Button();
                        recensioneButton.getStyleClass().add("accent-button");
                        ImageView iconView2 = new ImageView(iconaRecensioni);
                        iconView2.setFitWidth(24);
                        iconView2.setFitHeight(24);
                        recensioneButton.setGraphic(iconView2);
                        recensioneButton.setOnAction(e -> {
                            try {
                                SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                                goTo(e, "recensioniRist.fxml");
                            } catch (IOException ex) {
                                throw new RuntimeException(ex);
                            }
                        });

                        Button eliminaButton = new Button();
                        eliminaButton.getStyleClass().add("accent-button");
                        ImageView iconView3 = new ImageView(iconaElimina);
                        iconView3.setFitWidth(24);
                        iconView3.setFitHeight(24);
                        eliminaButton.setGraphic(iconView3);
                        eliminaButton.setOnAction(e -> {
                            if (!InputValidator.confermaAzione(
                                    "Conferma eliminazione",
                                    "Sei sicuro di voler eliminare il ristorante \"" + ristorante.getNome() + "\"?",
                                    "Verranno eliminate anche tutte le recensioni e prenotazioni associate. L'operazione non può essere annullata.")) {
                                return;
                            }
                            try {
                                SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                                RMIClient.getRistoratoreService().removeRistorante(ristorante);
                                printListRist();
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                InputValidator.handleInput("Errore", "Impossibile eliminare il ristorante: " + ex.getMessage());
                            }
                        });

                        grid.add(nomeLabel, 0, 0);
                        grid.add(indirizzoLabel, 1, 0);
                        grid.add(cucinaLabel, 2, 0);
                        grid.add(ratingLabel, 3, 0);
                        grid.add(dettaglioButton, 4, 0);
                        grid.add(recensioneButton, 5, 0);
                        grid.add(eliminaButton, 6, 0);

                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(26);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(18);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(18);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(8);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(10);
                        ColumnConstraints col6 = new ColumnConstraints(); col6.setPercentWidth(10);
                        ColumnConstraints col7 = new ColumnConstraints(); col7.setPercentWidth(10);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6, col7);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel recupero dei ristoranti del ristoratore: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel recupero dei ristoranti: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Naviga alla schermata di inserimento di un nuovo ristorante.
     *
     * @param event evento generato dal click su Aggiungi Ristorante
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    public void onAddRistClick(ActionEvent event) throws IOException {
        super.onAddRistClick(event);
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

    /**
     * Torna alla dashboard del ristoratore.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        super.goBack(event);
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
     * Naviga alla lista dei ristoranti preferiti del ristoratore.
     *
     * @param event evento generato dal click su Miei Preferiti
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onPreferitiClick(ActionEvent event) throws IOException {
        SessionManager.counter1 = 0;
        super.goTo(event, "ristorantiPrefRist.fxml");
    }

    /**
     * Apre la finestra popup per modificare il campo del ristorante selezionato.
     *
     * @param title titolo della finestra popup
     */
    public void openPopup(String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("popUpModificaRist.fxml"));
            Parent root = loader.load();
            Stage popupStage = new Stage();

            PopUpModificaRistController controller = loader.getController();
            controller.setMainController((DettaglioRistController) this);

            popupStage.setTitle(title);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            int width = (SessionManager.idScelta == 8) ? 540 : 500;
            int height = (SessionManager.idScelta == 8) ? 300 : 230;
            popupStage.setScene(new Scene(root, width, height));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (IOException e) {
            System.err.println("Errore nel caricamento del file FXML:");
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}