/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Ristoratore.RistorantiRistController;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Common.model.Ristorante;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;

import static com.example.theknife.ClientTK.Servizi.SessionManager.idRist;

/**
 * Controller per la visualizzazione dei dettagli di un ristorante selezionato nella ricerca o nei preferiti.
 * Recupera i dati aggiornati e, se l'utente è un cliente e il ristorante
 * supporta la prenotazione online, consente l'apertura del popup di prenotazione.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class DettaglioRistSearchController extends RistorantiRistController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private GridPane grid;

    @FXML
    private Button prenotaButton;

    /**
     * Inizializza la schermata impostando il titolo e caricando i dettagli del ristorante selezionato.
     */
    @FXML
    @Override
    public void initialize() {
        welcomeLabel.setText("DETTAGLIO DEL RISTORANTE");
        printDettagliRist();
    }

    /**
     * Recupera i dettagli aggiornati del ristorante selezionato, popola la griglia informativa
     * e abilita il pulsante di prenotazione per i clienti se la prenotazione online è attiva.
     */
    private void printDettagliRist() {
        try {
            grid.getChildren().clear();
            grid.getColumnConstraints().clear();

            Ristorante rist = null;
            if (idRist != null) {
                rist = RMIClient.getRistoratoreService().riepilogoRistorante(idRist);
            }
            if (rist == null) {
                rist = SessionManager.getInstance().getRistoranteSelezionato();
            }
            if (rist == null) {
                InputValidator.handleInput("Errore", "Impossibile trovare i dettagli del ristorante selezionato.");
                return;
            }
            SessionManager.getInstance().setRistoranteSelezionato(rist);

            //Se l'utente è un cliente e il ristorante ha abilitato il prenota online, faccio comparire nel top bar il pulsante prenota
            boolean puoPrenotare = SessionManager.getInstance().isCliente() && rist.isPrenotazioneOnline();
            if (prenotaButton != null) {
                prenotaButton.setVisible(puoPrenotare);
                prenotaButton.setManaged(puoPrenotare);
            }

            String via = rist.getIndirizzo() != null ? rist.getIndirizzo() : "";
            String civico = (rist.getnCivico() != null && !rist.getnCivico().isBlank()) ? " " + rist.getnCivico() : "";
            String cap = (rist.getCap() != null && !rist.getCap().isBlank()) ? ", " + rist.getCap() : "";
            String indirizzoCompleto = (via + civico + cap).trim();

            String cittaVal = rist.getCitta() != null ? rist.getCitta() : "";
            String statoVal = (rist.getStato() != null && !rist.getStato().isBlank()) ? ", " + rist.getStato() : "";
            String localitaCompleta = (cittaVal + statoVal).trim();

            Label nomeLabel = creaLabel("Nome: ");
            Label nome = creaLabel(rist.getNome());

            Label indirizzoLabel = creaLabel("Indirizzo: ");
            Label indirizzo = creaLabel(indirizzoCompleto);

            Label cittaLabel = creaLabel("Città: ");
            Label citta = creaLabel(localitaCompleta);

            Label cucinaLabel = creaLabel("Cucina: ");
            Label cucina = creaLabel(rist.getTipoCucina());

            Label telefonoLabel = creaLabel("Telefono: ");
            Label telefono = creaLabel(rist.getTelefono());

            Label emailLabel = creaLabel("Email: ");
            Label email = creaLabel(rist.getEmail());

            Label urlLabel = creaLabel("Url: ");
            Label url = creaLabel(rist.getWebsiteUrl());

            Label descrizioneLabel = creaLabel("Descrizione: ");
            Label descrizione = creaLabel(rist.getDescrizione());

            Label prezzoLabel = creaLabel("Prezzo: ");
            Label prezzo = creaLabel(rist.getFasciaPrezzi());

            Label numStelleLabel = creaLabel("Numero di stelle: ");
            Label stelle = creaLabel(rist.getNumeroStelle() != null ? String.valueOf(rist.getNumeroStelle()) : "0");

            Label serviziLabel = creaLabel("Servizi: ");
            Label servizi = creaLabel(rist.getServizi());

            Label postiLabel = creaLabel("Numero posti: ");
            Label posti = creaLabel(String.valueOf(rist.getNumPosti()));

            Label mediaLabel = creaLabel("Valutazione media: ");
            Label media = creaLabel(rist.getMediaRecensioni() + " (" + rist.getNumRecensioni() + " recensioni)");

            Label deliveryLabel = creaLabel("Delivery: ");
            Label delivery = creaLabel(rist.isDelivery() ? "Si" : "No");

            Label bookingOnlineLabel = creaLabel("Booking online: ");
            Label booking = creaLabel(rist.isPrenotazioneOnline() ? "Si" : "No");

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setPercentWidth(28);
            col1.setMinWidth(175);
            ColumnConstraints col2 = new ColumnConstraints();
            col2.setPercentWidth(72);
            col2.setMinWidth(0);
            grid.getColumnConstraints().addAll(col1, col2);

            grid.setPrefWidth(Double.MAX_VALUE);
            grid.setMaxWidth(Double.MAX_VALUE);
            grid.setHgap(15);
            grid.setVgap(12);
            grid.setPadding(new Insets(20));
            if (!grid.getStyleClass().contains("list-rist")) {
                grid.getStyleClass().add("list-rist");
            }

            GridPane.setFillWidth(nome, true);
            GridPane.setFillWidth(indirizzo, true);
            GridPane.setFillWidth(citta, true);
            GridPane.setFillWidth(cucina, true);
            GridPane.setFillWidth(telefono, true);
            GridPane.setFillWidth(email, true);
            GridPane.setFillWidth(url, true);
            GridPane.setFillWidth(descrizione, true);
            GridPane.setFillWidth(prezzo, true);
            GridPane.setFillWidth(stelle, true);
            GridPane.setFillWidth(servizi, true);
            GridPane.setFillWidth(posti, true);
            GridPane.setFillWidth(media, true);

            grid.add(nomeLabel, 0, 0);          grid.add(nome, 1, 0);
            grid.add(indirizzoLabel, 0, 1);     grid.add(indirizzo, 1, 1);
            grid.add(cittaLabel, 0, 2);         grid.add(citta, 1, 2);
            grid.add(cucinaLabel, 0, 3);        grid.add(cucina, 1, 3);
            grid.add(telefonoLabel, 0, 4);      grid.add(telefono, 1, 4);
            grid.add(emailLabel, 0, 5);         grid.add(email, 1, 5);
            grid.add(urlLabel, 0, 6);           grid.add(url, 1, 6);
            grid.add(descrizioneLabel, 0, 7);   grid.add(descrizione, 1, 7);
            grid.add(prezzoLabel, 0, 8);        grid.add(prezzo, 1, 8);
            grid.add(numStelleLabel, 0, 9);     grid.add(stelle, 1, 9);
            grid.add(serviziLabel, 0, 10);      grid.add(servizi, 1, 10);
            grid.add(postiLabel, 0, 11);        grid.add(posti, 1, 11);
            grid.add(mediaLabel, 0, 12);        grid.add(media, 1, 12);
            grid.add(deliveryLabel, 0, 13);     grid.add(delivery, 1, 13);
            grid.add(bookingOnlineLabel, 0, 14);grid.add(booking, 1, 14);

        } catch (RemoteException e) {
            System.err.println("Errore RMI nel caricamento dei dettagli del ristorante: " + e.getMessage());
            e.printStackTrace();
            InputValidator.handleInput("Errore di connessione", "Impossibile caricare i dettagli del ristorante dal server.");
        } catch (Exception e) {
            System.err.println("Errore imprevisto nel caricamento dei dettagli del ristorante: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Crea una {@code Label} formattata con stile {@code textNormal},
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
     * Apre la finestra popup modale per effettuare una nuova prenotazione presso il ristorante selezionato.
     *
     * @param event evento generato dal clic sul pulsante prenota
     */
    @FXML
    private void onPrenotaClick(ActionEvent event) {
        try {
            SessionManager.getInstance().setPrenotazioneSelezionata(null);
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/theknife/ClientTK/Common/popUpPrenotazione.fxml"));
            Parent root = loader.load();
            Stage popupStage = new Stage();
            popupStage.setTitle("Prenota un tavolo");
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root, 540, 560));
            popupStage.setResizable(false);
            popupStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            InputValidator.handleInput("Errore", "Impossibile aprire la finestra di prenotazione.");
        }
    }
}