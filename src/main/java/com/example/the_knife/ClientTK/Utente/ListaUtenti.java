package com.example.the_knife.ClientTK.Utente;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

public class ListaUtenti {
    /**
     * Lista degli oggetti {@link Utente} caricati dal file JSON.
     *
     * L'annotazione {@code @JsonIgnoreProperties(ignoreUnknown = true)} garantisce
     * che eventuali proprietÃ non mappate nel JSON non causino errori durante la
     * deserializzazione.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public List<Utente> Utenti;

}
