package com.example.theknife.ClientTK.Ristoratore;

import com.example.theknife.ClientTK.InputValidator;
import com.example.theknife.ClientTK.RMIClient;
import com.example.theknife.ClientTK.SessionManager;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.common.interfaces.RistoratoreInterface;
import com.example.theknife.common.model.Ristorante;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller della finestra pop-up utilizzata dai ristoratori per modificare
 * dinamicamente i dati del proprio ristorante (es. nome, indirizzo, cucina, ecc.).
 *
 * <p>Questa classe estende {@link DettaglioRistController} per mantenere
 * continuità con la gestione dettagliata del ristorante. Le modifiche vengono
 * salvate sul database tramite RMI e la schermata principale viene aggiornata
 * alla chiusura del pop-up.</p>
 */
public class PopUpRistController extends DettaglioRistController {

    protected RistoratoreInterface ristoService = RMIClient.getRistoratoreService();

    private Ristorante ristSelezionato = SessionManager.getInstance().getRistoranteSelezionato();

    /** Etichetta di testo che guida l'utente sul tipo di modifica corrente */
    @FXML
    private Label label1;

    /** Pulsante di conferma per applicare la modifica selezionata */
    @FXML
    private Button okButton;

    /** Campo di input generico per l'inserimento del nuovo valore */
    @FXML
    private TextField txt1;

    /** Area di testo multi-riga usata per la modifica della descrizione */
    @FXML
    private TextArea txtArea;

    /** ComboBox per la selezione del nuovo tipo di cucina */
    @FXML
    private ComboBox<String> comboCucina;

    /** Riferimento al controller principale per aggiornare la schermata chiamante */
    protected DettaglioRistController mainController;

    /**
     * Chiude la finestra pop-up e aggiorna la schermata principale, se disponibile.
     *
     * @param event evento generato dal clic su un pulsante
     * @throws IOException se si verifica un errore nella chiusura o aggiornamento
     */
    public void handleClose(ActionEvent event) throws IOException {
        // Chiude la finestra corrente
        SessionManager.idScelta = 0;

        if (mainController != null) {
            mainController.initialize(); //aggiorna la lista ristoranti nel padre
        }

        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        //super.goTo(event, "dettaglioRist.fxml");
        stage.close();
        //Al massimo posso aggiornare la pagina rifacendo di nuovo goTo per leggere il dato nuovo
    }

    /**
     * Chiude la finestra pop-up senza applicare alcuna modifica.
     *
     * @param event evento generato dal clic sul pulsante Annulla
     * @throws IOException se si verifica un errore nella chiusura
     */
    public void handleCloseAnnulla(ActionEvent event) throws IOException {
        // Chiude la finestra corrente
        SessionManager.idScelta = 0;
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        //super.goTo(event, "dettaglioRist.fxml");
        stage.close();
        //Al massimo posso aggiornare la pagina rifacendo di nuovo goTo per leggere il dato nuovo
    }

    /**
     * Metodo di inizializzazione del pop-up.
     * <p>In base al valore di {@code SessionManager.idScelta}, viene mostrato
     * un campo di input testuale o un menu a tendina per permettere all’utente
     * di modificare un attributo specifico del ristorante.</p>
     */
    @Override
    public void initialize() {
        switch (SessionManager.idScelta) {
            case 1:
                label1.setText("Cambia nome:");
                txt1.setPromptText("Inserisci il nuovo nome");
                if (ristSelezionato != null && ristSelezionato.getNome() != null) {
                    txt1.setText(ristSelezionato.getNome());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getNome();
                    try {
                        String newNome = txt1.getText().trim();
                        InputValidator.validaNomeRist(newNome);
                        ristSelezionato.setNome(newNome);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setNome(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setNome(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare il nome sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 2:
                label1.setText("Cambia indirizzo:");
                txt1.setPromptText("Via Civico, CAP");
                if (ristSelezionato != null) {
                    String via = ristSelezionato.getIndirizzo() != null ? ristSelezionato.getIndirizzo().trim() : "";
                    String civico = (ristSelezionato.getnCivico() != null && !ristSelezionato.getnCivico().isBlank()) ? " " + ristSelezionato.getnCivico().trim() : "";
                    String cap = (ristSelezionato.getCap() != null && !ristSelezionato.getCap().isBlank()) ? ", " + ristSelezionato.getCap().trim() : "";
                    String indirizzoAttuale = (via + civico + cap).trim();
                    if (!indirizzoAttuale.isEmpty()) {
                        txt1.setText(indirizzoAttuale);
                    }
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchiaVia = ristSelezionato.getIndirizzo();
                    String vecchioCivico = ristSelezionato.getnCivico();
                    String vecchioCap = ristSelezionato.getCap();
                    double vecchiaLat = ristSelezionato.getLatitudine();
                    double vecchiaLon = ristSelezionato.getLongitudine();
                    try {
                        String newAdress = txt1.getText().trim();
                        InputValidator.validaIndirizzo(newAdress);

                        // Estrazione Via, Civico e CAP (es. "Via Roma 10, 21100" o "Via Roma 10")
                        String[] sezioni = newAdress.split(",");
                        String viaECivico = sezioni[0].trim();
                        String via = viaECivico;
                        String civico = "";
                        Matcher m = Pattern.compile("^(.*?)\\s+(\\d+[a-zA-Z0-9/\\-]*)$").matcher(viaECivico);
                        if (m.matches()) {
                            via = m.group(1).trim();
                            civico = m.group(2).trim();
                            if (civico.length() > 10) civico = civico.substring(0, 10);
                        }
                        String cap = vecchioCap;
                        if (sezioni.length > 1) {
                            Matcher capMatcher = Pattern.compile("(\\d{5})").matcher(sezioni[1]);
                            if (capMatcher.find()) {
                                cap = capMatcher.group(1);
                            } else {
                                String trimmed = sezioni[1].trim();
                                cap = trimmed.length() <= 5 ? trimmed : trimmed.substring(0, 5);
                            }
                        }

                        ristSelezionato.setIndirizzo(via);
                        ristSelezionato.setnCivico(civico);
                        ristSelezionato.setCap(cap);
                        ristSelezionato.setLatitudine(0.0);
                        ristSelezionato.setLongitudine(0.0);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setIndirizzo(vecchiaVia);
                        ristSelezionato.setnCivico(vecchioCivico);
                        ristSelezionato.setCap(vecchioCap);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setIndirizzo(vecchiaVia);
                        ristSelezionato.setnCivico(vecchioCivico);
                        ristSelezionato.setCap(vecchioCap);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare l'indirizzo sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 3:
                label1.setText("Cambia Città:");
                txt1.setPromptText("Inserisci la nuova città");
                if (ristSelezionato != null && ristSelezionato.getCitta() != null) {
                    txt1.setText(ristSelezionato.getCitta());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getCitta();
                    double vecchiaLat = ristSelezionato.getLatitudine();
                    double vecchiaLon = ristSelezionato.getLongitudine();
                    try {
                        String newCity = txt1.getText().trim();
                        if (newCity.isEmpty() || newCity.length() > 50) {
                            InputValidator.handleInput("Errore", "Inserisci una città valida (max 50 caratteri).");
                            return;
                        }
                        ristSelezionato.setCitta(newCity);
                        ristSelezionato.setLatitudine(0.0);
                        ristSelezionato.setLongitudine(0.0);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setCitta(vecchioValore);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setCitta(vecchioValore);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare la città sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                break;

            case 4:
                label1.setText("Cambia Cucina:");
                txt1.setPromptText("Inserisci il nuovo tipo di cucina");
                txt1.setVisible(false);
                txt1.setManaged(false);
                comboCucina.setVisible(true);
                comboCucina.setManaged(true);
                comboCucina.setPromptText("Tipo di cucina");
                comboCucina.setItems(FXCollections.observableArrayList(
                        "Mediterranea", "Italiana", "Giapponese",
                        "Francese", "Cinese", "Messicana", "Indiana", "Pizzeria", "Di pesce", "Trattoria", "Di carne"));
                if (ristSelezionato != null && ristSelezionato.getTipoCucina() != null) {
                    comboCucina.setValue(ristSelezionato.getTipoCucina());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getTipoCucina();
                    try {
                        String newCuisine = comboCucina.getValue();
                        InputValidator.validaCucina(newCuisine);
                        ristSelezionato.setTipoCucina(newCuisine);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setTipoCucina(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setTipoCucina(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare il tipo di cucina sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 5:
                label1.setText("Cambia Telefono:");
                txt1.setPromptText("+39 0123456789");
                if (ristSelezionato != null && ristSelezionato.getTelefono() != null) {
                    txt1.setText(ristSelezionato.getTelefono());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getTelefono();
                    try {
                        String newTel = txt1.getText().trim().replaceAll("[\\s-]", "");
                        InputValidator.validaTelefono(newTel);
                        ristSelezionato.setTelefono(newTel);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setTelefono(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setTelefono(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare il telefono sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 6:
                label1.setText("Cambia Email:");
                txt1.setPromptText("Inserisci la nuova mail");
                if (ristSelezionato != null && ristSelezionato.getEmail() != null) {
                    txt1.setText(ristSelezionato.getEmail());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getEmail();
                    try {
                        String newMail = txt1.getText().trim();
                        InputValidator.validaEmail(newMail);
                        ristSelezionato.setEmail(newMail);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setEmail(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setEmail(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare l'email (potrebbe essere già in uso).");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 7:
                label1.setText("Cambia URL:");
                txt1.setPromptText("Inserisci il nuovo URL");
                if (ristSelezionato != null && ristSelezionato.getWebsiteUrl() != null) {
                    txt1.setText(ristSelezionato.getWebsiteUrl());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getWebsiteUrl();
                    try {
                        String newUrl = txt1.getText().trim();
                        InputValidator.validaUrl(newUrl);
                        ristSelezionato.setWebsiteUrl(newUrl);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setWebsiteUrl(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setWebsiteUrl(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare l'URL sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 8:
                label1.setText("Cambia Descrizione:");
                txt1.setVisible(false);
                txt1.setManaged(false);
                txtArea.setVisible(true);
                txtArea.setManaged(true);
                txtArea.setPromptText("Inserisci la nuova descrizione");
                okButton.setDefaultButton(false);
                if (ristSelezionato != null && ristSelezionato.getDescrizione() != null) {
                    txtArea.setText(ristSelezionato.getDescrizione());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getDescrizione();
                    try {
                        String newDesc = txtArea.getText() != null ? txtArea.getText().trim() : "";
                        InputValidator.validaDescrizione(newDesc);
                        ristSelezionato.setDescrizione(newDesc);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setDescrizione(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setDescrizione(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare la descrizione sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 9:
                label1.setText("Cambia Prezzo:");
                txt1.setPromptText("€/€€/€€€/€€€€");
                if (ristSelezionato != null && ristSelezionato.getFasciaPrezzi() != null) {
                    txt1.setText(ristSelezionato.getFasciaPrezzi());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getFasciaPrezzi();
                    try {
                        String newPrice = txt1.getText().trim();
                        InputValidator.validaPrezzo(newPrice);
                        ristSelezionato.setFasciaPrezzi(newPrice);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setFasciaPrezzi(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setFasciaPrezzi(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare il prezzo sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 10:
                label1.setText("Cambia Stelle:");
                txt1.setPromptText("Inserisci il numero di stelle (1-5)");
                if (ristSelezionato != null && ristSelezionato.getNumeroStelle() != null) {
                    txt1.setText(String.valueOf(ristSelezionato.getNumeroStelle()));
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    Integer vecchioValore = ristSelezionato.getNumeroStelle();
                    try {
                        String newStelle = txt1.getText().trim();
                        InputValidator.validaStelle(newStelle);
                        ristSelezionato.setNumeroStelle(Integer.parseInt(newStelle));
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setNumeroStelle(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setNumeroStelle(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare le stelle sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 11:
                label1.setText("Cambia Servizi:");
                txt1.setPromptText("Cambia i tuoi servizi");
                if (ristSelezionato != null && ristSelezionato.getServizi() != null) {
                    txt1.setText(ristSelezionato.getServizi());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getServizi();
                    try {
                        String newServ = txt1.getText().trim();
                        InputValidator.validaServizio(newServ);
                        ristSelezionato.setServizi(newServ);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setServizi(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setServizi(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare i servizi sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;

            case 12:
                label1.setText("Cambia Stato:");
                txt1.setPromptText("Inserisci lo stato (es. Italia)");
                if (ristSelezionato != null && ristSelezionato.getStato() != null) {
                    txt1.setText(ristSelezionato.getStato());
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    String vecchioValore = ristSelezionato.getStato();
                    double vecchiaLat = ristSelezionato.getLatitudine();
                    double vecchiaLon = ristSelezionato.getLongitudine();
                    try {
                        String newStato = txt1.getText().trim();
                        if (newStato.isEmpty() || newStato.length() > 50) {
                            InputValidator.handleInput("Errore", "Inserisci uno stato valido (max 50 caratteri).");
                            return;
                        }
                        ristSelezionato.setStato(newStato);
                        ristSelezionato.setLatitudine(0.0);
                        ristSelezionato.setLongitudine(0.0);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        ristSelezionato.setStato(vecchioValore);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setStato(vecchioValore);
                        ristSelezionato.setLatitudine(vecchiaLat);
                        ristSelezionato.setLongitudine(vecchiaLon);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare lo stato sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                break;

            case 13:
                label1.setText("Cambia Numero Posti:");
                txt1.setPromptText("Inserisci il numero di posti (es. 50)");
                if (ristSelezionato != null) {
                    txt1.setText(String.valueOf(ristSelezionato.getNumPosti()));
                }
                okButton.setOnAction(e -> {
                    if (ristSelezionato == null) {
                        InputValidator.handleInput("Errore", "Nessun ristorante selezionato.");
                        return;
                    }
                    int vecchioValore = ristSelezionato.getNumPosti();
                    try {
                        String newPosti = txt1.getText().trim();
                        int posti = Integer.parseInt(newPosti);
                        if (posti <= 0) {
                            InputValidator.handleInput("Errore", "Il numero di posti deve essere maggiore di 0.");
                            return;
                        }
                        ristSelezionato.setNumPosti(posti);
                        ristoService.modificaRistorante(ristSelezionato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (NumberFormatException ex) {
                        InputValidator.handleInput("Errore", "Inserisci un numero intero valido.");
                    } catch (ModificaException ex) {
                        ristSelezionato.setNumPosti(vecchioValore);
                        InputValidator.handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        ristSelezionato.setNumPosti(vecchioValore);
                        ex.printStackTrace();
                        InputValidator.handleInput("Errore di connessione", "Impossibile aggiornare il numero di posti sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                break;

            default:
                break;
        }
    }

    /**
     * Imposta il controller principale che ha aperto il pop-up, utile per aggiornare la schermata dopo la modifica.
     *
     * @param controller controller principale del dettaglio ristorante
     */
    public void setMainController(DettaglioRistController controller) {
        this.mainController = controller;
    }
}