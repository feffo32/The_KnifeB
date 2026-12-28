/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.*;
import com.example.theknife.Common.interfaces.ClienteInterface;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.ServerTK.database.dao.implDAO.PrenotazioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.PrenotazioneDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;

import java.rmi.RemoteException;
import java.util.List;

/**
 * Implementazione remota del servizio dedicato ai clienti ({@link ClienteInterface}).
 * Estende le funzionalità base utente con la gestione di recensioni e prenotazioni, tramite i metodi delle classi DAO.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ClienteInterfaceImpl extends UtenteInterfaceImpl  implements ClienteInterface {
    private static final long serialVersionUID = 1L;
    /** DAO per la gestione delle recensioni. */
    private final RecensioneDAO recensioneDAO;
    /** DAO per la gestione delle prenotazioni. */
    private final PrenotazioneDAO prenotazioneDAO;

    /**
     * Crea ed esporta il servizio remoto cliente inizializzando i relativi DAO.
     *
     * @throws RemoteException in caso di errore nell'esportazione dell'oggetto RMI
     */
    public ClienteInterfaceImpl() throws RemoteException {
        super();
        this.recensioneDAO = new RecensioneDAOImpl();
        this.prenotazioneDAO = new PrenotazioneDAOImpl();
    }

    /**
     * Inserisce una nuova recensione per un ristorante.
     *
     * @param newRecensione recensione da pubblicare
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se il cliente ha già recensito il ristorante o l'inserimento fallisce
     */
    @Override
    public void aggiungiRecensione(Recensione newRecensione) throws RemoteException, InsertException {
        try{
            if(!recensioneDAO.aggiungiRecensione(newRecensione)){
                throw new InsertException("Impossibile aggiungere la recensione");
            }
        }catch(MaxNumRecensioniException e){
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'aggiunta recensione");
        }

    }

    /**
     * Elimina una recensione precedentemente inserita dal cliente.
     *
     * @param recensione recensione da rimuovere
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la recensione non può essere eliminata
     */
    @Override
    public void removeRecensione(Recensione recensione) throws RemoteException, DeleteException {
        try{
            if(!recensioneDAO.removeRecensione(recensione)) {
                throw new DeleteException("Impossibile rimuovere la recensione");
            }
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione della recensione");
        }
    }

    /**
     * Modifica il testo e/o la valutazione di una recensione del cliente.
     *
     * @param rec recensione da aggiornare
     * @param testoRecensione nuovo testo del commento
     * @param valutazione nuova valutazione in stelle da 1 a 5
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la modifica non va a buon fine
     */
    @Override
    public void modificaRecensione(Recensione rec, String testoRecensione, Integer valutazione) throws RemoteException, ModificaException {
        try{
            if(!recensioneDAO.modificaRecensione(rec,testoRecensione,valutazione)){
                throw new ModificaException("Impossibile modificare la recensione");
            }
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della recensione");
        }
    }

    /**
     * Crea una nuova prenotazione per un ristorante.
     *
     * @param prenotazione dati della prenotazione richiesta
     * @return {@code true} se la prenotazione è confermata
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se i posti non sono sufficienti o esiste già una prenotazione nella stessa fascia
     */
    @Override
    public boolean prenota(Prenotazione prenotazione) throws RemoteException, InsertException {
        try{
            if(!prenotazioneDAO.prenota(prenotazione)){
                throw new InsertException("Impossibile prenotare il ristorante");
            }
            return true;
        } catch (PrenotaException e) {
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la prenotazione");
        }
    }

    /**
     * Annulla una prenotazione esistente del cliente.
     *
     * @param prenotazione prenotazione da annullare
     * @return {@code true} se l'annullamento ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la prenotazione non può essere annullata
     */
    @Override
    public boolean annullaPrenotazione(Prenotazione prenotazione) throws RemoteException, DeleteException {
        try{
            if(!prenotazioneDAO.annullaPrenotazione(prenotazione)){
                throw new DeleteException("Impossibile annullare la prenotazione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'annullamento della prenotazione");
        }
    }

    /**
     * Modifica una prenotazione esistente del cliente.
     *
     * @param prenotazione prenotazione originale
     * @param newPrenotazione nuovi dati della prenotazione
     * @return {@code true} se la modifica ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la prenotazione non può essere aggiornata
     * @throws InsertException se non ci sono posti sufficienti o c'è conflitto con un'altra prenotazione
     */
    @Override
    public boolean modificaPrenotazione(Prenotazione prenotazione, Prenotazione newPrenotazione) throws RemoteException, ModificaException, InsertException {
        try{
            if(!prenotazioneDAO.modificaPrenotazione(prenotazione,newPrenotazione)){
                throw new ModificaException("Impossibile modificare la prenotazione");
            }
            return true;
        } catch (PrenotaException e) {
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della prenotazione");
        }
    }

    /**
     * Recupera tutte le prenotazioni effettuate dal cliente indicato.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle prenotazioni del cliente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente) throws RemoteException {
        try {
            return prenotazioneDAO.visualizzaPrenotazioniByCliente(idCliente);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle prenotazioni");
        }
    }

    /**
     * Recupera tutte le recensioni scritte dal cliente indicato.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle recensioni del cliente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Recensione> visualizzaRecensioniByCliente(int idCliente) throws RemoteException {
        try {
            return recensioneDAO.visualizzaRecensioniByCliente(idCliente);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle recensioni del cliente");
        }
    }

}
