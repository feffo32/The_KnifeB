package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata dai DAO e dai servizi remoti quando fallisce un inserimento
 * o viene violato un vincolo applicativo o di unicità (preferiti, recensioni,
 * prenotazioni con posti esauriti o conflitti di fascia, ristoranti o risposte alle recensioni).
 */
public class InsertException extends Exception {
    /**
     * Crea una nuova istanza di {@code InsertException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public InsertException(String message) {
        super(message);
    }
}
