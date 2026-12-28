package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando un campo obbligatorio
 * (relativo a utente, ristorante, recensione o prenotazione) risulta nullo o vuoto.
 */
public class InputMancanteException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code InputMancanteException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public InputMancanteException(String message) {
        super(message);
    }
}
