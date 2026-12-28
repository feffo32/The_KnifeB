/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata dai servizi remoti quando fallisce un'operazione di eliminazione
 * (account utente, preferito, recensione, prenotazione, ristorante o risposta a una recensione).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class DeleteException extends Exception {
    /**
     * Crea una nuova istanza di {@code DeleteException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public DeleteException(String message) {
        super(message);
    }
}
