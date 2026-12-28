/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Ristoratore;

import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Common.interfaces.UtenteInterface;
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
 * Controller per la gestione della pagina dei ristoranti preferiti di un ristoratore.
 * <p>
 * Permette la visualizzazione della lista dei ristoranti preferiti dell'utente
 * e consente operazioni di dettaglio, recensioni (solo lettura / risposta) e rimozione dai preferiti.
 * </p>
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RistorantiPrefRistController extends DashBoardRistController {

    /** Etichetta di benvenuto con il titolo della pagina. */
    @FXML
    private Label welcomeLabel;

    /** Lista visiva dei ristoranti preferiti mostrati all’utente. */
    @FXML
    private ListView<Ristorante> listaRistLabel;

    /** Istanza della sessione dell’utente attualmente loggato. */
    private final SessionManager session = SessionManager.getInstance();

    /** Username dell’utente corrente. */
    private final String user = session.getUsername();

    /** ID dell’utente corrente. */
    private final int id = session.getUserId();

    /** Ruolo dell’utente corrente. */
    private final String ruolo = session.getRuolo();

    /**
     * Metodo chiamato automaticamente all’inizializzazione del controller.
     * Imposta l’interfaccia e carica i ristoranti preferiti.
     */
    @FXML
    @Override
    public void initialize() {
        SessionManager.menu = 1;
        welcomeLabel.setText("I TUOI RISTORANTI PREFERITI");
        System.out.println("Utente: " + user + " Id: " + id + " Ruolo: " + ruolo);
        printListPrefUte();
    }

    /**
     * Recupera i ristoranti preferiti del ristoratore e popola la lista con
     * pulsanti per dettaglio, recensioni e rimozione dai preferiti.
     */
    public void printListPrefUte() {
        try {
            UtenteInterface utenteService = RMIClient.getUtenteService();
            List<Ristorante> risultati = utenteService.prefUte(id);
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

            // Carico le icone una sola volta fuori dalla cell factory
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

                        // BOTTONE DETTAGLIO
                        Button dettaglioButton = new Button();
                        dettaglioButton.getStyleClass().add("accent-button");
                        ImageView iconView3 = new ImageView(iconaDettaglio);
                        iconView3.setFitWidth(24);
                        iconView3.setFitHeight(24);
                        dettaglioButton.setGraphic(iconView3);
                        dettaglioButton.setOnAction(e -> {
                            try {
                                SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                                SessionManager.counter = 1;
                                SessionManager.counter1 = 1;
                                SessionManager.counter2 = 1;
                                goTo(e, "/com/example/theknife/ClientTK/Common/dettaglioRistSearch.fxml");
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        });

                        // BOTTONE RECENSIONI
                        Button recensioneButton = new Button();
                        recensioneButton.getStyleClass().add("accent-button");
                        ImageView iconView4 = new ImageView(iconaRecensioni);
                        iconView4.setFitWidth(24);
                        iconView4.setFitHeight(24);
                        recensioneButton.setGraphic(iconView4);
                        recensioneButton.setOnAction(e -> {
                            try {
                                SessionManager.getInstance().setRistoranteSelezionato(ristorante);
                                goTo(e, "/com/example/theknife/ClientTK/Common/recensioneRistSearch.fxml");
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        });

                        // BOTTONE RIMOZIONE DAI PREFERITI
                        Button prefButton = new Button();
                        prefButton.getStyleClass().add("accent-button");
                        ImageView iconView2 = new ImageView(cuorePieno);
                        iconView2.setFitWidth(24);
                        iconView2.setFitHeight(24);
                        prefButton.setGraphic(iconView2);
                        prefButton.setOnAction(e -> {
                            try {
                                utenteService.removePrefe(ristorante, id);
                                // Aggiorna subito la lista locale (oppure richiama printListPrefUte())
                                listaRistLabel.getItems().remove(ristorante);
                            } catch (RemoteException | DeleteException ex) {
                                System.err.println("Errore nella rimozione dai preferiti: " + ex.getMessage());
                                ex.printStackTrace();
                            }
                        });

                        grid.add(nomeLabel, 0, 0);
                        grid.add(cucinaLabel, 1, 0);
                        grid.add(ratingLabel, 2, 0);
                        grid.add(dettaglioButton, 3, 0);
                        grid.add(recensioneButton, 4, 0);
                        grid.add(prefButton, 5, 0);

                        ColumnConstraints col1 = new ColumnConstraints();
                        col1.setPercentWidth(32);
                        ColumnConstraints col2 = new ColumnConstraints();
                        col2.setPercentWidth(24);
                        ColumnConstraints col3 = new ColumnConstraints();
                        col3.setPercentWidth(14);
                        ColumnConstraints col4 = new ColumnConstraints();
                        col4.setPercentWidth(10);
                        ColumnConstraints col5 = new ColumnConstraints();
                        col5.setPercentWidth(10);
                        ColumnConstraints col6 = new ColumnConstraints();
                        col6.setPercentWidth(10);
                        grid.getColumnConstraints().addAll(col1, col2, col3, col4, col5, col6);
                        grid.getStyleClass().add("grid-list");
                        setGraphic(grid);
                    }
                }
            });
        } catch (RemoteException e) {
            System.err.println("Errore RMI nel caricamento dei ristoranti preferiti: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento dei ristoranti preferiti: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Naviga alla lista dei ristoranti gestiti dal ristoratore.
     *
     * @param event evento generato dal click su Miei Ristoranti
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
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
     * Torna alla dashboard del ristoratore azzerando i contatori di navigazione.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    @Override
    protected void goBack(ActionEvent event) throws IOException {
        SessionManager.counter2 = 0;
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
}