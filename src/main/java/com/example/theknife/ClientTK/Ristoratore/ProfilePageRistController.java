/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Ristoratore;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.CommonController.PopUpProfController;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.RiepilogoUtenteException;
import com.example.theknife.Common.model.Utente;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;

/**
 * Controller per la pagina profilo del ristoratore (e classe base per il profilo cliente).
 * Gestisce la visualizzazione, la modifica dei dati e l'eliminazione dell'account.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ProfilePageRistController extends DashBoardRistController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private GridPane grid;

    private ProfilePageRistController mainController;

    SessionManager session = SessionManager.getInstance();

    /**
     * Esegue il logout dell'utente corrente previa finestra di conferma.
     *
     * @param event evento generato dal click su Esci
     */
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
     * Inizializza la pagina profilo del ristoratore caricando i dati aggiornati dell'utente.
     */
    @FXML
    public void initialize() {
        String currentUser = session.getUsername() != null ? session.getUsername() : "";
        welcomeLabel.setText("IL TUO PROFILO " + currentUser.toUpperCase());
        printDettaglioUtente("/com/example/theknife/ClientTK/Common/popUpProf.fxml");
    }

    /**
     * Visualizza i dettagli dell'utente nella griglia
     * e imposta i pulsanti per la modifica e l'eliminazione dell'account.
     *
     * @param filePopUpFXML percorso al file FXML del popup di modifica
     */
    public void printDettaglioUtente(String filePopUpFXML) {
        try {
            grid.getChildren().clear();
            grid.getColumnConstraints().clear();

            Utente utente = riepilogoUtente();
            if (utente == null) {
                return;
            }
            welcomeLabel.setText("IL TUO PROFILO " + utente.getUsername().toUpperCase());

            // Carico le icone una sola volta
            Image modificaImg = new Image(getClass().getResource("/com/example/theknife/icone/modifica.png").toExternalForm());
            Image cestinoImg = new Image(getClass().getResource("/com/example/theknife/icone/cestino.png").toExternalForm());

            Label nomeLabel = creaLabel("Nome: ");
            Label nome = creaLabel(utente.getNome());
            Button modifyname = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 1;
                openPopupProf("Cambia nome", filePopUpFXML);
            });

            Label cognomeLabel = creaLabel("Cognome: ");
            Label cognome = creaLabel(utente.getCognome());
            Button modifycognome = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 2;
                openPopupProf("Cambia cognome", filePopUpFXML);
            });

            Label emailLabel = creaLabel("Email: ");
            Label email = creaLabel(utente.getEmail());
            Button modifyemail = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 3;
                openPopupProf("Cambia email", filePopUpFXML);
            });

            Label usernameLabel = creaLabel("Username: ");
            Label username = creaLabel(utente.getUsername());
            Button modifyusername = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 4;
                openPopupProf("Cambia username", filePopUpFXML);
            });

            Label passwordLabel = creaLabel("Password: ");
            Label password = creaLabel("Password nascosta...");
            Button modifypassword = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 5;
                openPopupProf("Cambia password", filePopUpFXML);
            });

            Label indirizzoLabel = creaLabel("Indirizzo: ");
            Label indirizzo = creaLabel(formattaIndirizzo(utente));
            Button modifindirizzo = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 6;
                openPopupProf("Cambia indirizzo", filePopUpFXML);
            });

            Label localitaLabel = creaLabel("Località: ");
            Label localita = creaLabel(formattaLocalita(utente));
            Button modiflocalita = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 9;
                openPopupProf("Cambia località", filePopUpFXML);
            });

            Label dataLabel = creaLabel("Data di nascita: ");
            Label data = creaLabel(utente.getDataNascita() != null ? utente.getDataNascita().toString() : "");
            Button modifodata = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 7;
                openPopupProf("Cambia data di nascita", filePopUpFXML);
            });

            Label telefonoLabel = creaLabel("Telefono: ");
            Label telefono = creaLabel(utente.getTelefono());
            Button modiftelefono = creaBottoneIcona(modificaImg, e -> {
                SessionManager.idScelta = 8;
                openPopupProf("Cambia telefono", filePopUpFXML);
            });

            Label ruoloLabel = creaLabel("Ruolo: ");
            Label ruoloVal = creaLabel(utente.getRuolo());

            Label eliminaLabel = creaLabel("Elimina account: ");
            Button eliminaAccountBtn = creaBottoneIcona(cestinoImg, e -> handleEliminaAccount(e, utente));

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setPercentWidth(20);
            ColumnConstraints col2 = new ColumnConstraints();
            col2.setPercentWidth(60);
            ColumnConstraints col3 = new ColumnConstraints();
            col3.setPercentWidth(20);
            grid.getColumnConstraints().addAll(col1, col2, col3);

            grid.setPrefWidth(Double.MAX_VALUE);
            grid.setMaxWidth(Double.MAX_VALUE);
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(15));
            if (!grid.getStyleClass().contains("list-rist")) {
                grid.getStyleClass().add("list-rist");
            }

            GridPane.setFillWidth(nome, true);
            GridPane.setFillWidth(cognome, true);
            GridPane.setFillWidth(email, true);
            GridPane.setFillWidth(username, true);
            GridPane.setFillWidth(password, true);
            GridPane.setFillWidth(indirizzo, true);
            GridPane.setFillWidth(localita, true);
            GridPane.setFillWidth(data, true);
            GridPane.setFillWidth(telefono, true);
            GridPane.setFillWidth(ruoloVal, true);

            grid.add(nomeLabel, 0, 0);      grid.add(nome, 1, 0);      grid.add(modifyname, 2, 0);
            grid.add(cognomeLabel, 0, 1);   grid.add(cognome, 1, 1);   grid.add(modifycognome, 2, 1);
            grid.add(emailLabel, 0, 2);     grid.add(email, 1, 2);     grid.add(modifyemail, 2, 2);
            grid.add(usernameLabel, 0, 3);  grid.add(username, 1, 3);  grid.add(modifyusername, 2, 3);
            grid.add(passwordLabel, 0, 4);  grid.add(password, 1, 4);  grid.add(modifypassword, 2, 4);
            grid.add(indirizzoLabel, 0, 5); grid.add(indirizzo, 1, 5); grid.add(modifindirizzo, 2, 5);
            grid.add(localitaLabel, 0, 6);  grid.add(localita, 1, 6);  grid.add(modiflocalita, 2, 6);
            grid.add(dataLabel, 0, 7);      grid.add(data, 1, 7);      grid.add(modifodata, 2, 7);
            grid.add(telefonoLabel, 0, 8);  grid.add(telefono, 1, 8);  grid.add(modiftelefono, 2, 8);
            grid.add(ruoloLabel, 0, 9);     grid.add(ruoloVal, 1, 9);
            grid.add(eliminaLabel, 0, 10);                             grid.add(eliminaAccountBtn, 2, 10);

        } catch (Exception e) {
            e.printStackTrace();
            handleInput("Errore", "Impossibile caricare i dati del profilo: " + e.getMessage());
        }
    }

    /**
     * Chiede conferma all'utente ed elimina definitivamente il suo account,
     * effettuando il logout e tornando alla schermata iniziale.
     *
     * @param event evento generato dal click sul pulsante di eliminazione
     * @param utente utente da eliminare
     */
    private void handleEliminaAccount(ActionEvent event, Utente utente) {
        if (InputValidator.confermaAzione(
                "Conferma eliminazione",
                "Sei sicuro di voler eliminare definitivamente il tuo account?",
                "L'operazione non può essere annullata.")) {
            try {
                RMIClient.getAuthService().deleteUtente(utente);
                SessionManager.getInstance().logout();
                goTo(event, "/com/example/theknife/ClientTK/Common/startPage.fxml");
            } catch (Exception ex) {
                ex.printStackTrace();
                handleInput("Errore", "Impossibile eliminare l'account: " + ex.getMessage());
            }
        }
    }

    /**
     * Crea una {@link Label} con lo stile standard della schermata profilo.
     *
     * @param testo contenuto testuale da visualizzare
     * @return etichetta configurata
     */
    private Label creaLabel(String testo) {
        Label label = new Label(testo != null ? testo : "");
        label.getStyleClass().add("textNormal");
        return label;
    }

    /**
     * Crea un pulsante con icona associato a un'azione specifica (modifica campo o eliminazione account).
     *
     * @param img icona da visualizzare nel pulsante
     * @param handler azione da eseguire al click
     * @return pulsante configurato
     */
    private Button creaBottoneIcona(Image img, EventHandler<ActionEvent> handler) {
        Button btn = new Button();
        btn.getStyleClass().add("accent-button");
        ImageView iconView = new ImageView(img);
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);
        btn.setGraphic(iconView);
        btn.setOnAction(handler);
        return btn;
    }

    /**
     * Formatta via, numero civico e CAP dell'utente in un'unica stringa.
     *
     * @param u utente di riferimento
     * @return indirizzo formattato
     */
    private String formattaIndirizzo(Utente u) {
        String via = u.getIndirizzo() != null ? u.getIndirizzo() : "";
        String civico = (u.getnCivico() != null && !u.getnCivico().isBlank()) ? " " + u.getnCivico() : "";
        String cap = (u.getCap() != null && !u.getCap().isBlank()) ? ", " + u.getCap() : "";
        return (via + civico + cap).trim();
    }

    /**
     * Formatta città e stato dell'utente nel formato "Città, Stato".
     *
     * @param u utente di riferimento
     * @return località formattata
     */
    private String formattaLocalita(Utente u) {
        String citta = u.getCitta() != null ? u.getCitta().trim() : "";
        String stato = u.getStato() != null ? u.getStato().trim() : "";
        if (!citta.isEmpty() && !stato.isEmpty()) {
            return citta + ", " + stato;
        }
        return !citta.isEmpty() ? citta : stato;
    }

    /**
     * Apre la finestra popup per modificare il campo profilo selezionato.
     *
     * @param title titolo della finestra popup
     * @param filePopUpFXML percorso al file FXML del popup
     */
    public void openPopupProf(String title, String filePopUpFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(filePopUpFXML));
            Parent root = loader.load();
            Stage popupStage = new Stage();

            PopUpProfController controller = loader.getController();
            controller.setMainController(this);

            popupStage.setTitle(title);
            popupStage.initModality(Modality.APPLICATION_MODAL);
            int height = (SessionManager.idScelta == 5) ? 280 : 230; //Se trova 5 disegna la finestra più grande
            popupStage.setScene(new Scene(root, 500, height));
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
     * Imposta il riferimento al controller principale del profilo.
     *
     * @param controller controller principale da associare
     */
    public void setMainController(ProfilePageRistController controller) {
        this.mainController = controller;
    }

    /**
     * Recupera i dati aggiornati dell'utente dal server RMI e sincronizza la sessione locale.
     *
     * @return oggetto {@link Utente} aggiornato
     * @throws RemoteException in caso di errore di comunicazione con il server
     * @throws RiepilogoUtenteException se l'utente non risulta presente sul server
     */
    public Utente riepilogoUtente() throws RemoteException, RiepilogoUtenteException {
        Utente utente = RMIClient.getUtenteService().riepilogoUtente(session.getUserId());
        if (utente != null) {
            session.setUtenteLoggato(utente);
        }
        return utente;
    }

    /**
     * Naviga alla schermata di inserimento di un nuovo ristorante.
     *
     * @param event evento generato dal click
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    public void onAddRistClick(ActionEvent event) throws IOException {
        super.onAddRistClick(event);
    }

    /**
     * Naviga alla schermata dei ristoranti gestiti dal ristoratore.
     *
     * @param event evento generato dal click su Miei Ristoranti
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    protected void onRistorantiClick(ActionEvent event) throws IOException {
        super.onRistorantiClick(event);
    }

    /**
     * Torna alla dashboard del ristoratore.
     *
     * @param event evento generato dal click su Indietro
     * @throws IOException se la schermata non può essere caricata
     */
    @FXML
    protected void goBack(ActionEvent event) throws IOException {
        super.goBack(event);
    }
}