/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Exceptions;

/**
 * Eccezione lanciata durante la registrazione di un nuovo utente quando l'operazione
 * fallisce oppure lo username o l'email indicati risultano già registrati nel database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RegisterException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea una nuova istanza di {@code RegisterException} con il messaggio specificato.
     *
     * @param message messaggio descrittivo dell'errore
     */
    public RegisterException(String message) {
        super(message);
    }
}
