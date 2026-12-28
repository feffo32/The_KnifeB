/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando la fascia di prezzo
 * inserita per un ristorante non rientra nei formati ammessi ({@code €}, {@code €€},
 * {@code €€€}, {@code €€€€}).
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PrezzoNonValidoException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code PrezzoNonValidoException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public PrezzoNonValidoException(String message) {
        super(message);
    }
}
