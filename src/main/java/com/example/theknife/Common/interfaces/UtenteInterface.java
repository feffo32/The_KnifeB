/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.interfaces;

import com.example.theknife.Exceptions.*;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interfaccia remota RMI che espone le funzionalità comuni a tutti gli utenti:
 * gestione profilo, preferiti, ricerca ristoranti e consultazione recensioni.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface UtenteInterface extends Remote {

    /**
     * Aggiorna i dati del profilo di un utente registrato.
     *
     * @param utente utente con i dati aggiornati
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se i nuovi dati non possono essere salvati (es. email o username duplicati)
     */
    public void modificaUte (Utente utente) throws RemoteException, ModificaException;

    /**
     * Verifica se la password fornita corrisponde a quella salvata per l'utente.
     *
     * @param username nome utente
     * @param password password in chiaro da verificare
     * @return {@code true} se la password è corretta, {@code false} altrimenti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public boolean verificaPassword (String username, String password) throws RemoteException;

    /**
     * Aggiunge un ristorante ai preferiti dell'utente indicato.
     *
     * @param ristorante ristorante da aggiungere ai preferiti
     * @param IdUte identificativo dell'utente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se il ristorante non può essere aggiunto ai preferiti
     */
    public void  addPrefe (Ristorante ristorante, int IdUte) throws RemoteException, InsertException;

    /**
     * Rimuove un ristorante dai preferiti dell'utente indicato.
     *
     * @param ristorante ristorante da rimuovere dai preferiti
     * @param IdUte identificativo dell'utente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se il ristorante non può essere rimosso dai preferiti
     */
    public void  removePrefe (Ristorante ristorante, int IdUte) throws RemoteException, DeleteException;

    /**
     * Esegue la ricerca dei ristoranti combinando i filtri opzionali selezionati.
     *
     * @param luogo città, indirizzo o nome del ristorante
     * @param tipoCucina tipologia di cucina
     * @param fasciaPrezzo fascia di prezzo (da {@code €} a {@code €€€€})
     * @param delivery disponibilità del servizio delivery
     * @param bookOnline disponibilità della prenotazione online
     * @param mediaStelleMin soglia minima della valutazione media
     * @return lista dei ristoranti che soddisfano i criteri
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Ristorante> cercaRistorante (String luogo, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) throws RemoteException;

    /**
     * Restituisce i 10 ristoranti con la valutazione media più alta.
     *
     * @return lista dei migliori 10 ristoranti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Ristorante> cercaTop10 () throws RemoteException;

    /**
     * Restituisce la lista dei ristoranti preferiti dell'utente.
     *
     * @param IdUte identificativo dell'utente
     * @return lista dei ristoranti preferiti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Ristorante> prefUte (int IdUte) throws RemoteException;

    /**
     * Recupera tutte le recensioni associate a un ristorante.
     *
     * @param ristorante ristorante di cui consultare le recensioni
     * @return lista delle recensioni del ristorante
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Recensione> visualizzaRecensioneByRistorante (Ristorante ristorante) throws RemoteException;

    /**
     * Recupera i dati aggiornati del profilo di un utente.
     *
     * @param idUtente identificativo dell'utente
     * @return dati dell'utente trovato
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws RiepilogoUtenteException se l'utente richiesto non esiste
     */
    public Utente riepilogoUtente (int idUtente) throws RemoteException, RiepilogoUtenteException;

}

