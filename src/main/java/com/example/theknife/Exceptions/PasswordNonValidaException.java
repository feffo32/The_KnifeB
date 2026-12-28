/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando la password inserita
 * non rispetta i requisiti di sicurezza richiesti (almeno 8 caratteri senza spazi,
 * una lettera maiuscola, una minuscola, un numero e un carattere speciale).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PasswordNonValidaException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code PasswordNonValidaException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public PasswordNonValidaException(String message) {
        super(message);
    }
}
