/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il testo inserito
 * in un campo (nome, cognome, username, email, password, indirizzo, luogo, URL,
 * servizi, descrizione, commento o informazioni aggiuntive) supera la lunghezza massima consentita.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class NumMaxCaratteriException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code NumMaxCaratteriException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public NumMaxCaratteriException(String message) {
        super(message);
    }
}
