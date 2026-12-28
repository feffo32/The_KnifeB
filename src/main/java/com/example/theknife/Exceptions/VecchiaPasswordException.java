package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata durante la modifica della password nel profilo utente
 * quando la vecchia password inserita non corrisponde a quella attualmente registrata.
 */
public class VecchiaPasswordException extends RuntimeException {
    /**
     * Crea una nuova istanza di {@code VecchiaPasswordException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public VecchiaPasswordException(String message) {
        super(message);
    }
}
