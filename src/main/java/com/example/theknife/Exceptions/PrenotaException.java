/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata lato server durante la creazione o la modifica
 * di una prenotazione in caso di posti insufficienti o di conflitto con un'altra
 * prenotazione dello stesso cliente nella medesima data e fascia oraria.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PrenotaException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code PrenotaException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public PrenotaException(String message) {
        super(message);
    }
}
