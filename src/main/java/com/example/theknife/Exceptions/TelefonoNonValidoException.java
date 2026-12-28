/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il numero di telefono
 * inserito (per utente, ristorante o prenotazione) non rispetta il formato internazionale
 * richiesto ({@code +} seguito da prefisso e numero, massimo 20 caratteri).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class TelefonoNonValidoException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code TelefonoNonValidoException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public TelefonoNonValidoException(String message) {
        super(message);
    }
}
