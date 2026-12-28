package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando il testo inserito
 * in un campo (nome, cognome, username, email, password, indirizzo, luogo, URL,
 * servizi, descrizione, commento o informazioni aggiuntive) supera la lunghezza massima consentita.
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
