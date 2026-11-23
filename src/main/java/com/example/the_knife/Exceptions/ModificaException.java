package com.example.the_knife.Exceptions;

// Estendere per Exception invece di Throwable è meglio perchè Trowable è la radice comune sia di
// Exception (errori applicativi recuperabili) sia di Error (errori gravi della JVM come OutOfMemoryError
// o StackOverflowError). A noi in questo caso serve solo gestire l'errore applicativo,
// quindi serve estendere solo Exception.
public class ModificaException extends Exception {
    private static final long serialVersionUID = 1L;
    public ModificaException(String message) {
        super(message);
    }
}
