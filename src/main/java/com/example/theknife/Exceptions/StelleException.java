package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il numero di stelle
 * di un ristorante o la valutazione di una recensione non rientra nell'intervallo
 * consentito (intero da 1 a 5).
 */
public class StelleException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code StelleException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public StelleException(String message) {
        super(message);
    }
}
