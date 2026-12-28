/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Servizi;

import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;

/**
 * Gestore singleton (ovvero che di questa classe può esistere una sola istanza)
 * dello stato della sessione lato client.
 * Mantiene l'utente autenticato, gli elementi correntemente selezionati (ristorante,
 * recensione, prenotazione) e lo stato di navigazione e dei filtri di ricerca tra le schermate.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class SessionManager {

    // Unica istanza di SessionManager, essendo static istance appartiene alla classe e non ai singoli
    // oggetti creati. Questo permette di condividere a tutte le classi un'unica istanza.
    private static SessionManager instance;

    // stato utente
    private Utente utenteLoggato;

    // oggetti chiamate RMI
    private Ristorante ristoranteSelezionato;
    private Recensione recensioneSelezionata;
    private Prenotazione prenotazioneSelezionata;

    /** Identificativo del ristorante correntemente selezionato. */
    public static Integer idRist = null;
    /** Codice dell'operazione di modifica selezionata nei popup di profilo o ristorante. */
    public static int idScelta = 0;
    /** Identificativo della recensione correntemente selezionata. */
    public static int idRecensione = 0;

    /** Flag di ripristino dei filtri di ricerca per la schermata iniziale Guest. */
    public static int counter;
    /** Flag di ripristino dei filtri di ricerca per la dashboard Ristoratore. */
    public static int counter1;
    /** Flag di ripristino dei filtri di ricerca per la dashboard Cliente. */
    public static int counter2;
    /** Identificativo della sezione attiva (0 = Guest, 1 = Ristoratore, 2 = Cliente). */
    public static int pagina;

    /** Ultimo filtro luogo o nome ristorante applicato nella ricerca. */
    public static String luogoNomeStatico = "";
    /** Ultimo filtro tipologia di cucina applicato nella ricerca. */
    public static String tipoCucinaStatico = "";
    /** Ultimo filtro fascia di prezzo applicato nella ricerca. */
    public static String prezzoStatico = "";
    /** Ultimo filtro delivery applicato nella ricerca. */
    public static Boolean deliveryStatico = null;
    /** Ultimo filtro prenotazione online applicato nella ricerca. */
    public static Boolean bookingStatico = null;
    /** Ultima soglia minima di media stelle applicata nella ricerca. */
    public static Double mediaStelleStatico = null;
    /** Flag che indica se si sta navigando dalla schermata preferiti (1) o dalla dashboard (0). */
    public static int menu;

    /**
     * Costruttore privato per garantire il pattern Singleton, così solo in SessionManager
     * si può creare un'istanza di SessionManager.
     */
    private SessionManager() {
    }

    /**
     * Restituisce l'unica istanza condivisa di {@link SessionManager}.
     * Se è la prima volta che il metodo viene chiamato viene creata l'istanza,
     * altrimenti ritorna l'istanza che già esiste.
     *
     * @return istanza singleton del gestore di sessione
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Registra nella sessione l'utente che ha effettuato il login.
     *
     * @param utente utente autenticato
     */
    public void login(Utente utente) {
        this.utenteLoggato = utente;
    }

    /**
     * Termina la sessione corrente rimuovendo utente loggato, selezioni e filtri salvati.
     */
    public void logout() {
        this.utenteLoggato = null;
        clearSelezioni();
        resetFiltriRicerca();
    }

    /**
     * Azzera il ristorante, la recensione e la prenotazione correntemente selezionati.
     */
    public void clearSelezioni() {
        this.ristoranteSelezionato = null;
        this.recensioneSelezionata = null;
        this.prenotazioneSelezionata = null;
        idRist = null;
        idRecensione = 0;
    }

    /**
     * Ripristina tutti i filtri di ricerca e i relativi flag di navigazione ai valori iniziali.
     */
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

    /**
     * Indica se esiste un utente attualmente autenticato nella sessione.
     *
     * @return {@code true} se un utente è loggato, {@code false} in modalità Guest
     */
    public boolean isLoggedIn() {
        return utenteLoggato != null;
    }

    /**
     * Verifica se l'utente loggato ha ruolo Cliente.
     *
     * @return {@code true} se l'utente è un cliente autenticato, {@code false} altrimenti
     */
    public boolean isCliente() {
        return utenteLoggato != null && "Cliente".equalsIgnoreCase(utenteLoggato.getRuolo());
    }

    /**
     * Verifica se l'utente loggato ha ruolo Ristoratore.
     *
     * @return {@code true} se l'utente è un ristoratore autenticato, {@code false} altrimenti
     */
    public boolean isRistoratore() {
        return utenteLoggato != null && "Ristoratore".equalsIgnoreCase(utenteLoggato.getRuolo());
    }

    /**
     * Restituisce l'utente attualmente loggato.
     *
     * @return utente loggato, oppure {@code null} se non autenticato
     */
    public Utente getUtenteLoggato() {
        return utenteLoggato;
    }

    /**
     * Aggiorna i dati dell'utente loggato nella sessione.
     *
     * @param utente nuovo oggetto {@link Utente} da salvare in sessione
     */
    public void setUtenteLoggato(Utente utente) {
        this.utenteLoggato = utente;
    }

    /**
     * Restituisce lo username dell'utente loggato.
     *
     * @return username dell'utente, oppure {@code null} se non autenticato
     */
    public String getUsername() {
        return utenteLoggato != null ? utenteLoggato.getUsername() : null;
    }

    /**
     * Restituisce l'identificativo dell'utente loggato.
     *
     * @return ID utente, oppure {@code 0} se non autenticato
     */
    public int getUserId() {
        return utenteLoggato != null ? utenteLoggato.getIdUtente() : 0;
    }

    /**
     * Restituisce il ruolo dell'utente loggato.
     *
     * @return ruolo dell'utente ("Cliente" o "Ristoratore"), oppure {@code null} se non autenticato
     */
    public String getRuolo() {
        return utenteLoggato != null ? utenteLoggato.getRuolo() : null;
    }

    /**
     * Restituisce il ristorante attualmente selezionato.
     *
     * @return ristorante selezionato, oppure {@code null}
     */
    public Ristorante getRistoranteSelezionato() {
        return ristoranteSelezionato;
    }

    /**
     * Imposta il ristorante correntemente selezionato e ne aggiorna l'identificativo statico.
     *
     * @param ristorante ristorante selezionato (può essere {@code null})
     */
    public void setRistoranteSelezionato(Ristorante ristorante) {
        this.ristoranteSelezionato = ristorante;
        idRist = (ristorante != null) ? ristorante.getIdRistorante() : null;
    }

    /**
     * Restituisce la recensione attualmente selezionata.
     *
     * @return recensione selezionata, oppure {@code null}
     */
    public Recensione getRecensioneSelezionata() {
        return recensioneSelezionata;
    }

    /**
     * Imposta la recensione correntemente selezionata e ne aggiorna l'identificativo statico.
     *
     * @param recensione recensione selezionata (può essere {@code null})
     */
    public void setRecensioneSelezionata(Recensione recensione) {
        this.recensioneSelezionata = recensione;
        idRecensione = (recensione != null) ? recensione.getIdRecensione() : 0;
    }

    /**
     * Restituisce la prenotazione attualmente selezionata.
     *
     * @return prenotazione selezionata, oppure {@code null}
     */
    public Prenotazione getPrenotazioneSelezionata() {
        return prenotazioneSelezionata;
    }

    /**
     * Imposta la prenotazione correntemente selezionata.
     *
     * @param prenotazione prenotazione selezionata (può essere {@code null})
     */
    public void setPrenotazioneSelezionata(Prenotazione prenotazione) {
        this.prenotazioneSelezionata = prenotazione;
    }
}