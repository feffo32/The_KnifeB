package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata lato server durante la creazione o la modifica
 * di una prenotazione in caso di posti insufficienti o di conflitto con un'altra
 * prenotazione dello stesso cliente nella medesima data e fascia oraria.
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
