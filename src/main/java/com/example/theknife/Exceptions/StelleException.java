/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il numero di stelle
 * di un ristorante o la valutazione di una recensione non rientra nell'intervallo
 * consentito (intero da 1 a 5).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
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
