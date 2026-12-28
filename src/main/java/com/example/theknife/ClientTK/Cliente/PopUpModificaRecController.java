/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Cliente;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.CommonController.RecensioneRistSearchController;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Common.model.Recensione;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller per la finestra popup di modifica recensione lato Cliente.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PopUpModificaRecController extends RecensioneRistSearchController {

    /** Etichetta per il campo commento. */
    @FXML
    private Label commentoLabel;

    /** Bottone di conferma modifica. */
    @FXML
    private Button okButton;

    /** Campo di input per il nuovo commento. */
    @FXML
    private TextArea commentoField;

    /** Etichetta per il campo rating. */
    @FXML
    private Label ratingLabel;

    /** Campo di input per il nuovo rating. */
    @FXML
    private TextField ratingField;

    /** Riferimento al controller principale da aggiornare al termine della modifica. */
    private RecensioneRistSearchController mainController;

    /**
     * Inizializza il popup precompilando il commento e la valutazione correnti della recensione
     * selezionata e configurando l'invio delle modifiche.
     */
    @FXML
    @Override
    public void initialize() {
        commentoLabel.setText("Modifica commento:");
        commentoField.setPromptText("Inserisci il commento:");
        ratingLabel.setText("Modifica valutazione:");
        ratingField.setPromptText("Inserisci la valutazione (1-5):");

        Recensione rec = SessionManager.getInstance().getRecensioneSelezionata();
        if (rec != null) {
            if (rec.getTestoRecensione() != null) {
                commentoField.setText(rec.getTestoRecensione());
            }
            ratingField.setText(String.valueOf(rec.getValutazione()));
        }

        okButton.setOnAction(e -> {
            try {
                if (rec == null) {
                    handleInput("Errore", "Nessuna recensione selezionata.");
                    return;
                }

                String commento = commentoField.getText() != null ? commentoField.getText().trim() : "";
                InputValidator.validaCommento(commento);
                String rating = ratingField.getText() != null ? ratingField.getText().trim() : "";
                InputValidator.validaRating(rating);
                int valutazione = Integer.parseInt(rating);

                RMIClient.getClienteService().modificaRecensione(rec, commento, valutazione);
                handleClose(e);
            } catch (RuntimeException ignored) {
                // Alert già mostrato da InputValidator
            } catch (Exception ex) {
                ex.printStackTrace();
                handleInput("Errore", "Impossibile modificare la recensione: " + ex.getMessage());
            }
        });
    }

    /**
     * Chiude il popup dopo il salvataggio, pulisce la recensione selezionata in sessione
     * e aggiorna l'elenco delle recensioni nel controller chiamante.
     *
     * @param event evento generato dal clic sul pulsante di conferma
     */
    public void handleClose(ActionEvent event) {
        SessionManager.idScelta = 0;
        SessionManager.getInstance().setRecensioneSelezionata(null);

        if (mainController != null) {
            mainController.printListRec();
        }
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
    }

    /**
     * Imposta il controller principale delle recensioni da aggiornare al termine della modifica.
     *
     * @param controller controller della schermata recensioni
     */
    @Override
    public void setMainController(RecensioneRistSearchController controller) {
        this.mainController = controller;
    }

    /**
     * Chiude il popup senza salvare modifiche e pulisce la recensione selezionata in sessione.
     *
     * @param event evento generato dal clic sul pulsante annulla
     */
    public void handleCloseAnnulla(ActionEvent event) {
        SessionManager.idScelta = 0;
        SessionManager.getInstance().setRecensioneSelezionata(null);
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
    }
}