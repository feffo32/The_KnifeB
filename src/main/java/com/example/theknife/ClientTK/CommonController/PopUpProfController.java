/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Ristoratore.ProfilePageRistController;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Exceptions.VecchiaPasswordException;
import com.example.theknife.Common.interfaces.UtenteInterface;
import com.example.theknife.Common.model.Utente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.time.LocalDate;

import static com.example.theknife.ClientTK.Servizi.InputValidator.handleInput;

/**
 * Controller per il popup di modifica dei dati del profilo utente (condiviso tra Cliente e Ristoratore).
 * Adatta dinamicamente i campi mostrati in base a {@link SessionManager#idScelta}, supportando
 * la modifica di nome, cognome, email, username, password, indirizzo, data di nascita, telefono e località.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PopUpProfController {
    /** Servizio per l'aggiornamento e la verifica dei dati utente. */
    protected UtenteInterface utenteService = RMIClient.getUtenteService();

    private Utente uteLoggato = SessionManager.getInstance().getUtenteLoggato();

    /** Etichetta per indicare quale informazione viene modificata. */
    @FXML
    private Label label1;

    /** Bottone per confermare la modifica. */
    @FXML
    private Button okButton;

    /** Campo di testo principale per l'inserimento della nuova informazione. */
    @FXML
    private TextField txt1;

    /** Secondo campo di testo usato per l'inserimento della nuova password. */
    @FXML
    private TextField txt2;

    /** Componente per la selezione della data di nascita. */
    @FXML
    private DatePicker date1;

    /** Username corrente dell'utente recuperato dalla sessione. */
    public String username = SessionManager.getInstance().getUsername();
    //SERVE PER AGGIORNARE LA PAGINA DI STAMPA DOPO MODIFICA DEL POP UP
    /** Controller principale associato alla pagina del profilo per aggiornare la UI dopo la modifica. */
    private ProfilePageRistController mainController;

    /**
     * Inizializza il popup adattando dinamicamente in base a cosa vuoi modificare dei parametri del profilo utente:
     * etichette, campi e validazioni al campo del profilo selezionato da modificare, precompilando il valore corrente.
     */
    public void initialize() {
        switch (SessionManager.idScelta) {
            case 1:
                label1.setText("Cambia nome:");
                txt1.setPromptText("Inserisci il nuovo nome");
                if (uteLoggato != null && uteLoggato.getNome() != null) {
                    txt1.setText(uteLoggato.getNome());
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchioValore = uteLoggato.getNome();
                    try {
                        String newNome = txt1.getText().trim();
                        InputValidator.validaNomeUte(newNome);
                        uteLoggato.setNome(newNome);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setNome(vecchioValore);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setNome(vecchioValore);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare il nome sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 2:
                label1.setText("Cambia cognome:");
                txt1.setPromptText("Inserisci il cognome");
                if (uteLoggato != null && uteLoggato.getCognome() != null) {
                    txt1.setText(uteLoggato.getCognome());
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchioValore = uteLoggato.getCognome();
                    try {
                        String newCognome = txt1.getText().trim();
                        InputValidator.validaCogno(newCognome);
                        uteLoggato.setCognome(newCognome);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setCognome(vecchioValore);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setCognome(vecchioValore);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare il cognome sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 3:
                label1.setText("Cambia email:");
                txt1.setPromptText("Inserisci l'email");
                if (uteLoggato != null && uteLoggato.getEmail() != null) {
                    txt1.setText(uteLoggato.getEmail());
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchioValore = uteLoggato.getEmail();
                    try {
                        String newEmail = txt1.getText().trim();
                        InputValidator.validaEmail(newEmail);
                        uteLoggato.setEmail(newEmail);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setEmail(vecchioValore);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setEmail(vecchioValore);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare l'email (potrebbe essere già in uso).");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 4:
                label1.setText("Cambia username:");
                txt1.setPromptText("Inserisci l'username");
                if (uteLoggato != null && uteLoggato.getUsername() != null) {
                    txt1.setText(uteLoggato.getUsername());
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchioValore = uteLoggato.getUsername();
                    try {
                        String newUser = txt1.getText().trim();
                        InputValidator.validaUsername(newUser);
                        uteLoggato.setUsername(newUser);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setUsername(vecchioValore);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setUsername(vecchioValore);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare lo username (potrebbe essere già in uso).");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 5:
                label1.setText("Cambia password:");
                txt1.setPromptText("Ins vecchia password");
                txt2.setPromptText("Ins nuova password");
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                okButton.setOnAction(e -> {
                    String vecchiaPassHash = uteLoggato.getPassword();
                    try {
                        String oldPass = txt1.getText();
                        boolean ris = utenteService.verificaPassword(uteLoggato.getUsername(), oldPass);
                        if (!ris) {
                            handleInput("Errore", "Vecchia password errata");
                            throw new VecchiaPasswordException("Vecchia password errata");
                        }
                        String newPass = txt2.getText().trim();
                        InputValidator.validaPassword(newPass);
                        uteLoggato.setPassword(LoginPageController.generaHash(newPass));
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setPassword(vecchiaPassHash);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setPassword(vecchiaPassHash);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare la password sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator o VecchiaPasswordException
                    }
                });
                break;
            case 6:
                label1.setText("Cambia indirizzo:");
                txt1.setPromptText("Via/Piazza Civico, CAP");
                if (uteLoggato != null) {
                    String via = uteLoggato.getIndirizzo() != null ? uteLoggato.getIndirizzo().trim() : "";
                    String civico = (uteLoggato.getnCivico() != null && !uteLoggato.getnCivico().isBlank()) ? " " + uteLoggato.getnCivico().trim() : "";
                    String cap = uteLoggato.getCap() != null ? uteLoggato.getCap().trim() : "";
                    String viaECivico = (via + civico).trim();
                    if (!viaECivico.isEmpty() || !cap.isEmpty()) {
                        txt1.setText(viaECivico + ", " + cap);
                    }
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchiaVia = uteLoggato.getIndirizzo();
                    String vecchioCivico = uteLoggato.getnCivico();
                    String vecchioCap = uteLoggato.getCap();
                    try {
                        String newAdd = txt1.getText().trim();
                        InputValidator.validaIndirizzo(newAdd);
                        String[] parti;
                        try {
                            parti = LoginPageController.parseIndirizzo(newAdd);
                        } catch (IllegalArgumentException ex) {
                            handleInput("Formato indirizzo non valido", ex.getMessage());
                            return;
                        }
                        uteLoggato.setIndirizzo(parti[0]);
                        uteLoggato.setnCivico(parti[1]);
                        uteLoggato.setCap(parti[2]);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setIndirizzo(vecchiaVia);
                        uteLoggato.setnCivico(vecchioCivico);
                        uteLoggato.setCap(vecchioCap);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setIndirizzo(vecchiaVia);
                        uteLoggato.setnCivico(vecchioCivico);
                        uteLoggato.setCap(vecchioCap);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare l'indirizzo sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 7:
                label1.setText("Cambia data di nascita:");
                date1.setPromptText("dd/mm/aaaa");
                if (uteLoggato != null && uteLoggato.getDataNascita() != null) {
                    date1.setValue(uteLoggato.getDataNascita());
                }
                txt1.setVisible(false);//nascondo la casella di testo
                txt1.setManaged(false);//tolgo lo spazio occupato dalla casella di testo
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password

                // Impostiamo il date picker con età minima di 14 anni e massima di 110 anni
                date1.setShowWeekNumbers(false);
                LocalDate oggi = LocalDate.now();
                LocalDate dataMax = oggi.minusYears(14);
                LocalDate dataMin = oggi.minusYears(110);

                date1.setDayCellFactory(picker -> new DateCell() {
                    @Override
                    public void updateItem(LocalDate date, boolean empty) {
                        super.updateItem(date, empty);
                        if (empty || date == null || date.isAfter(dataMax) || date.isBefore(dataMin)) {
                            setDisable(true);
                            setVisible(false); // nasconde del tutto le date non selezionabili
                        } else {
                            setDisable(false);
                            setVisible(true);
                        }
                    }
                });

                // All'apertura del popup, se nessuna data è ancora stata scelta,
                // posiziona il calendario direttamente su dataMax
                date1.setOnShowing(e -> {
                    if (date1.getValue() == null) {
                        date1.setValue(dataMax);
                    }
                });

                okButton.setOnAction(e -> {
                    LocalDate vecchiaData = uteLoggato.getDataNascita();
                    try {
                        LocalDate newDate = date1.getValue();
                        if (newDate == null) {
                            handleInput("Errore", "Seleziona una data di nascita valida.");
                            return;
                        }
                        if (newDate.isAfter(dataMax)) {
                            handleInput("Errore", "Devi avere almeno 14 anni.");
                            return;
                        }
                        if (newDate.isBefore(dataMin)) {
                            handleInput("Errore", "La data di nascita non può indicare un'età superiore a 110 anni.");
                            return;
                        }
                        uteLoggato.setDataNascita(newDate);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setDataNascita(vecchiaData);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setDataNascita(vecchiaData);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare la data di nascita sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                break;
            case 8:
                label1.setText("Cambia telefono:");
                txt1.setPromptText("+39 0123456789");
                if (uteLoggato != null && uteLoggato.getTelefono() != null) {
                    txt1.setText(uteLoggato.getTelefono());
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchioValore = uteLoggato.getTelefono();
                    try {
                        String newTel = txt1.getText().trim().replaceAll("[\\s-]", "");
                        InputValidator.validaTelefono(newTel);
                        uteLoggato.setTelefono(newTel);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setTelefono(vecchioValore);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setTelefono(vecchioValore);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare il telefono sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
            case 9:
                label1.setText("Cambia località:");
                txt1.setPromptText("Città, Stato (es. Varese, Italia)");
                if (uteLoggato != null) {
                    String citta = uteLoggato.getCitta() != null ? uteLoggato.getCitta().trim() : "";
                    String stato = uteLoggato.getStato() != null ? uteLoggato.getStato().trim() : "";
                    if (!citta.isEmpty() && !stato.isEmpty()) {
                        txt1.setText(citta + ", " + stato);
                    } else if (!citta.isEmpty()) {
                        txt1.setText(citta);
                    } else if (!stato.isEmpty()) {
                        txt1.setText(stato);
                    }
                }
                date1.setVisible(false);//nascondo la casella della data
                date1.setManaged(false);//tolgo lo spazio occupato dalla casella della data
                txt2.setVisible(false);//nascondo la casella della conferma password
                txt2.setManaged(false);//tolgo lo spazio occupato dalla casella conferma password
                okButton.setOnAction(e -> {
                    String vecchiaCitta = uteLoggato.getCitta();
                    String vecchioStato = uteLoggato.getStato();
                    try {
                        String newLoc = txt1.getText().trim();
                        InputValidator.validaLuogo(newLoc);
                        String[] parti;
                        try {
                            parti = LoginPageController.parseLocalita(newLoc);
                        } catch (IllegalArgumentException ex) {
                            handleInput("Formato località non valido", ex.getMessage());
                            return;
                        }
                        uteLoggato.setCitta(parti[0]);
                        uteLoggato.setStato(parti[1]);
                        utenteService.modificaUte(uteLoggato);
                        handleClose(e);//chiudi finestra popUp
                    } catch (ModificaException ex) {
                        uteLoggato.setCitta(vecchiaCitta);
                        uteLoggato.setStato(vecchioStato);
                        handleInput("Errore modifica", ex.getMessage());
                    } catch (RemoteException ex) {
                        uteLoggato.setCitta(vecchiaCitta);
                        uteLoggato.setStato(vecchioStato);
                        ex.printStackTrace();
                        handleInput("Errore di connessione", "Impossibile aggiornare la località sul server.");
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    } catch (RuntimeException ignored) {
                        // Alert già mostrato da InputValidator
                    }
                });
                break;
        }
    }

    /**
     * Chiude il popup dopo il salvataggio e aggiorna la schermata del profilo chiamante.
     *
     * @param event evento di chiusura generato dal clic su OK
     * @throws IOException in caso di errore durante l'aggiornamento o la chiusura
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
     * Imposta il controller principale del profilo da aggiornare al termine della modifica.
     *
     * @param controller istanza di {@link ProfilePageRistController}
     */
    public void setMainController(ProfilePageRistController controller) {
        this.mainController = controller;
    }

    /**
     * Chiude il popup senza applicare modifiche.
     *
     * @param event evento di chiusura generato dal clic su Annulla
     * @throws IOException in caso di errore durante la chiusura
     */
    public void handleCloseAnnulla(ActionEvent event) throws IOException {
        // Chiude la finestra corrente
        SessionManager.idScelta = 0;
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
        //Al massimo posso aggiornare la pagina rifacendo di nuovo goTo per leggere il dato nuovo
    }
}