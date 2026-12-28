/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata dai DAO e dai servizi remoti quando fallisce l'aggiornamento
 * di un'entità o vengono violati vincoli di unicità (profilo utente con username o email
 * già in uso, recensioni, prenotazioni, ristoranti o risposte alle recensioni).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ModificaException extends Exception {
    /**
     * Crea una nuova istanza di {@code ModificaException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public ModificaException(String message) {
        super(message);
    }
}
