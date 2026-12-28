/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.CommonController;

import com.example.theknife.ClientTK.Servizi.InputValidator;
import com.example.theknife.ClientTK.Servizi.RMIClient;
import com.example.theknife.ClientTK.Servizi.SessionManager;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.interfaces.AuthInterface;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.mindrot.jbcrypt.BCrypt;
import com.example.theknife.Common.model.Utente;
import java.io.IOException;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Controller per la gestione dell'autenticazione e della registrazione degli utenti.
 * Estende {@link StartPageController} e si occupa di validazione input, cifratura delle password
 * con BCrypt, avvio della sessione e reindirizzamento alla dashboard del ruolo corrispondente.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class LoginPageController extends StartPageController {

    AuthInterface auth = RMIClient.getAuthService();

    //creo le variabili che mi servono per immagazzinare i dati che l'utente immette in input
    /**
     * Campo per l'username durante il login
     */
    @FXML
    private TextField usernameField;
    /**
     * Campo per l'username durante la registrazione
     */
    @FXML
    private TextField userRegister;
    /**
     * Campo per il nome
     */
    @FXML
    private TextField nomeField;
    /**
     * Campo per il cognome
     */
    @FXML
    private TextField cognomeField;
    /**
     * Gruppo di toggle per la scelta del ruolo (Cliente o Ristoratore)
     */
    @FXML
    private ToggleGroup ruoloToggleGroup;
    /**
     * Campo per il numero di telefono
     */
    @FXML
    private TextField numTel;
    /**
     * DatePicker per la data di nascita
     */
    @FXML
    private DatePicker dataNascita;
    /**
     * Campo per l'indirizzo
     */
    @FXML
    private TextField indirizzo;
    @FXML
    private TextField localita;
    /**
     * Campo per l'email
     */
    @FXML
    private TextField emailField;
    /**
     * RadioButton per selezionare il ruolo
     */
    @FXML
    private RadioButton ruolo;
    /**
     * Campo password registrazione (nascosta)
     */
    @FXML
    private PasswordField passRegister;
    /**
     * Campo password registrazione (visibile)
     */
    @FXML
    private TextField passRegisterVisible;
    /**
     * Checkbox per mostrare/nascondere password registrazione
     */
    @FXML
    private CheckBox showPasswordCheckBox;
    /**
     * Campo password login (nascosta)
     */
    @FXML
    private PasswordField passwordField;
    /**
     * Campo password login (visibile)
     */
    @FXML
    private TextField passwordFieldVisible;
    /**
     * Checkbox per mostrare/nascondere password login
     */
    @FXML
    private CheckBox showLoginPasswordCheckBox;

    /**
     * Inizializza la schermata configurando il toggle mostra/nascondi delle password,
     * i vincoli di età sul selettore data di nascita (14-110 anni) e il reset dei contatori di sessione.
     *
     * @throws IOException in caso di errore nel caricamento delle risorse grafiche
     */
    public void initialize() throws IOException {
        // Password registrazione a scomparsa
        SessionManager.counter = 0;
        SessionManager.counter1 = 0;
        SessionManager.counter2 = 0;

        passRegisterVisible.textProperty().bindBidirectional(passRegister.textProperty());
        //BOTTONE PREFETITI
        //CARICO LE IMMAGINI DI ICONA PER IL BOTTONE DEI PREFERITI

        Image occhioAperto = new Image(getClass().getResource("/com/example/theknife/icone/occhioAperto.png").toExternalForm());
        Image occhioChiuso = new Image(getClass().getResource("/com/example/theknife/icone/occhioChiuso.png").toExternalForm());

        ImageView iconView = new ImageView();//creo l'immagine visibile in nel bottone quando poi gli assegnerò le due immagini
        iconView.setFitWidth(24);
        iconView.setFitHeight(24);//setto il ridimensionamento
        iconView.setImage(occhioChiuso); // Stato iniziale
        showPasswordCheckBox.setGraphic(iconView);
        showPasswordCheckBox.selectedProperty().addListener((obs, oldVal, selected) -> {
            passRegister.setVisible(!selected);
            passRegister.setManaged(!selected);
            if (!selected) {
                iconView.setImage(occhioChiuso); //imposto inizialmente il bottone cuore pieno o vuoto in base a com'è prima della modifiche
                showPasswordCheckBox.setGraphic(iconView);
            } else {
                iconView.setImage(occhioAperto); //imposto inizialmente il bottone cuore pieno o vuoto in base a com'è prima della modifiche
                showPasswordCheckBox.setGraphic(iconView);
            }
            passRegisterVisible.setVisible(selected);
            passRegisterVisible.setManaged(selected);
        });

        // Password Login a scomparsa
        ImageView iconView2 = new ImageView();//creo l'immagine visibile in nel bottone quando poi gli assegnerò le due immagini
        iconView2.setFitWidth(24);
        iconView2.setFitHeight(24);//setto il ridimensionamento
        iconView2.setImage(occhioChiuso); // Stato iniziale
        showLoginPasswordCheckBox.setGraphic(iconView2);
        passwordFieldVisible.textProperty().bindBidirectional(passwordField.textProperty());
        showLoginPasswordCheckBox.selectedProperty().addListener((obs, oldVal, selected) -> {
            passwordField.setVisible(!selected);
            passwordField.setManaged(!selected);
            if (!selected) {
                iconView2.setImage(occhioChiuso); //imposto inizialmente il bottone cuore pieno o vuoto in base a com'è prima della modifiche
                showLoginPasswordCheckBox.setGraphic(iconView2);
            } else {
                iconView2.setImage(occhioAperto); //imposto inizialmente il bottone cuore pieno o vuoto in base a com'è prima della modifiche
                showLoginPasswordCheckBox.setGraphic(iconView2);
            }
            passwordFieldVisible.setVisible(selected);
            passwordFieldVisible.setManaged(selected);
        });

        // Impostiamo il date picker con possibilità di inserire una data massima di 110 anne e minima di 14
        dataNascita.setShowWeekNumbers(false);
        LocalDate oggi = LocalDate.now();
        LocalDate dataMax = oggi.minusYears(14);
        LocalDate dataMin = oggi.minusYears(110);

        dataNascita.setDayCellFactory(picker -> new DateCell() {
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
        // posiziona il calendario direttamente su dataMax (es. dicembre 2012 invece di dicembre 20016)
        dataNascita.setOnShowing(e -> {
            if (dataNascita.getValue() == null) {
                dataNascita.setValue(dataMax);
            }
        });
    }

    /**
     * Gestisce il processo di login.
     * Valida le credenziali, autentica l'utente, crea una sessione e reindirizza alla dashboard.
     *
     * @param event evento che ha attivato il login
     * @throws Exception se si verifica un errore durante il processo di autenticazione
     */
    @FXML
    private void handleLogin(ActionEvent event) throws Exception {

        String user = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String pass = passwordField.getText() != null ? passwordField.getText() : "";

        if (user.isEmpty() || pass.isEmpty()) {
            handleInput("Errore Login", "Inserisci username e password.");
            return;
        }

        Utente utente;
        try {
            utente = auth.login(user, pass);
        } catch (RemoteException e) {
            e.printStackTrace();
            handleInput("Errore di connessione", "Impossibile contattare il server per il login.");
            return;
        }

        if (utente == null) {
            handleInput("Credenziali errate", "Username o password non validi.");
            return;
        }

        SessionManager.getInstance().login(utente);
        if (utente != null && utente.getRuolo().equals("Ristoratore")) {
            goTo(event, "/com/example/theknife/ClientTK/Ristoratore/dashBoardRist.fxml");//vado alla pagina del ristoratore
        } else if (utente != null && utente.getRuolo().equals("Cliente")) {
            goTo(event, "/com/example/theknife/ClientTK/Cliente/dashBoardClient.fxml");//vado alla pagina del cliente
        }
    }

    /**
     * Chiude l'applicazione previa finestra di conferma.
     *
     * @param event evento generato dal clic sul pulsante di chiusura
     */
    @FXML
    public void closeProgram(ActionEvent event) {
        super.closeProgram(event);
    }

    /**
     * Valida tutti i campi del form di registrazione controllando che siano validi,
     * cifra la password con BCrypt, registra il nuovo utente e ripulisce il form in caso di successo.
     */
    @FXML
    public void handleRegister() {

        //METODI CHE CHIAMO
        handleRadio();

        String newUser;
        String newPass;
        String name;
        String cognome;
        String numerotel;
        String indirizzoCompleto;
        String indirizzoFinale;
        String nCivico;
        String cap;
        String citta;
        String stato;
        LocalDate dataNascitaVal;
        String role;
        String newEmail;

        try {
            newUser = userRegister.getText() != null ? userRegister.getText().trim() : "";
            InputValidator.validaUsername(newUser);

            newPass = passRegister.getText() != null ? passRegister.getText().trim() : "";
            InputValidator.validaPassword(newPass);

            name = nomeField.getText() != null ? nomeField.getText().trim() : "";
            InputValidator.validaNomeUte(name);

            cognome = cognomeField.getText() != null ? cognomeField.getText().trim() : "";
            InputValidator.validaCogno(cognome);

            numerotel = numTel.getText() != null ? numTel.getText().trim().replaceAll("[\\s-]", "") : "";
            InputValidator.validaTelefono(numerotel);

            indirizzoCompleto = this.indirizzo.getText() != null ? this.indirizzo.getText().trim() : "";
            InputValidator.validaIndirizzo(indirizzoCompleto);
            String[] ind;
            try {
                ind = parseIndirizzo(indirizzoCompleto);
            } catch (IllegalArgumentException e) {
                handleInput("Formato indirizzo non valido", e.getMessage());
                return;
            }
            indirizzoFinale = ind[0];
            nCivico = ind[1];
            cap = ind[2];

            String localitaCompleta = this.localita.getText() != null ? this.localita.getText().trim() : "";
            InputValidator.validaLuogo(localitaCompleta);
            String[] loc;
            try {
                loc = parseLocalita(localitaCompleta);
            } catch (IllegalArgumentException e) {
                handleInput("Formato località non valido", e.getMessage());
                return;
            }
            citta = loc[0];
            stato = loc[1];

            dataNascitaVal = dataNascita.getValue();
            if (dataNascitaVal == null) {
                handleInput("Errore", "Il campo data di nascita è obbligatorio.");
                return;
            }
            LocalDate oggi = LocalDate.now();
            if (dataNascitaVal.isAfter(oggi.minusYears(14))) {
                handleInput("Errore", "Devi avere almeno 14 anni per registrarti.");
                return;
            }
            if (dataNascitaVal.isBefore(oggi.minusYears(110))) {
                handleInput("Errore", "La data di nascita non può indicare un'età superiore a 110 anni.");
                return;
            }

            RadioButton ruoloSelezionato = (RadioButton) this.ruoloToggleGroup.getSelectedToggle();
            if (ruoloSelezionato == null) {
                handleInput("Errore", "Seleziona un ruolo (Cliente o Ristoratore).");
                return;
            }
            role = ruoloSelezionato.getText();

            newEmail = emailField.getText() != null ? emailField.getText().trim() : "";
            InputValidator.validaEmail(newEmail);
        } catch (RuntimeException ignored) {
            // Alert già mostrato da InputValidator
            return;
        }

        // Codifica della password già validata e trimmata
        String hashedPass = generaHash(newPass);

        try {
            Utente newUtente = new Utente(role, cap, nCivico, indirizzoFinale, stato, citta, dataNascitaVal, numerotel, newUser, hashedPass, newEmail, cognome, name);
            auth.register(newUtente);
            handleInput();
            pulisciFormRegistrazione();
        } catch (RegisterException e) {
            handleInput("Errore registrazione", e.getMessage());
            return;
        } catch (RemoteException e) {
            e.printStackTrace();
            handleInput("Errore di connessione", "Impossibile completare la registrazione sul server.");
            return;
        }

        System.out.println("Registration successful - Username: " + newUser + ", Ruolo: " + role);
    }

    /**
     * Ripulisce tutti i campi del form di registrazione al termine di una registrazione riuscita.
     */
    private void pulisciFormRegistrazione() {
        userRegister.clear();
        passRegister.clear(); // pulisce anche passRegisterVisible grazie al binding bidirezionale
        nomeField.clear();
        cognomeField.clear();
        numTel.clear();
        indirizzo.clear();
        localita.clear();
        emailField.clear();
        dataNascita.setValue(null);
    }

    /**
     * Gestisce la selezione del ruolo tramite radio button.
     * Stampa il ruolo selezionato sulla console.
     */
    @FXML
    private void handleRadio() {
        RadioButton selected = (RadioButton) ruoloToggleGroup.getSelectedToggle(); //casto il ruolo dal toggle group che ho definito nel file fxml
        if (selected != null) {
            System.out.println("Ruolo selezionato: " + selected.getText());
        }
    }

    /**
     * Torna alla schermata iniziale della piattaforma.
     *
     * @param event evento associato all'azione dell'utente
     * @throws IOException se la schermata iniziale non può essere caricata
     */
    @FXML
    public void goToStartPage(ActionEvent event) throws IOException {
        goTo(event, "/com/example/theknife/ClientTK/Common/startPage.fxml");
    }

    /**
     * Genera l'hash BCrypt della password in chiaro fornita.
     *
     * @param passwordNormal password in chiaro da cifrare
     * @return password cifrata in formato hash BCrypt
     */
    public static String generaHash(String passwordNormal) {
        return BCrypt.hashpw(passwordNormal, BCrypt.gensalt());
    }


    /**
     * Mostra una finestra informativa di conferma al termine della registrazione.
     */
    protected void handleInput() {
        //if(controllo che tutti gli input siano andati bene allora mando questo messaggio)
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registrazione");
        alert.setHeaderText("Ti sei registrato correttamente");
        alert.setContentText("I tuoi dati sono stati salvati...");
        alert.showAndWait();
        //else mando un errore specifico su un tipo di input inserito dall'utente
    }

    /**
     * Mostra una finestra di errore personalizzata con titolo e messaggio dettagliato.
     *
     * @param message1 titolo e intestazione dell'errore
     * @param message2 descrizione dettagliata dell'errore
     */
    protected void handleInput(String message1, String message2) {
        //if(controllo che tutti gli input siano andati bene allora mando questo messaggio)
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(message1 != null && !message1.isBlank() ? message1 : "Errore");
        alert.setHeaderText(message1);
        alert.setContentText(message2);
        alert.showAndWait();
        //else mando un errore specifico su un tipo di input inserito dall'utente
    }

    /**
     * Estrae via, numero civico e CAP da una stringa formattata come {@code "Via Roma 15, 21100"}.
     *
     * @param indirizzoCompleto stringa completa dell'indirizzo
     * @return array di 3 elementi: {@code [0]} via, {@code [1]} numero civico, {@code [2]} CAP
     * @throws IllegalArgumentException se il formato non rispetta la struttura attesa o i limiti dei campi
     */
    public static String[] parseIndirizzo(String indirizzoCompleto) {
        if (indirizzoCompleto == null || indirizzoCompleto.isBlank()) {
            throw new IllegalArgumentException("L'indirizzo non può essere vuoto.");
        }

        // Divide nelle 2 sezioni principali: [0] "Via Roma 15", [1] "21100"
        String[] parti = indirizzoCompleto.split(",");
        if (parti.length != 2) {
            throw new IllegalArgumentException("Formato non valido. Inserisci: 'Via/Piazza Civico, CAP' (es. Via Roma 15, 21100)");
        }

        String viaECivico = parti[0].trim();
        String cap = parti[1].trim();

        // Cattura tutto ciò che precede l'ultimo blocco numerico come via, e il blocco finale come civico
        Pattern pattern = Pattern.compile("^(.*?)\\s+(\\d+[a-zA-Z0-9/\\-]*)$");
        Matcher matcher = pattern.matcher(viaECivico);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Specifica via e numero civico. Es: 'Via Roma 15, 21100'");
        }
        String indirizzo = matcher.group(1).trim();
        String nCivico = matcher.group(2).trim();
        if (nCivico.length() > 10) {
            throw new IllegalArgumentException("Il numero civico può contenere al massimo 10 caratteri.");
        }

        if (!cap.matches("\\d{5}")) {
            throw new IllegalArgumentException("Il CAP deve essere composto da 5 cifre.");
        }

        return new String[]{indirizzo, nCivico, cap};
    }

    /**
     * Estrae città e stato da una stringa formattata come {@code "Città, Stato"} (es. {@code "Varese, Italia"}).
     *
     * @param localitaCompleta stringa della località
     * @return array di 2 elementi: {@code [0]} città, {@code [1]} stato
     * @throws IllegalArgumentException se il formato non rispetta le due parti separate da virgola
     */
    public static String[] parseLocalita(String localitaCompleta) {
        if (localitaCompleta == null || localitaCompleta.isBlank()) {
            throw new IllegalArgumentException("La località non può essere vuota.");
        }

        String[] parti = localitaCompleta.split(",");
        if (parti.length != 2) {
            throw new IllegalArgumentException("Formato non valido. Inserisci: 'Città, Stato' (es. Varese, Italia)");
        }

        String citta = parti[0].trim();
        String stato = parti[1].trim();

        if (citta.isEmpty() || stato.isEmpty()) {
            throw new IllegalArgumentException("Specifica sia la città sia lo stato (es. Varese, Italia).");
        }

        return new String[]{citta, stato};
    }
}