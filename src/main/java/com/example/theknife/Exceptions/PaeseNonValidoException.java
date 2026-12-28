package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il campo luogo
 * inserito per un utente o un ristorante non rispetta il formato {@code "Città, Paese"}.
 */
public class PaeseNonValidoException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code PaeseNonValidoException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public PaeseNonValidoException(String message) {
        super(message);
    }
}
