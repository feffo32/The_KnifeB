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
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.interfaces.RistoratoreInterface;
import com.example.theknife.Common.model.Recensione;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;

/**
 * Controller per il popup di inserimento o modifica della risposta del ristoratore
 * a una recensione di uno dei propri locali.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PopUpRispostaRecController extends RecensioniRistController {

    /** Servizio remoto per il salvataggio della risposta del ristoratore. */
    protected RistoratoreInterface ristoService = RMIClient.getRistoratoreService();

    /** Etichetta che mostra il prompt della risposta. */
    @FXML
    private Label label1;

    /** Bottone per confermare l’invio della risposta alla recensione. */
    @FXML
    private Button okButton;

    /** Bottone per annullare la risposta e chiudere la finestra. */
    @FXML
    private Button noButton;

    /** Campo di testo per inserire la risposta alla recensione. */
    @FXML
    private TextArea txt1;

    /** Riferimento al controller principale per aggiornare la UI dopo chiusura del popup. */
    private RecensioniRistController mainController;

    /**
     * Metodo inizializzatore del popup. Imposta il testo dell’etichetta e il prompt per il campo di testo,
     * e definisce l’azione associata al bottone OK (invio risposta).
     */
    @Override
    public void initialize() {
        label1.setText("Risposta:");
        txt1.setPromptText("Inserisci la risposta:");

        Recensione rec = SessionManager.getInstance().getRecensioneSelezionata();
        boolean avevaRisposta = rec != null
                && rec.getTestoRisposta() != null
                && !rec.getTestoRisposta().isBlank();
        if (avevaRisposta) {
            txt1.setText(rec.getTestoRisposta());
        }

        okButton.setOnAction(e -> {
            if (rec == null) {
                InputValidator.handleInput("Errore", "Nessuna recensione selezionata.");
                return;
            }

            String vecchiaRisposta = rec.getTestoRisposta();
            try {
                String risposta = txt1.getText() != null ? txt1.getText().trim() : "";
                InputValidator.validaCommento(risposta);

                rec.setTestoRisposta(risposta);
                if (avevaRisposta) {
                    ristoService.modificaRispostaRec(rec);
                } else {
                    ristoService.rispondiRecensione(rec);
                }
                handleClose(e);//chiudi finestra popUp
            } catch (InsertException | ModificaException ex) {
                rec.setTestoRisposta(vecchiaRisposta);
                InputValidator.handleInput("Errore risposta", ex.getMessage());
            } catch (RemoteException ex) {
                rec.setTestoRisposta(vecchiaRisposta);
                ex.printStackTrace();
                InputValidator.handleInput("Errore di connessione", "Impossibile salvare la risposta sul server.");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            } catch (RuntimeException ignored) {
                // Alert già mostrato da InputValidator
            }
        });
    }

    /**
     * Chiude la finestra del popup e aggiorna la schermata del controller principale (lista recensioni).
     *
     * @param event L'evento di chiusura (click su OK).
     * @throws IOException In caso di errore di input/output.
     */
    public void handleClose(ActionEvent event) throws IOException {
        // Chiude la finestra corrente
        SessionManager.idScelta = 0;
        SessionManager.getInstance().setRecensioneSelezionata(null);

        if (mainController != null) {
            mainController.initialize(); //aggiorna la lista recensioni nel padre
        }
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
        //Al massimo posso aggiornare la pagina rifacendo di nuovo goTo per leggere il dato nuovo
    }

    /**
     * Imposta il controller padre che ha aperto il popup, per permettere l’aggiornamento
     * della vista al momento della chiusura.
     *
     * @param controller Istanza del controller {@link RecensioniRistController}.
     */
    @Override
    public void setMainController(RecensioniRistController controller) {
        this.mainController = controller;
    }

    /**
     * Chiude la finestra del popup senza effettuare modifiche.
     *
     * @param event L'evento generato dal click su "No" o "Annulla".
     * @throws IOException In caso di errore di input/output.
     */
    public void handleCloseAnnulla(ActionEvent event) throws IOException {
        // Chiude la finestra corrente
        SessionManager.idScelta = 0;
        SessionManager.getInstance().setRecensioneSelezionata(null);
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        //super.goTo(event, "dettaglioRist.fxml");
        stage.close();
        //Al massimo posso aggiornare la pagina rifacendo di nuovo goTo per leggere il dato nuovo
    }
}