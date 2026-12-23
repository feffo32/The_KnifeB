package com.example.theknife.ClientTK.Servizi;

import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;

public class SessionManager {

    private static SessionManager instance;

    // stato utente
    private Utente utenteLoggato;

    // oggetti chiamate RMI
    private Ristorante ristoranteSelezionato;
    private Recensione recensioneSelezionata;
    private Prenotazione prenotazioneSelezionata;

    // campi statici
    public static Integer idRist = null;
    public static int idScelta = 0;
    public static int idRecensione = 0;

    public static int counter;
    public static int counter1;
    public static int counter2;
    public static int pagina;

    public static String luogoNomeStatico = "";
    public static String tipoCucinaStatico = "";
    public static String prezzoStatico = "";
    public static Boolean deliveryStatico = null;
    public static Boolean bookingStatico = null;
    public static Double mediaStelleStatico = null;
    public static int menu;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(Utente utente) {
        this.utenteLoggato = utente;
    }

    public void logout() {
        this.utenteLoggato = null;
        clearSelezioni();
        resetFiltriRicerca();
    }

    public void clearSelezioni() {
        this.ristoranteSelezionato = null;
        this.recensioneSelezionata = null;
        this.prenotazioneSelezionata = null;
        idRist = null;
        idRecensione = 0;
    }

    public void resetFiltriRicerca() {
        luogoNomeStatico = "";
        tipoCucinaStatico = "";
        prezzoStatico = "";
        deliveryStatico = null;
        bookingStatico = null;
        mediaStelleStatico = null;
        counter = 0;
        counter1 = 0;
        counter2 = 0;
    }

    public boolean isLoggedIn() {
        return utenteLoggato != null;
    }

    public boolean isCliente() {
        return utenteLoggato != null && "Cliente".equalsIgnoreCase(utenteLoggato.getRuolo());
    }

    public boolean isRistoratore() {
        return utenteLoggato != null && "Ristoratore".equalsIgnoreCase(utenteLoggato.getRuolo());
    }


    public Utente getUtenteLoggato() {
        return utenteLoggato;
    }

    public void setUtenteLoggato(Utente utente) {
        this.utenteLoggato = utente;
    }

    public String getUsername() {
        return utenteLoggato != null ? utenteLoggato.getUsername() : null;
    }

    public int getUserId() {
        return utenteLoggato != null ? utenteLoggato.getIdUtente() : 0;
    }

    public String getRuolo() {
        return utenteLoggato != null ? utenteLoggato.getRuolo() : null;
    }


    public Ristorante getRistoranteSelezionato() {
        return ristoranteSelezionato;
    }

    public void setRistoranteSelezionato(Ristorante ristorante) {
        this.ristoranteSelezionato = ristorante;
        idRist = (ristorante != null) ? ristorante.getIdRistorante() : null;
    }

    public Recensione getRecensioneSelezionata() {
        return recensioneSelezionata;
    }

    public void setRecensioneSelezionata(Recensione recensione) {
        this.recensioneSelezionata = recensione;
        idRecensione = (recensione != null) ? recensione.getIdRecensione() : 0;
    }

    public Prenotazione getPrenotazioneSelezionata() {
        return prenotazioneSelezionata;
    }

    public void setPrenotazioneSelezionata(Prenotazione prenotazione) {
        this.prenotazioneSelezionata = prenotazione;
    }
}