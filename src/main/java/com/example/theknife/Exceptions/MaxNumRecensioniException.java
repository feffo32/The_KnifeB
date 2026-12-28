package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata lato server quando un cliente tenta di inserire
 * più di una recensione per lo stesso ristorante.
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
