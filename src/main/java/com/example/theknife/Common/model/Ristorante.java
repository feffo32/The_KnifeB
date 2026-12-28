/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.model;

import java.io.Serializable;

/**
 * Modello serializzabile che rappresenta un ristorante,
 * completo di informazioni anagrafiche, geografiche, servizi, posti disponibili
 * e statistiche sulle recensioni.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class Ristorante implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Identificativo univoco del ristorante. */
    private int idRistorante;
    /** Identificativo del ristoratore proprietario. */
    private int idRistoratore;
    /** Nome del ristorante. */
    private String nome;
    /** Città in cui si trova il ristorante. */
    private String citta;
    /** Via o piazza del ristorante. */
    private String indirizzo;
    /** Numero civico del ristorante. */
    private String nCivico;
    /** Codice di avviamento postale (CAP). */
    private String cap;
    /** Latitudine geografica del ristorante. */
    private double latitudine;
    /** Longitudine geografica del ristorante. */
    private double longitudine;
    /** Indirizzo email di contatto del ristorante. */
    private String email;
    /** Numero di telefono del ristorante. */
    private String telefono;
    /** Indirizzo del sito web del ristorante. */
    private String websiteUrl;
    /** Descrizione del ristorante. */
    private String descrizione;
    /** Servizi offerti dal ristorante. */
    private String servizi;
    /** Numero di stelle assegnate al ristorante (da 1 a 5). */
    private Integer numeroStelle; // 1-5
    /** Fascia di prezzo del ristorante (da {@code €} a {@code €€€€}). */
    private String fasciaPrezzi;
    /** Tipologia di cucina offerta. */
    private String tipoCucina;
    /** Indica se il servizio di consegna a domicilio è disponibile. */
    private boolean delivery;
    /** Indica se la prenotazione online è disponibile. */
    private boolean prenotazioneOnline;
    /** Nazione o stato in cui si trova il ristorante. */
    private String stato;
    /** Numero massimo di posti disponibili per fascia oraria. */
    private int numPosti;
    /** Media delle valutazioni ricevute dalle recensioni. */
    private double mediaRecensioni ;
    /** Numero complessivo di recensioni ricevute. */
    private int numRecensioni ;

    /**
     * Crea un nuovo ristorante vuoto (costruttore vuoto).
     */
    public Ristorante() {
    }

    /**
     * Crea un nuovo ristorante inizializzandone tutti i campi.
     *
     * @param idRistorante identificativo univoco del ristorante
     * @param idRistoratore identificativo del ristoratore proprietario
     * @param nome nome del ristorante
     * @param citta città del ristorante
     * @param indirizzo indirizzo del ristorante
     * @param nCivico numero civico
     * @param cap codice di avviamento postale
     * @param latitudine latitudine geografica
     * @param longitudine longitudine geografica
     * @param email indirizzo email del ristorante
     * @param telefono numero di telefono
     * @param websiteUrl indirizzo del sito web
     * @param descrizione descrizione del locale
     * @param servizi servizi offerti
     * @param numeroStelle numero di stelle (da 1 a 5)
     * @param fasciaPrezzi fascia di prezzo (da {@code €} a {@code €€€€})
     * @param tipoCucina tipologia di cucina
     * @param delivery {@code true} se è disponibile il servizio delivery
     * @param prenotazioneOnline {@code true} se è disponibile la prenotazione online
     * @param stato nazione o stato
     * @param numPosti capienza massima di posti
     * @param mediaRecensioni media delle recensioni ricevute
     * @param numRecensioni numero totale delle recensioni ricevute
     */
    public Ristorante(int idRistorante, int idRistoratore, String nome, String citta, String indirizzo,
                      String nCivico, String cap, double latitudine, double longitudine, String email,
                      String telefono, String websiteUrl, String descrizione, String servizi,
                      Integer numeroStelle, String fasciaPrezzi, String tipoCucina, boolean delivery,
                      boolean prenotazioneOnline, String stato, int numPosti, double mediaRecensioni, int numRecensioni) {
        this.idRistorante = idRistorante;
        this.idRistoratore = idRistoratore;
        this.nome = nome;
        this.citta = citta;
        this.indirizzo = indirizzo;
        this.nCivico = nCivico;
        this.cap = cap;
        this.latitudine = latitudine;
        this.longitudine = longitudine;
        this.email = email;
        this.telefono = telefono;
        this.websiteUrl = websiteUrl;
        this.descrizione = descrizione;
        this.servizi = servizi;
        this.numeroStelle = numeroStelle;
        this.fasciaPrezzi = fasciaPrezzi;
        this.tipoCucina = tipoCucina;
        this.delivery = delivery;
        this.prenotazioneOnline = prenotazioneOnline;
        this.stato = stato;
        this.numPosti = numPosti;
        this.mediaRecensioni = mediaRecensioni;
        this.numRecensioni = numRecensioni;
    }

    /**
     * Restituisce l'identificativo del ristorante.
     *
     * @return identificativo del ristorante
     */
    public int getIdRistorante() {
        return idRistorante;
    }

    /**
     * Imposta l'identificativo del ristorante.
     *
     * @param idRistorante identificativo del ristorante
     */
    public void setIdRistorante(int idRistorante) {
        this.idRistorante = idRistorante;
    }

    /**
     * Restituisce l'identificativo del ristoratore proprietario.
     *
     * @return identificativo del ristoratore
     */
    public int getIdRistoratore() {
        return idRistoratore;
    }

    /**
     * Imposta l'identificativo del ristoratore proprietario.
     *
     * @param idRistoratore identificativo del ristoratore
     */
    public void setIdRistoratore(int idRistoratore) {
        this.idRistoratore = idRistoratore;
    }

    /**
     * Restituisce il nome del ristorante.
     *
     * @return nome del ristorante
     */
    public String getNome() {
        return nome;
    }

    /**
     * Imposta il nome del ristorante.
     *
     * @param nome nome del ristorante
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce la città del ristorante.
     *
     * @return città del ristorante
     */
    public String getCitta() {
        return citta;
    }

    /**
     * Imposta la città del ristorante.
     *
     * @param citta città del ristorante
     */
    public void setCitta(String citta) {
        this.citta = citta;
    }

    /**
     * Restituisce l'indirizzo del ristorante.
     *
     * @return indirizzo del ristorante
     */
    public String getIndirizzo() {
        return indirizzo;
    }

    /**
     * Imposta l'indirizzo del ristorante.
     *
     * @param indirizzo indirizzo del ristorante
     */
    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    /**
     * Restituisce il numero civico del ristorante.
     *
     * @return numero civico
     */
    public String getnCivico() {
        return nCivico;
    }

    /**
     * Imposta il numero civico del ristorante.
     *
     * @param nCivico numero civico
     */
    public void setnCivico(String nCivico) {
        this.nCivico = nCivico;
    }

    /**
     * Restituisce il codice di avviamento postale del ristorante.
     *
     * @return CAP del ristorante
     */
    public String getCap() {
        return cap;
    }

    /**
     * Imposta il codice di avviamento postale del ristorante.
     *
     * @param cap CAP del ristorante
     */
    public void setCap(String cap) {
        this.cap = cap;
    }

    /**
     * Restituisce la latitudine geografica del ristorante.
     *
     * @return latitudine
     */
    public double getLatitudine() {
        return latitudine;
    }

    /**
     * Imposta la latitudine geografica del ristorante.
     *
     * @param latitudine latitudine
     */
    public void setLatitudine(double latitudine) {
        this.latitudine = latitudine;
    }

    /**
     * Restituisce la longitudine geografica del ristorante.
     *
     * @return longitudine
     */
    public double getLongitudine() {
        return longitudine;
    }

    /**
     * Imposta la longitudine geografica del ristorante.
     *
     * @param longitudine longitudine
     */
    public void setLongitudine(double longitudine) {
        this.longitudine = longitudine;
    }

    /**
     * Restituisce l'indirizzo email del ristorante.
     *
     * @return email del ristorante
     */
    public String getEmail() {
        return email;
    }

    /**
     * Imposta l'indirizzo email del ristorante.
     *
     * @param email email del ristorante
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Restituisce il numero di telefono del ristorante.
     *
     * @return numero di telefono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Imposta il numero di telefono del ristorante.
     *
     * @param telefono numero di telefono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Restituisce l'URL del sito web del ristorante.
     *
     * @return URL del sito web
     */
    public String getWebsiteUrl() {
        return websiteUrl;
    }

    /**
     * Imposta l'URL del sito web del ristorante.
     *
     * @param websiteUrl URL del sito web
     */
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    /**
     * Restituisce la descrizione del ristorante.
     *
     * @return descrizione del ristorante
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * Imposta la descrizione del ristorante.
     *
     * @param descrizione descrizione del ristorante
     */
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    /**
     * Restituisce i servizi offerti dal ristorante.
     *
     * @return descrizione dei servizi
     */
    public String getServizi() {
        return servizi;
    }

    /**
     * Imposta i servizi offerti dal ristorante.
     *
     * @param servizi descrizione dei servizi
     */
    public void setServizi(String servizi) {
        this.servizi = servizi;
    }

    /**
     * Restituisce il numero di stelle assegnate al ristorante.
     *
     * @return numero di stelle (da 1 a 5)
     */
    public Integer getNumeroStelle() {
        return numeroStelle;
    }

    /**
     * Imposta il numero di stelle assegnate al ristorante.
     *
     * @param numeroStelle numero di stelle (da 1 a 5)
     */
    public void setNumeroStelle(Integer numeroStelle) {
        this.numeroStelle = numeroStelle;
    }

    /**
     * Restituisce la fascia di prezzo del ristorante.
     *
     * @return fascia di prezzo (da {@code €} a {@code €€€€})
     */
    public String getFasciaPrezzi() {
        return fasciaPrezzi;
    }

    /**
     * Imposta la fascia di prezzo del ristorante.
     *
     * @param fasciaPrezzi fascia di prezzo (da {@code €} a {@code €€€€})
     */
    public void setFasciaPrezzi(String fasciaPrezzi) {
        this.fasciaPrezzi = fasciaPrezzi;
    }

    /**
     * Restituisce la tipologia di cucina del ristorante.
     *
     * @return tipo di cucina
     */
    public String getTipoCucina() {
        return tipoCucina;
    }

    /**
     * Imposta la tipologia di cucina del ristorante.
     *
     * @param tipoCucina tipo di cucina
     */
    public void setTipoCucina(String tipoCucina) {
        this.tipoCucina = tipoCucina;
    }

    /**
     * Indica se il ristorante offre il servizio di delivery.
     *
     * @return {@code true} se il delivery è disponibile, {@code false} altrimenti
     */
    public boolean isDelivery() {
        return delivery;
    }

    /**
     * Imposta la disponibilità del servizio di delivery.
     *
     * @param delivery {@code true} se il delivery è disponibile
     */
    public void setDelivery(boolean delivery) {
        this.delivery = delivery;
    }

    /**
     * Indica se il ristorante offre la prenotazione online.
     *
     * @return {@code true} se la prenotazione online è disponibile, {@code false} altrimenti
     */
    public boolean isPrenotazioneOnline() {
        return prenotazioneOnline;
    }

    /**
     * Imposta la disponibilità della prenotazione online.
     *
     * @param prenotazioneOnline {@code true} se la prenotazione online è disponibile
     */
    public void setPrenotazioneOnline(boolean prenotazioneOnline) {
        this.prenotazioneOnline = prenotazioneOnline;
    }

    /**
     * Restituisce la nazione o lo stato in cui si trova il ristorante.
     *
     * @return nazione o stato
     */
    public String getStato() {
        return stato;
    }

    /**
     * Imposta la nazione o lo stato in cui si trova il ristorante.
     *
     * @param stato nazione o stato
     */
    public void setStato(String stato) {
        this.stato = stato;
    }

    /**
     * Restituisce la media delle valutazioni ricevute dalle recensioni.
     *
     * @return media delle recensioni
     */
    public double getMediaRecensioni() {
        return mediaRecensioni;
    }

    /**
     * Imposta la media delle valutazioni ricevute dalle recensioni.
     *
     * @param mediaRecensioni media delle recensioni
     */
    public void setMediaRecensioni(double mediaRecensioni) {
        this.mediaRecensioni = mediaRecensioni;
    }

    /**
     * Restituisce il numero totale di recensioni ricevute dal ristorante.
     *
     * @return numero di recensioni
     */
    public int getNumRecensioni() {
        return numRecensioni;
    }

    /**
     * Imposta il numero totale di recensioni ricevute dal ristorante.
     *
     * @param numRecensioni numero di recensioni
     */
    public void setNumRecensioni(int numRecensioni) {
        this.numRecensioni = numRecensioni;
    }

    /**
     * Restituisce la capienza massima di posti del ristorante.
     *
     * @return numero di posti disponibili
     */
    public int getNumPosti() {
        return numPosti;
    }

    /**
     * Imposta la capienza massima di posti del ristorante.
     *
     * @param numPosti numero di posti disponibili
     */
    public void setNumPosti(int numPosti) {
        this.numPosti = numPosti;
    }
}
