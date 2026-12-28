/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata lato server quando un cliente tenta di inserire
 * più di una recensione per lo stesso ristorante.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class MaxNumRecensioniException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code MaxNumRecensioniException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public MaxNumRecensioniException(String message) {
        super(message);
    }
}
