package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata dai servizi remoti quando fallisce un'operazione di eliminazione
 * (account utente, preferito, recensione, prenotazione, ristorante o risposta a una recensione).
 */
public class DeleteException extends Exception {
    /**
     * Crea una nuova istanza di {@code DeleteException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public DeleteException(String message) {
        super(message);
    }
}
