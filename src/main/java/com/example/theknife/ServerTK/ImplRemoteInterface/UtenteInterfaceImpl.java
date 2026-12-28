/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.*;
import com.example.theknife.Common.interfaces.UtenteInterface;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.Common.model.Utente;
import com.example.theknife.ServerTK.database.dao.implDAO.AddPrefDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.RistoranteDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.UtenteDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.AddPrefDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.UtenteDAO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

/**
 * Implementazione remota del servizio comune a tutti gli utenti ({@link UtenteInterface}).
 * Espone le operazioni di gestione profilo, preferiti, ricerca ristoranti e lettura recensioni,
 * tramite i metodi delle classi DAO.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class UtenteInterfaceImpl extends UnicastRemoteObject implements UtenteInterface {

    private static final long serialVersionUID = 1L;
    /** DAO per la gestione degli utenti. */
    private final UtenteDAO utenteDAO;
    /** DAO per la gestione dei preferiti. */
    private final AddPrefDAO addPrefDAO;
    /** DAO per la ricerca e gestione dei ristoranti. */
    private final RistoranteDAO ristoranteDAO;
    /** DAO per la gestione delle recensioni. */
    private final RecensioneDAO recensioneDAO;

    /**
     * Crea ed esporta il servizio remoto utente inizializzando i relativi DAO.
     *
     * @throws RemoteException in caso di errore nell'esportazione dell'oggetto RMI
     */
    public UtenteInterfaceImpl() throws RemoteException {
        super();
        this.addPrefDAO = new AddPrefDAOImpl();
        this.utenteDAO = new UtenteDAOImpl();
        this.ristoranteDAO = new RistoranteDAOImpl();
        this.recensioneDAO = new RecensioneDAOImpl();
    }

    /**
     * Aggiorna i dati del profilo di un utente registrato.
     *
     * @param utente utente con i dati aggiornati
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se i nuovi dati non possono essere salvati (es. email o username duplicati)
     */
    @Override
    public void modificaUte(Utente utente) throws RemoteException, ModificaException {
        try {
            if (!utenteDAO.modificaUte(utente)) {
                throw new ModificaException("Impossibile modificare i dati dell'utente.");
            }
        } catch (RuntimeException e) {
            e.printStackTrace(); // Log completo su serverTK
            throw new RemoteException("Errore interno del server durante la modifica utente");
        }
    }

    /**
     * Verifica se la password fornita corrisponde a quella salvata per l'utente.
     *
     * @param username nome utente
     * @param password password in chiaro da verificare
     * @return {@code true} se la password è corretta, {@code false} altrimenti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public boolean verificaPassword(String username, String password) throws RemoteException {
            try {
                if(!utenteDAO.verificaPassword(username, password)){
                    return false;
                } else return true;

            } catch (RuntimeException e) {
                e.printStackTrace();
                throw new RemoteException("Errore interno del server durante la verifica password");
            }
    }

    /**
     * Aggiunge un ristorante ai preferiti dell'utente indicato.
     *
     * @param ristorante ristorante da aggiungere ai preferiti
     * @param IdUte identificativo dell'utente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se il ristorante non può essere aggiunto ai preferiti
     */
    @Override
    public void addPrefe(Ristorante ristorante, int IdUte) throws RemoteException, InsertException {
        try{
            if(!addPrefDAO.addPrefe(ristorante,IdUte)){
                throw new InsertException("Impossibile aggiungere ai preferiti il ristorante");
            }
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'aggiunta del ristorante preferito");
        }
    }

    /**
     * Rimuove un ristorante dai preferiti dell'utente indicato.
     *
     * @param ristorante ristorante da rimuovere dai preferiti
     * @param idUte identificativo dell'utente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se il ristorante non può essere rimosso dai preferiti
     */
    @Override
    public void removePrefe(Ristorante ristorante, int idUte) throws RemoteException, DeleteException {
        try{
            if(!addPrefDAO.removePrefe(ristorante, idUte)){
                throw new DeleteException("Impossibile rimuovere dai preferiti il ristorante");
            }
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione del ristorante preferito");
        }
    }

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
    @Override
    public List<Ristorante> cercaRistorante(String luogo, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) throws RemoteException {
        try{
            return ristoranteDAO.cercaRistorante(luogo, tipoCucina, fasciaPrezzo, delivery, bookOnline, mediaStelleMin);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca del ristorante");
        }
    }

    /**
     * Restituisce i 10 ristoranti con la valutazione media più alta.
     *
     * @return lista dei migliori 10 ristoranti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Ristorante> cercaTop10() throws RemoteException {
        try{
            return ristoranteDAO.cercaTop10();
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca dei top 10 ristoranti");
        }
    }

    /**
     * Restituisce la lista dei ristoranti preferiti dell'utente.
     *
     * @param IdUte identificativo dell'utente
     * @return lista dei ristoranti preferiti
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Ristorante> prefUte(int IdUte) throws RemoteException {
        try{
            return addPrefDAO.prefUte(IdUte);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca dei ristoranti preferiti");
        }
    }

    /**
     * Recupera tutte le recensioni associate a un ristorante.
     *
     * @param ristorante ristorante di cui consultare le recensioni
     * @return lista delle recensioni del ristorante
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Recensione> visualizzaRecensioneByRistorante(Ristorante ristorante) throws RemoteException {
        try{
            return recensioneDAO.visualizzaRecensioneByRistorante(ristorante);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la visualizzazione delle recensioni");
        }
    }

    /**
     * Recupera i dati aggiornati del profilo di un utente.
     *
     * @param idUtente identificativo dell'utente
     * @return dati dell'utente trovato
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws RiepilogoUtenteException se l'utente richiesto non esiste
     */
    @Override
    public Utente riepilogoUtente(int idUtente) throws RemoteException, RiepilogoUtenteException {
        try{
            Utente ute = utenteDAO.riepilogoUtente(idUtente);
            if(ute == null){
                throw new RiepilogoUtenteException("Impossibile visualizzare i dati dell'utente");
            }
            return ute;
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il riepilogo utente");
        }
    }
}
