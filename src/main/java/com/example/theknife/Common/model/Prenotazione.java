/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.model;

import java.io.Serializable;
import java.sql.Time;
import java.time.LocalDate;

/**
 * Modello serializzabile che rappresenta una prenotazione effettuata da un cliente
 * presso un ristorante.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class Prenotazione implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identificativo univoco della prenotazione. */
    private int idPrenotazione;
    /** Identificativo del cliente che ha effettuato la prenotazione. */
    private int idCliente;
    /** Identificativo del ristorante prenotato. */
    private int idRistorante;
    /** Data della prenotazione. */
    private LocalDate data;
    /** Orario della prenotazione. */
    private Time ora;
    /** Nominativo indicato per la prenotazione. */
    private String nominativo;
    /** Numero di telefono di contatto associato alla prenotazione. */
    private String telefono;
    /** Eventuali note o richieste aggiuntive del cliente. */
    private String infoAggiuntive;
    /** Fascia oraria della prenotazione (es. {@code "Pranzo"} o {@code "Cena"}). */
    private String fasciaOraria;
    /** Numero di persone coperte dalla prenotazione. */
    private int numeroPersone;
    /** Nome del ristorante associato (valorizzato nelle query di visualizzazione). */
    private String nomeRistorante;

    /**
     * Crea una nuova prenotazione vuota (costruttore vuoto).
     */
    public Prenotazione() {}

    /**
     * Crea una nuova prenotazione inizializzandone tutti i campi principali.
     *
     * @param idPrenotazione identificativo univoco della prenotazione
     * @param idCliente identificativo del cliente
     * @param idRistorante identificativo del ristorante
     * @param data data della prenotazione
     * @param ora orario della prenotazione
     * @param nominativo nominativo di riferimento
     * @param telefono recapito telefonico
     * @param infoAggiuntive eventuali informazioni aggiuntive
     * @param fasciaOraria fascia oraria ({@code "Pranzo"} o {@code "Cena"})
     * @param numeroPersone numero di persone
     */
    public Prenotazione(int idPrenotazione, int idCliente, int idRistorante, LocalDate data, Time ora,
                        String nominativo, String telefono, String infoAggiuntive, String fasciaOraria, int numeroPersone ) {
        this.idPrenotazione = idPrenotazione;
        this.idCliente = idCliente;
        this.idRistorante = idRistorante;
        this.data = data;
        this.ora = ora;
        this.nominativo = nominativo;
        this.telefono = telefono;
        this.infoAggiuntive = infoAggiuntive;
        this.fasciaOraria = fasciaOraria;
        this.numeroPersone = numeroPersone;
    }

    /**
     * Restituisce l'identificativo della prenotazione.
     *
     * @return identificativo della prenotazione
     */
    public int getIdPrenotazione() {
        return idPrenotazione;
    }

    /**
     * Imposta l'identificativo della prenotazione.
     *
     * @param idPrenotazione identificativo della prenotazione
     */
    public void setIdPrenotazione(int idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }

    /**
     * Restituisce l'identificativo del cliente associato alla prenotazione.
     *
     * @return identificativo del cliente
     */
    public int getIdCliente() {
        return idCliente;
    }

    /**
     * Imposta l'identificativo del cliente associato alla prenotazione.
     *
     * @param idCliente identificativo del cliente
     */
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    /**
     * Restituisce la data della prenotazione.
     *
     * @return data della prenotazione
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * Imposta la data della prenotazione.
     *
     * @param data data della prenotazione
     */
    public void setData(LocalDate data) {
        this.data = data;
    }

    /**
     * Restituisce l'identificativo del ristorante prenotato.
     *
     * @return identificativo del ristorante
     */
    public int getIdRistorante() {
        return idRistorante;
    }

    /**
     * Imposta l'identificativo del ristorante prenotato.
     *
     * @param idRistorante identificativo del ristorante
     */
    public void setIdRistorante(int idRistorante) {
        this.idRistorante = idRistorante;
    }

    /**
     * Restituisce l'orario della prenotazione.
     *
     * @return orario della prenotazione
     */
    public Time getOra() {
        return ora;
    }

    /**
     * Imposta l'orario della prenotazione.
     *
     * @param ora orario della prenotazione
     */
    public void setOra(Time ora) {
        this.ora = ora;
    }

    /**
     * Restituisce il nominativo di riferimento della prenotazione.
     *
     * @return nominativo della prenotazione
     */
    public String getNominativo() {
        return nominativo;
    }

    /**
     * Imposta il nominativo di riferimento della prenotazione.
     *
     * @param nominativo nominativo della prenotazione
     */
    public void setNominativo(String nominativo) {
        this.nominativo = nominativo;
    }

    /**
     * Restituisce il numero di telefono di contatto della prenotazione.
     *
     * @return numero di telefono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Imposta il numero di telefono di contatto della prenotazione.
     *
     * @param telefono numero di telefono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Restituisce le eventuali informazioni aggiuntive della prenotazione.
     *
     * @return informazioni aggiuntive, oppure {@code null} se non presenti
     */
    public String getInfoAggiuntive() {
        return infoAggiuntive;
    }

    /**
     * Imposta le eventuali informazioni aggiuntive della prenotazione.
     *
     * @param infoAggiuntive informazioni aggiuntive
     */
    public void setInfoAggiuntive(String infoAggiuntive) {
        this.infoAggiuntive = infoAggiuntive;
    }

    /**
     * Restituisce la fascia oraria della prenotazione.
     *
     * @return fascia oraria ({@code "Pranzo"} o {@code "Cena"})
     */
    public String getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * Imposta la fascia oraria della prenotazione.
     *
     * @param fasciaOraria fascia oraria ({@code "Pranzo"} o {@code "Cena"})
     */
    public void setFasciaOraria(String fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    /**
     * Restituisce il numero di persone della prenotazione.
     *
     * @return numero di persone
     */
    public int getNumeroPersone() {
        return numeroPersone;
    }

    /**
     * Imposta il numero di persone della prenotazione.
     *
     * @param numeroPersone numero di persone
     */
    public void setNumeroPersone(int numeroPersone) {
        this.numeroPersone = numeroPersone;
    }

    /**
     * Restituisce il nome del ristorante associato alla prenotazione.
     *
     * @return nome del ristorante
     */
    public String getNomeRistorante() {
        return nomeRistorante;
    }

    /**
     * Imposta il nome del ristorante associato alla prenotazione.
     *
     * @param nomeRistorante nome del ristorante
     */
    public void setNomeRistorante(String nomeRistorante) {
        this.nomeRistorante = nomeRistorante;
    }
}
