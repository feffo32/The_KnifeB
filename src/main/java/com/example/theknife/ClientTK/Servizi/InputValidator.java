/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Servizi;

import com.example.theknife.Exceptions.*;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Classe di utilità per la validazione degli input lato client (dati utente,
 * ristoranti, recensioni e prenotazioni) e per la visualizzazione di finestre
 * di dialogo JavaFX ({@link Alert}) di errore, informazione e conferma.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class InputValidator {
    /**
     * Mostra un messaggio informativo di successo dopo una registrazione.
     */
    protected static void handleInput() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registrazione");
        alert.setHeaderText("Ti sei registrato correttamente");
        alert.setContentText("I tuoi dati sono stati salvati...");
        alert.showAndWait();
    }
    /**
     * Mostra un messaggio di errore personalizzato in un {@link Alert}.
     *
     * @param message1 titolo dell'errore
     * @param message2 descrizione del problema
     */
    public static void handleInput(String message1, String message2) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(message1 != null && !message1.isBlank() ? message1 : "Errore");
        alert.setHeaderText(message1);
        alert.setContentText(message2);
        alert.showAndWait();
    }

    /**
     * Mostra una finestra di conferma uniforme prima di eseguire operazioni sensibili
     * (es. eliminazioni o logout).
     *
     * @param titolo       titolo della finestra di dialogo
     * @param intestazione domanda principale mostrata all'utente
     * @param contenuto    testo esplicativo aggiuntivo
     * @return {@code true} se l'utente conferma cliccando OK, {@code false} altrimenti
     */
    public static boolean confermaAzione(String titolo, String intestazione, String contenuto) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(titolo);
        confirm.setHeaderText(intestazione);
        confirm.setContentText(contenuto);
        Optional<ButtonType> result = confirm.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    /**
     * Valida il campo nome del ristorante.
     *
     * @param nome nome del ristorante
     * @throws InputMancanteException se il campo è vuoto
     * @throws NumMaxCaratteriException se il campo supera i 100 caratteri
     */
    public static void validaNomeRist(String nome) {
        if (nome == null || nome.isEmpty()) {
            handleInput("Errore", "Il campo nome è obbligatorio.");
            throw new InputMancanteException("Il campo nome è obbligatorio.");
        }
        if (nome.length() > 100) {
            handleInput("Errore", "Limite massimo di caratteri raggiunto, num max di caratteri per il nome è 100.");
            throw new NumMaxCaratteriException("Il nome può contenere al massimo 100 caratteri.");
        }
    }
    /**
     * Valida l'indirizzo: deve contenere lettere e numeri, senza caratteri speciali non consentiti.
     *
     * @param indirizzo indirizzo del ristorante o utente
     * @throws InputMancanteException se l'input è nullo
     * @throws IllegalArgumentException se l'argomento non è valido
     * @throws NumMaxCaratteriException se l'input è troppo lungo
     */
    public static void validaIndirizzo(String indirizzo) {
        if (indirizzo == null || indirizzo.isEmpty()) {
            handleInput("Errore", "Il campo indirizzo è obbligatorio.");
            throw new InputMancanteException("Il campo indirizzo è obbligatorio.");
        }
        if (!indirizzo.matches(".*\\d.*") || !indirizzo.matches(".*[a-zA-Z].*")) {
            handleInput("Errore", "L'indirizzo deve contenere almeno una lettera e un numero.");
            throw new IllegalArgumentException("L'indirizzo deve contenere almeno una lettera e un numero.");
        }
        if (indirizzo.length() > 120) {
            handleInput("Errore", "L'indirizzo può contenere al massimo 120 caratteri..");
            throw new NumMaxCaratteriException("L'indirizzo può contenere al massimo 120 caratteri.");
        }
        if (!indirizzo.matches("^[\\p{L}0-9.,'\\-\\s]+$")) {
            handleInput("Errore", "L'indirizzo contiene caratteri non validi.");
            throw new IllegalArgumentException("L'indirizzo contiene caratteri non validi.");
        }
    }

    /**
     * Valida il numero di posti disponibili di un ristorante.
     *
     * @param numPosti numero di posti da validare
     * @throws InputMancanteException se il valore è {@code null}
     * @throws IllegalArgumentException se il numero di posti è inferiore a 1
     */
    public static void validaNumPostiRist(Integer numPosti) {
        if (numPosti == null) {
            handleInput("Errore", "Il campo numero posti è obbligatorio.");
            throw new InputMancanteException("Il campo numero posti è obbligatorio.");
        }
        if (numPosti < 1) {
            handleInput("Errore", "Il numero dei posti deve essere almeno 1.");
            throw new IllegalArgumentException("Il numero dei posti deve essere almeno 1.");
        }
    }

    /**
     * Valida la località nel formato "Città, Stato".
     *
     * @param luogo stringa contenente città e stato separati da virgola
     * @throws InputMancanteException se il campo luogo è vuoto
     * @throws PaeseNonValidoException se il formato non rispetta "Città, Stato"
     * @throws NumMaxCaratteriException se supera i 50 caratteri
     */
    public static void validaLuogo(String luogo) {
        if (luogo == null || luogo.trim().isEmpty()) {
            handleInput("Errore", "Il campo luogo è obbligatorio.");
            throw new InputMancanteException("Il campo luogo è obbligatorio.");
        }
        if (!luogo.matches("\\s*[^,\\s].*?,\\s*[^,\\s].*")) {
            handleInput("Errore", "Formato del paese inserito non valido o non inserito.");
            throw new PaeseNonValidoException("Formato del paese inserito non valido.");
        }
        if (luogo.length() > 50) {
            handleInput("Errore", "Limite massimo di caratteri raggiunto, num max di caratteri per il luogo è 50.");
            throw new NumMaxCaratteriException("Il luogo può contenere al massimo 50 caratteri.");
        }
    }

    /**
     * Valida la fascia di prezzo del ristorante (da 1 a 4 simboli {@code €}).
     *
     * @param prezzo fascia di prezzo da validare ({@code €}, {@code €€}, {@code €€€}, {@code €€€€})
     * @throws InputMancanteException se il campo prezzo è vuoto
     * @throws PrezzoNonValidoException se il formato non è compreso tra {@code €} e {@code €€€€}
     */
    public static void validaPrezzo(String prezzo) {
        if (prezzo == null || prezzo.isEmpty()) {
            handleInput("Errore", "Il campo prezzo è obbligatorio.");
            throw new InputMancanteException("Il campo prezzo è obbligatorio.");
        }
        if (!prezzo.matches("([€]{1,4})")) {
            handleInput("Errore", "Formato prezzo non valido, formati ammessi: €, €€, €€€, €€€€.");
            throw new PrezzoNonValidoException("Formato prezzo non valido. Formati ammessi: €, €€, €€€, €€€€.");
        }
    }

    /**
     * Valida il tipo di cucina del ristorante.
     *
     * @param cucina tipo di cucina selezionato (es. Italiana, Cinese)
     * @throws InputMancanteException se il tipo di cucina non è specificato
     */
    public static void validaCucina(String cucina) {
        if (cucina == null || cucina.isEmpty()) {
            handleInput("Errore", "Il campo cucina è obbligatorio.");
            throw new InputMancanteException("Il campo tipo di cucina è obbligatorio.");
        }
    }

    /**
     * Valida un numero di telefono internazionale (prefisso con {@code +} seguito dal numero, max 20 caratteri).
     *
     * @param tel numero di telefono da validare
     * @throws InputMancanteException se il campo telefono è vuoto
     * @throws TelefonoNonValidoException se il formato o la lunghezza non sono validi
     */
    public static void validaTelefono(String tel) {
        if (tel == null || tel.isEmpty()) {
            handleInput("Errore", "Il campo telefono è obbligatorio.");
            throw new InputMancanteException("Il campo telefono è obbligatorio.");
        }
        if (tel.length() > 20 || !tel.matches("^\\+\\d{1,4}(\\s?\\d){6,15}$")) {
            handleInput("Errore", "Numero di telefono non valido. Deve iniziare con + seguito da prefisso e numero (max 20 caratteri).");
            throw new TelefonoNonValidoException("Numero di telefono non valido. Deve iniziare con + seguito da prefisso e numero.");
        }
    }

    /**
     * Valida l'URL del sito web del ristorante.
     *
     * @param url URL da controllare
     * @throws InputMancanteException se il campo URL è vuoto
     * @throws NumMaxCaratteriException se supera i 255 caratteri
     */
    public static void validaUrl(String url) {
        if (url == null || url.isEmpty()) {
            handleInput("Errore", "Il campo URL è obbligatorio.");
            throw new InputMancanteException("Il campo URL è obbligatorio.");
        }
        if (url.length() > 255) {
            handleInput("Errore", "L'URL può contenere al massimo 255 caratteri.");
            throw new NumMaxCaratteriException("L'URL può contenere al massimo 255 caratteri.");
        }
    }

    /**
     * Valida la descrizione dei servizi offerti dal ristorante.
     *
     * @param servizio stringa contenente i servizi
     * @throws InputMancanteException se il campo servizio è vuoto
     * @throws NumMaxCaratteriException se supera i 400 caratteri
     */
    public static void validaServizio(String servizio) {
        if (servizio == null || servizio.isEmpty()) {
            handleInput("Errore", "Il campo servizio è obbligatorio.");
            throw new InputMancanteException("Il campo servizio è obbligatorio.");
        }
        if (servizio.length() > 400) {
            handleInput("Errore", "I servizi possono contenere al massimo 400 caratteri.");
            throw new NumMaxCaratteriException("I servizi possono contenere al massimo 400 caratteri.");
        }
    }

    /**
     * Valida la descrizione di un ristorante.
     *
     * @param descri testo descrittivo
     * @throws InputMancanteException se la descrizione è vuota
     * @throws NumMaxCaratteriException se la descrizione supera i 500 caratteri
     */
    public static void validaDescrizione(String descri) {
        if (descri == null || descri.isEmpty()) {
            handleInput("Errore", "Il campo descrizione è obbligatorio.");
            throw new InputMancanteException("Il campo descrizione è obbligatorio.");
        }
        if (descri.length() > 500) {
            handleInput("Errore", "La descrizione può contenere al massimo 500 caratteri.");
            throw new NumMaxCaratteriException("La descrizione può contenere al massimo 500 caratteri.");
        }
    }

    /**
     * Valida il numero di stelle del ristorante (valore intero da 1 a 5).
     *
     * @param stelle valore da validare
     * @throws InputMancanteException se il campo stelle è vuoto
     * @throws StelleException se il valore non è un numero compreso tra 1 e 5
     */
    public static void validaStelle(String stelle) {
        if (stelle == null || stelle.isEmpty()) {
            handleInput("Errore", "Il campo stelle è obbligatorio.");
            throw new InputMancanteException("Il campo stelle è obbligatorio.");
        }
        if (!stelle.matches("^[1-5]$")) {
            handleInput("Errore", "Accetta solo numeri da 1 a 5.");
            throw new StelleException("Le stelle devono essere un numero da 1 a 5.");
        }
    }
    /**
     * Valida il campo email.
     *
     * @param email indirizzo email
     * @throws InputMancanteException Il campo mail è obbligatorio.
     * @throws  MailNonValidaException La mail non è in un formato corretto.
     * @throws  NumMaxCaratteriException La mail può contenere al massimo 254 caratteri.
     */
    public static void validaEmail(String email) {
        if (email == null || email.isEmpty()) {
            handleInput("Errore", "Il campo mail è obbligatorio.");
            throw new InputMancanteException("Il campo email è obbligatorio.");
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            handleInput("Errore", "La mail non è in un formato corretto.");
            throw new MailNonValidaException("La mail non è in un formato corretto.");
        }
        if (email.length() > 254) {
            handleInput("Errore", "La mail può contenere al massimo 254 caratteri.");
            throw new NumMaxCaratteriException("La mail può contenere al massimo 254 caratteri.");
        }
    }
    /**
     * Valida lo username (max 30 caratteri).
     *
     * @param username nome utente
     * @throws InputMancanteException Il campo username è obbligatorio.
     * @throws  NumMaxCaratteriException Limite massimo di caratteri raggiunto,
     *  num max di caratteri per l'username è 30.
     */
    public static void validaUsername(String username) {
        if (username == null || username.isEmpty()) {
            handleInput("Errore", "Il campo username è obbligatorio.");
            throw new InputMancanteException("Il campo username è obbligatorio.");
        }
        if(username.length()>30){
            handleInput("Errore", "Limite massimo di caratteri raggiunto,\n num max di caratteri per l'username è 30.");
            throw new NumMaxCaratteriException("Limite massimo di caratteri raggiunto, num max di caratteri per l'username è 30.");
        }
    }
    /**
     * Valida la password secondo i criteri di sicurezza:
     * almeno 8 caratteri, una maiuscola, una minuscola, un numero e un carattere speciale.
     *
     * @param password password inserita
     * @throws InputMancanteException Il campo password è obbligatorio
     * @throws PasswordNonValidaException Password non valida deve avere almeno 8 caratteri, una lettera maiuscola una minuscola, un numero e un carattere speciale
     * @throws NumMaxCaratteriException Limite massimo di caratteri raggiunto, num max di caratteri per la password è 64
     */
    public static void validaPassword(String password) {
        if (password == null || password.isEmpty()) {
            handleInput("Errore", "Il campo password è obbligatorio.");
            throw new InputMancanteException("Il campo password è obbligatorio.");
        }
        if(!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])[^\\s]{8,}$")){
            handleInput("Errore", "Password non valida: deve avere almeno 8 caratteri (senza spazi), una lettera \nmaiuscola, una minuscola, un numero e un carattere speciale.");
            throw new PasswordNonValidaException("Password non valida: deve avere almeno 8 caratteri (senza spazi), una lettera maiuscola, una minuscola, un numero e un carattere speciale.");
        }else if(password.length()>64){
            handleInput("Errore", "Limite massimo di caratteri raggiunto,\n num max di caratteri per la password è 64.");
            throw new NumMaxCaratteriException("Limite massimo di caratteri raggiunto, num max di caratteri per la password è 64.");
        }
    }
    /**
     * Valida il nome dell'utente (solo lettere, spazi o apostrofi, max 50 caratteri).
     *
     * @param nomeUte nome dell'utente
     * @throws InputMancanteException se il campo nome è vuoto
     * @throws NumMaxCaratteriException se il nome supera i 50 caratteri
     * @throws IllegalArgumentException se il nome contiene caratteri non ammessi
     */
    public static void validaNomeUte(String nomeUte) {
        if (nomeUte == null || nomeUte.isEmpty()) {
            handleInput("Errore", "Il campo nome è obbligatorio.");
            throw new InputMancanteException("Il campo nome è obbligatorio.");
        }
        if (nomeUte.length() > 50) {
            handleInput("Errore", "Limite massimo di caratteri raggiunto,\nnum max di caratteri per il nome è 50.");
            throw new NumMaxCaratteriException("Limite massimo di caratteri raggiunto, num max di caratteri per il nome è 50.");
        }
        if (!nomeUte.matches("^[\\p{L}'\\s]+$")) {
            handleInput("Errore", "Il nome può contenere solo lettere, spazi o apostrofi.");
            throw new IllegalArgumentException("Il nome può contenere solo lettere, spazi o apostrofi.");
        }
    }

    /**
     * Valida il cognome dell'utente (solo lettere, spazi o apostrofi, max 50 caratteri).
     *
     * @param cognome cognome dell'utente
     * @throws InputMancanteException se il campo cognome è vuoto
     * @throws NumMaxCaratteriException se il cognome supera i 50 caratteri
     * @throws IllegalArgumentException se il cognome contiene caratteri non ammessi
     */
    public static void validaCogno(String cognome) {
        if (cognome == null || cognome.isEmpty()) {
            handleInput("Errore", "Il campo cognome è obbligatorio.");
            throw new InputMancanteException("Il campo cognome è obbligatorio.");
        }
        if (cognome.length() > 50) {
            handleInput("Errore", "Limite massimo di caratteri raggiunto,\nnum max di caratteri per il cognome è 50.");
            throw new NumMaxCaratteriException("Limite massimo di caratteri raggiunto, num max di caratteri per il cognome è 50.");
        }
        if (!cognome.matches("^[a-zA-ZÀ-ÿ'\\s]+$")) {
            handleInput("Errore", "Il cognome può contenere solo lettere, spazi o apostrofi.");
            throw new IllegalArgumentException("Il cognome può contenere solo lettere, spazi o apostrofi.");
        }
    }

    /**
     * Valida la valutazione in stelle di una recensione (valore intero da 1 a 5).
     *
     * @param valutazione voto da validare (da 1 a 5)
     * @throws InputMancanteException se la valutazione è vuota
     * @throws StelleException se la valutazione non è un numero compreso tra 1 e 5
     */
    public static void validaRating(String valutazione) {
        if (valutazione == null || valutazione.isEmpty()) {
            handleInput("Errore", "Il rating stelle è obbligatorio.");
            throw new InputMancanteException("Il rating stelle è obbligatorio.");
        }
        if (!valutazione.matches("^[1-5]$")) {
            handleInput("Errore", "Inserire valutazione da 1 a 5.");
            throw new StelleException("Inserire valutazione da 1 a 5.");
        }
    }
    /**
     * Valida il contenuto del commento nella recensione.
     *
     * @param commento testo del commento
     * @throws InputMancanteException Il campo commento è obbligatorio.
     * @throws  NumMaxCaratteriException Il commento può contenere al massimo 500 caratteri.
     */
    public static void validaCommento(String commento) {
        if (commento == null || commento.isEmpty()) {
            handleInput("Errore", "Il campo commento è obbligatorio.");
            throw new InputMancanteException("Il campo commento è obbligatorio.");
        }
        if (commento.length() > 500) {
            handleInput("Errore", "Il commento può contenere al massimo 500 caratteri.");
            throw new NumMaxCaratteriException("Il commento può contenere al massimo 500 caratteri.");
        }
    }

    /**
     * Valida le informazioni aggiuntive opzionali di una prenotazione.
     *
     * @param info testo delle informazioni aggiuntive (può essere {@code null} o vuoto)
     * @throws NumMaxCaratteriException se le informazioni aggiuntive superano i 500 caratteri
     */
    public static void validaInfoAggiuntive(String info) {
        if (info != null && info.length() > 500) {
            handleInput("Errore", "Le informazioni aggiuntive possono contenere al massimo 500 caratteri.");
            throw new NumMaxCaratteriException("Le informazioni aggiuntive possono contenere al massimo 500 caratteri.");
        }
    }

}
