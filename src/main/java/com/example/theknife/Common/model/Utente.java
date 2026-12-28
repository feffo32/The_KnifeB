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
 * Modello serializzabile che rappresenta un utente registrato
 * con ruolo {@code Cliente} oppure {@code Ristoratore}.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class Utente implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identificativo univoco dell'utente. */
    private int idUtente;
    /** Nome dell'utente. */
    private String nome;
    /** Cognome dell'utente. */
    private String cognome;
    /** Indirizzo email univoco dell'utente. */
    private String email;
    /** Password dell'utente (cifrata con BCrypt sul database). */
    private String password;
    /** Username univoco per l'accesso alla piattaforma. */
    private String username;
    /** Data di nascita dell'utente. */
    private LocalDate dataNascita; // Il tipo LocalDate rappresenta solo giorno/mese/anno
    /** Numero di telefono dell'utente. */
    private String telefono;
    /** Città dell'utente. */
    private String citta;
    /** Nazione o stato dell'utente. */
    private String stato;
    /** Via o piazza dell'utente. */
    private String indirizzo;
    /** Numero civico del utente. */
    private String nCivico;
    /** Codice di avviamento postale (CAP). */
    private String cap;
    /** Ruolo applicativo dell'utente ({@code "Cliente"} o {@code "Ristoratore"}). */
    private String ruolo;

    /**
     * Crea un nuovo utente vuoto (costruttore vuoto).
     */
    public Utente (){}

    /**
     * Crea un nuovo utente inizializzandone i dati anagrafici, di domicilio,
     * le credenziali di accesso e il ruolo applicativo.
     *
     * @param ruolo ruolo dell'utente ({@code "Cliente"} o {@code "Ristoratore"})
     * @param cap codice di avviamento postale del domicilio
     * @param nCivico numero civico del domicilio
     * @param indirizzo indirizzo del domicilio
     * @param stato nazione o stato di domicilio
     * @param citta città di domicilio
     * @param dataNascita data di nascita
     * @param telefono numero di telefono
     * @param username nome utente univoco
     * @param password password (cifrata o in chiaro a seconda del contesto)
     * @param email indirizzo email univoco
     * @param cognome cognome dell'utente
     * @param nome nome dell'utente
     */
    public Utente(String ruolo, String cap, String nCivico, String indirizzo, String stato, String citta, LocalDate dataNascita, String telefono,
                  String username, String password, String email, String cognome, String nome) {
        this.ruolo = ruolo;
        this.cap = cap;
        this.nCivico = nCivico;
        this.indirizzo = indirizzo;
        this.stato = stato;
        this.citta = citta;
        this.dataNascita = dataNascita;
        this.telefono = telefono;
        this.username = username;
        this.password = password;
        this.email = email;
        this.cognome = cognome;
        this.nome = nome;
    }

    /**
     * Restituisce l'identificativo dell'utente.
     *
     * @return identificativo dell'utente
     */
    public int getIdUtente() {
        return idUtente;
    }

    /**
     * Restituisce il nome dell'utente.
     *
     * @return nome dell'utente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Restituisce il cognome dell'utente.
     *
     * @return cognome dell'utente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Restituisce l'indirizzo email dell'utente.
     *
     * @return indirizzo email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Restituisce la password dell'utente.
     *
     * @return password dell'utente
     */
    public String getPassword() {
        return password;
    }

    /**
     * Restituisce lo username dell'utente.
     *
     * @return username dell'utente
     */
    public String getUsername() {
        return username;
    }

    /**
     * Restituisce la data di nascita dell'utente.
     *
     * @return data di nascita
     */
    public LocalDate getDataNascita() {
        return dataNascita;
    }

    /**
     * Restituisce il numero di telefono dell'utente.
     *
     * @return numero di telefono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Restituisce la città di domicilio dell'utente.
     *
     * @return città di domicilio
     */
    public String getCitta() {
        return citta;
    }

    /**
     * Restituisce la nazione o lo stato di domicilio dell'utente.
     *
     * @return nazione o stato di domicilio
     */
    public String getStato() {
        return stato;
    }

    /**
     * Restituisce l'indirizzo di domicilio dell'utente.
     *
     * @return indirizzo di domicilio
     */
    public String getIndirizzo() {
        return indirizzo;
    }

    /**
     * Restituisce il numero civico del domicilio.
     *
     * @return numero civico
     */
    public String getnCivico() {
        return nCivico;
    }

    /**
     * Restituisce il codice di avviamento postale del domicilio.
     *
     * @return CAP del domicilio
     */
    public String getCap() {
        return cap;
    }

    /**
     * Restituisce il ruolo applicativo dell'utente.
     *
     * @return ruolo ({@code "Cliente"} o {@code "Ristoratore"})
     */
    public String getRuolo() {
        return ruolo;
    }

    /**
     * Imposta l'identificativo dell'utente.
     *
     * @param idUtente identificativo dell'utente
     */
    public void setIdUtente(int idUtente) {
        this.idUtente = idUtente;
    }

    /**
     * Imposta il nome dell'utente.
     *
     * @param nome nome dell'utente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Imposta il cognome dell'utente.
     *
     * @param cognome cognome dell'utente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * Imposta l'indirizzo email dell'utente.
     *
     * @param email indirizzo email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Imposta lo username dell'utente.
     *
     * @param username nome utente
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Imposta la password dell'utente.
     *
     * @param password password dell'utente
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Imposta la data di nascita dell'utente.
     *
     * @param dataNascita data di nascita
     */
    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    /**
     * Imposta il numero di telefono dell'utente.
     *
     * @param telefono numero di telefono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Imposta la città di domicilio dell'utente.
     *
     * @param citta città di domicilio
     */
    public void setCitta(String citta) {
        this.citta = citta;
    }

    /**
     * Imposta la nazione o lo stato di domicilio dell'utente.
     *
     * @param stato nazione o stato di domicilio
     */
    public void setStato(String stato) {
        this.stato = stato;
    }

    /**
     * Imposta l'indirizzo di domicilio dell'utente.
     *
     * @param indirizzo indirizzo di domicilio
     */
    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    /**
     * Imposta il numero civico del domicilio.
     *
     * @param nCivico numero civico
     */
    public void setnCivico(String nCivico) {
        this.nCivico = nCivico;
    }

    /**
     * Imposta il codice di avviamento postale del domicilio.
     *
     * @param cap CAP del domicilio
     */
    public void setCap(String cap) {
        this.cap = cap;
    }

    /**
     * Imposta il ruolo applicativo dell'utente.
     *
     * @param ruolo ruolo ({@code "Cliente"} o {@code "Ristoratore"})
     */
    public void setRuolo(String ruolo) {
        this.ruolo = ruolo;
    }
}
