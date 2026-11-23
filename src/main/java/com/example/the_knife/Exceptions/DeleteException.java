package com.example.the_knife.Exceptions;

public class DeleteException extends Exception {
    private static final long serialVersionUID = 1L; // Serve metterlo nelle eccezioni che passano per RMI per verificare che client e server abbiano la stessa versione delle eccezioni
    public DeleteException(String message) {
        super(message);
    }
}
