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
import com.example.theknife.Common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.Collections;
import java.util.List;

/**
 * Controller per la visualizzazione dei ristoranti preferiti dell'utente Cliente.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RistorantiPrefClientController extends DashBoardClientController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Ristorante> listaRistLabel;

    SessionManager session = SessionManager.getInstance();

    /**
     * Inizializza la schermata impostando il contesto di navigazione e caricando
     * l'elenco dei ristoranti preferiti del cliente.
     */
    @FXML
    @Override
    public void initialize() {
        SessionManager.menu = 1;
        welcomeLabel.setText("I TUOI RISTORANTI PREFERITI");
        printListPrefUte();
    }

    /**
     * Visualizza nella {@code ListView} i ristoranti preferiti del cliente,
     * consentendo di consultarne dettagli, recensioni o rimuoverli dai preferiti.
     */
    public void printListPrefUte() {
        try {
            List<Ristorante> risultati = RMIClient.getUtenteService().prefUte(session.getUserId());
            if (risultati == null) {
                risultati = Collections.emptyList();
            }

            Label emptyLabel = new Label("Non hai ancora aggiunto ristoranti ai preferiti");
            emptyLabel.getStyleClass().add("textNormal");
            listaRistLabel.setPlaceholder(emptyLabel);

            listaRistLabel.setItems(FXCollections.observableArrayList(risultati));

            if (!listaRistLabel.getStyleClass().contains("list-rist2")) {
                listaRistLabel.getStyleClass().add("list-rist2");
            }

            Image iconaDettaglio = new Image(getClass().getResource("/com/example/theknife/icone/dettaglio.png").toExternalForm());
            Image iconaRecensioni = new Image(getClass().getResource("/com/example/theknife/icone/recensioni.png").toExternalForm());
            Image cuorePieno = new Image(getClass().getResource("/com/example/theknife/icone/cuorePieno.png").toExternalForm());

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
                        grid.prefWidthProperty().bind(listaRistLabel.widthProperty().subtract(60));
                        grid.maxWidthProperty().bind(listaRistLabel.widthProperty().subtract(60));

                        Label nomeLabel = new Label(ristorante.getNome());
                        nomeLabel.getStyleClass().add("textNormal3");

                        Label cucinaLabel = new Label(ristorante.getTipoCucina());
                        cucinaLabel.getStyleClass().add("textNormal3");

                        Label ratingLabel = new Label(String.valueOf(ristorante.getMediaRecensioni()));
                        ratingLabel.getStyleClass().add("textNormal3");

                        // Bottone Dettaglio
                        Button dettaglioButton = new Button();
                        dettaglioButton.getStyleClass().add("accent-button");
                        ImageView iconView3 = new ImageView(iconaDettaglio);
                        iconView3.setFitWidth(24);
                        iconView3.setFitHeight(24);
                        dettaglioButton.setGraphic(iconView3);
                        dettaglioButton.setOnAction(e -> {
                            try {
                                session.setRistoranteSelezionato(ristorante);
                                SessionManager.counter = 1;
                                SessionManager.counter1 = 1;
                                SessionManager.counter2 = 1;
                                goTo(e, "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml");
                            } catch (IOException ex) {
                                throw new RuntimeException(ex);
                            }
                        });

                        // Bottone Recensioni
                        Button recensioneButton = new Button();
                        recensioneButton.getStyleClass().add("accent-button");
                        ImageView iconView4 = new ImageView(iconaRecensioni);
                        iconView4.setFitWidth(24);
                        iconView4.setFitHeight(24);
                        recensioneButton.setGraphic(iconView4);
                        recensioneButton.setOnAction(e -> {
                            try {
                                session.setRistoranteSelezionato(ristorante);
                                goTo(e, "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml");
                            } catch (IOException ex) {
                                throw new RuntimeException(ex);
                            }
                        });

                        // Bottone rimozione dai Preferiti
                        Button prefButton = new Button();
                        prefButton.getStyleClass().add("accent-button");
                        ImageView iconView2 = new ImageView(cuorePieno);
                        iconView2.setFitWidth(24);
                        iconView2.setFitHeight(24);
                        prefButton.setGraphic(iconView2);
                        prefButton.setOnAction(e -> {
                            try {
                                session.setRistoranteSelezionato(ristorante);
                                RMIClient.getUtenteService().removePrefe(ristorante, session.getUserId());
                                printListPrefUte();
                            } catch (DeleteException ex) {
                                ex.printStackTrace();
                                InputValidator.handleInput("Errore preferiti", ex.getMessage());
                            } catch (RemoteException ex) {
                                ex.printStackTrace();
                                InputValidator.handleInput("Errore di connessione", "Impossibile rimuovere il ristorante dai preferiti.");
                            }
                        });

                        grid.add(nomeLabel, 0, 0);
                        grid.add(cucinaLabel, 1, 0);
                        grid.add(ratingLabel, 2, 0);
                        grid.add(dettaglioButton, 3, 0);
                        grid.add(recensioneButton, 4, 0);
                        grid.add(prefButton, 5, 0);

                        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(32);
                        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(24);
                        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(14);
                        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(10);
                        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(10);
                        ColumnConstraints col6 = new ColumnConstraints(); col6.setPercentWidth(10);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel recupero dei ristoranti preferiti: " + e.getMessage());
            e.printStackTrace();
            InputValidator.handleInput("Errore di connessione", "Impossibile caricare i ristoranti preferiti dal server.");
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento dei preferiti: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gestisce il clic sul pulsante preferiti rimanendo nella pagina corrente.
     *
     * @param event evento generato dal clic
     * @throws IOException in caso di errore durante la navigazione
     */
    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        // Già nella pagina dei ristoranti preferiti del cliente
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
}