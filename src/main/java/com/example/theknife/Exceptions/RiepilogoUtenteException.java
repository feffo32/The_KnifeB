/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata dal servizio remoto utente quando non è possibile recuperare
 * i dati riepilogativi dell'utente richiesto.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RiepilogoUtenteException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea una nuova istanza di {@code RiepilogoUtenteException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public RiepilogoUtenteException(String message) {
        super(message);
    }
}
