/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.interfaces;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;

import java.rmi.RemoteException;
import java.util.List;

/**
 * Interfaccia remota RMI dedicata ai clienti registrati.
 * Estende {@link UtenteInterface} con le operazioni su recensioni e prenotazioni.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface ClienteInterface extends UtenteInterface {

    /**
     * Inserisce una nuova recensione per un ristorante.
     *
     * @param newRecensione recensione da pubblicare
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se il cliente ha già recensito il ristorante o l'inserimento fallisce
     */
    public void aggiungiRecensione (Recensione newRecensione) throws RemoteException, InsertException;

    /**
     * Elimina una recensione precedentemente inserita dal cliente.
     *
     * @param recensione recensione da rimuovere
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la recensione non può essere eliminata
     */
    public void removeRecensione (Recensione recensione) throws RemoteException, DeleteException;

    /**
     * Modifica il testo e/o la valutazione di una recensione del cliente.
     *
     * @param recensione recensione da aggiornare
     * @param testoRecensione nuovo testo del commento
     * @param valutazione nuova valutazione in stelle da 1 a 5
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la modifica non va a buon fine
     */
    public void modificaRecensione (Recensione recensione, String testoRecensione, Integer valutazione) throws RemoteException, ModificaException;

    /**
     * Crea una nuova prenotazione per un ristorante.
     *
     * @param prenotazione dati della prenotazione richiesta
     * @return {@code true} se la prenotazione è confermata
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se i posti non sono sufficienti o esiste già una prenotazione nella stessa fascia
     */
    public boolean prenota (Prenotazione prenotazione) throws RemoteException, InsertException;

    /**
     * Annulla una prenotazione esistente del cliente.
     *
     * @param prenotazione prenotazione da annullare
     * @return {@code true} se l'annullamento ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la prenotazione non può essere annullata
     */
    public boolean annullaPrenotazione (Prenotazione prenotazione) throws RemoteException, DeleteException;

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
    public boolean modificaPrenotazione (Prenotazione prenotazione, Prenotazione newPrenotazione) throws RemoteException, ModificaException, InsertException;

    /**
     * Recupera tutte le prenotazioni effettuate dal cliente indicato.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle prenotazioni del cliente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente) throws RemoteException;

    /**
     * Recupera tutte le recensioni scritte dal cliente indicato.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle recensioni del cliente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Recensione> visualizzaRecensioniByCliente(int idCliente) throws RemoteException;
}
