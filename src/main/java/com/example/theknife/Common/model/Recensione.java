/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Modello serializzabile che rappresenta una recensione scritta da un cliente per un ristorante,
 * comprensiva della valutazione in stelle (da 1 a 5) e dell'eventuale risposta del ristoratore.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class Recensione implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identificativo univoco della recensione. */
    private int idRecensione;
    /** Identificativo del cliente autore della recensione. */
    private int idCliente;
    /** Identificativo del ristorante recensito. */
    private int idRistorante;
    /** Username del cliente autore della recensione. */
    private String username;
    /** Testo del commento lasciato dal cliente. */
    private String testoRecensione;
    /** Valutazione espressa in stelle (da 1 a 5). */
    private int valutazione; // 1-5 stelle
    /** Data di pubblicazione della recensione. */
    private LocalDate dataRecensione;
    /** Testo dell'eventuale risposta del ristoratore ({@code null} se non presente). */
    private String testoRisposta; // Può essere null se il ristoratore non ha ancora risposto
    /** Nome del ristorante recensito (valorizzato nelle query lato cliente). */
    private String nomeRistorante;

    /**
     * Crea una nuova recensione vuota (costruttore vuoto).
     */
    public Recensione(){}

    /**
     * Crea una nuova recensione inizializzandone tutti i campi principali.
     *
     * @param idRecensione identificativo univoco della recensione
     * @param idCliente identificativo del cliente autore
     * @param idRistorante identificativo del ristorante recensito
     * @param username username del cliente autore
     * @param testoRecensione testo del commento
     * @param valutazione valutazione in stelle da 1 a 5
     * @param dataRecensione data di pubblicazione
     * @param testoRisposta testo della risposta del ristoratore, oppure {@code null}
     */
    public Recensione(int idRecensione, int idCliente, int idRistorante, String username, String testoRecensione, int valutazione,
                      LocalDate dataRecensione, String testoRisposta) {
        this.idRecensione = idRecensione;
        this.idCliente = idCliente;
        this.idRistorante = idRistorante;
        this.username = username;
        this.testoRecensione = testoRecensione;
        this.valutazione = valutazione;
        this.dataRecensione = dataRecensione;
        this.testoRisposta = testoRisposta;
    }

    /**
     * Restituisce l'identificativo della recensione.
     *
     * @return identificativo della recensione
     */
    public int getIdRecensione() {
        return idRecensione;
    }

    /**
     * Imposta l'identificativo della recensione.
     *
     * @param idRecensione identificativo della recensione
     */
    public void setIdRecensione(int idRecensione) {
        this.idRecensione = idRecensione;
    }

    /**
     * Restituisce l'identificativo del cliente autore della recensione.
     *
     * @return identificativo del cliente
     */
    public int getIdCliente() {
        return idCliente;
    }

    /**
     * Imposta l'identificativo del cliente autore della recensione.
     *
     * @param idCliente identificativo del cliente
     */
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    /**
     * Restituisce l'identificativo del ristorante recensito.
     *
     * @return identificativo del ristorante
     */
    public int getIdRistorante() {
        return idRistorante;
    }

    /**
     * Imposta l'identificativo del ristorante recensito.
     *
     * @param idRistorante identificativo del ristorante
     */
    public void setIdRistorante(int idRistorante) {
        this.idRistorante = idRistorante;
    }

    /**
     * Restituisce il testo della recensione.
     *
     * @return testo del commento
     */
    public String getTestoRecensione() {
        return testoRecensione;
    }

    /**
     * Imposta il testo della recensione.
     *
     * @param testoRecensione testo del commento
     */
    public void setTestoRecensione(String testoRecensione) {
        this.testoRecensione = testoRecensione;
    }

    /**
     * Restituisce la valutazione in stelle della recensione.
     *
     * @return valutazione da 1 a 5
     */
    public int getValutazione() {
        return valutazione;
    }

    /**
     * Imposta la valutazione in stelle della recensione.
     *
     * @param valutazione valutazione da 1 a 5
     */
    public void setValutazione(int valutazione) {
        this.valutazione = valutazione;
    }

    /**
     * Restituisce la data di pubblicazione della recensione.
     *
     * @return data della recensione
     */
    public LocalDate getDataRecensione() {
        return dataRecensione;
    }

    /**
     * Imposta la data di pubblicazione della recensione.
     *
     * @param dataRecensione data della recensione
     */
    public void setDataRecensione(LocalDate dataRecensione) {
        this.dataRecensione = dataRecensione;
    }

    /**
     * Restituisce il testo della risposta del ristoratore.
     *
     * @return testo della risposta, oppure {@code null} se non presente
     */
    public String getTestoRisposta() {
        return testoRisposta;
    }

    /**
     * Imposta il testo della risposta del ristoratore.
     *
     * @param testoRisposta testo della risposta, oppure {@code null}
     */
    public void setTestoRisposta(String testoRisposta) {
        this.testoRisposta = testoRisposta;
    }

    /**
     * Restituisce lo username del cliente autore della recensione.
     *
     * @return username del cliente
     */
    public String getUsername() {
        return username;
    }

    /**
     * Imposta lo username del cliente autore della recensione.
     *
     * @param username username del cliente
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Restituisce il nome del ristorante recensito.
     *
     * @return nome del ristorante
     */
    public String getNomeRistorante() {
        return nomeRistorante;
    }

    /**
     * Imposta il nome del ristorante recensito.
     *
     * @param nomeRistorante nome del ristorante
     */
    public void setNomeRistorante(String nomeRistorante) {
        this.nomeRistorante = nomeRistorante;
    }
}
