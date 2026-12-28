/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando l'indirizzo email
 * inserito per un utente o un ristorante non rispetta il formato sintattico richiesto.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class MailNonValidaException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code MailNonValidaException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public MailNonValidaException(String message) {
        super(message);
    }
}
