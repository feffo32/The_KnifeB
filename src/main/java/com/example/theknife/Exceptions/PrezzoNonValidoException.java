package com.example.theknife.Exceptions;

/**
 * Eccezione non controllata lanciata in fase di validazione quando la fascia di prezzo
 * inserita per un ristorante non rientra nei formati ammessi ({@code €}, {@code €€},
 * {@code €€€}, {@code €€€€}).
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
