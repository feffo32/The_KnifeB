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
import com.example.theknife.Common.model.Ristorante;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/**
 * Interfaccia remota RMI dedicata ai ristoratori registrati.
 * Estende {@link UtenteInterface} con la gestione dei propri ristoranti, delle risposte
 * alle recensioni e della consultazione delle prenotazioni ricevute.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface RistoratoreInterface extends UtenteInterface {

    /**
     * Inserisce un nuovo ristorante associato al ristoratore.
     *
     * @param ristorante dati del ristorante da aggiungere
     * @return {@code true} se l'inserimento ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se non è possibile salvare il ristorante (es. email duplicata)
     */
    public boolean aggiungiRistorante ( Ristorante ristorante ) throws RemoteException, InsertException;

    /**
     * Elimina un ristorante gestito dal ristoratore.
     *
     * @param ristorante ristorante da eliminare
     * @return {@code true} se la rimozione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se il ristorante non può essere eliminato
     */
    public boolean removeRistorante ( Ristorante ristorante ) throws RemoteException, DeleteException;

    /**
     * Restituisce tutti i ristoranti di proprietà del ristoratore indicato.
     *
     * @param idRistoratore identificativo del ristoratore
     * @return lista dei ristoranti del ristoratore
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Ristorante> getRistoranteByIdRistoratore (int idRistoratore ) throws RemoteException;

    /**
     * Pubblica la risposta del ristoratore a una recensione.
     *
     * @param recensione recensione con il testo della risposta da salvare
     * @return {@code true} se la risposta è stata salvata
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se la risposta non può essere inserita
     */
    public boolean rispondiRecensione (Recensione recensione) throws RemoteException, InsertException;

    /**
     * Rimuove la risposta associata a una recensione.
     *
     * @param recensione recensione da cui eliminare la risposta
     * @return {@code true} se la rimozione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la risposta non può essere rimossa
     */
    public boolean removeRispostaRec (Recensione recensione) throws RemoteException, DeleteException;

    /**
     * Modifica la risposta già pubblicata per una recensione.
     *
     * @param recensione recensione con il testo della risposta aggiornato
     * @return {@code true} se la modifica ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la risposta non può essere aggiornata
     */
    public boolean modificaRispostaRec (Recensione recensione) throws RemoteException, ModificaException;

    /**
     * Aggiorna i dati di un ristorante esistente.
     *
     * @param ristorante ristorante con le informazioni aggiornate
     * @return {@code true} se la modifica ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la modifica non va a buon fine (es. email già in uso)
     */
    public boolean modificaRistorante (Ristorante ristorante) throws RemoteException, ModificaException;

    /**
     * Recupera i dettagli e le statistiche aggiornate di un singolo ristorante.
     *
     * @param idRistorante identificativo del ristorante
     * @return dati del ristorante trovato, oppure {@code null} se inesistente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public Ristorante riepilogoRistorante (int idRistorante) throws RemoteException;

    /**
     * Recupera le prenotazioni ricevute da un ristorante in una specifica data e fascia oraria.
     *
     * @param idRistorante identificativo del ristorante
     * @param idRistoratore identificativo del ristoratore proprietario
     * @param data data da consultare
     * @param fasciaOraria fascia oraria (es. "Pranzo" o "Cena")
     * @return lista delle prenotazioni trovate
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria) throws RemoteException;
}
