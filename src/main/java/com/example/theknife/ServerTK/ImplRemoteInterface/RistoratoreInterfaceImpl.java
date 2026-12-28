/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.ServerTK.database.dao.implDAO.PrenotazioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.PrenotazioneDAO;
import com.example.theknife.Common.interfaces.RistoratoreInterface;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.RistoranteDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementazione remota del servizio dedicato ai ristoratori ({@link RistoratoreInterface}).
 * Estende le funzionalità base utente con la gestione dei propri ristoranti,
 * delle risposte alle recensioni e della consultazione delle prenotazioni ricevute, tramite i metodi delle classi DAO.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RistoratoreInterfaceImpl extends UtenteInterfaceImpl implements RistoratoreInterface {

    private static final long serialVersionUID = 1L;
    /** DAO per la gestione dei ristoranti. */
    private final RistoranteDAO ristoDAO;
    /** DAO per la gestione delle recensioni e risposte. */
    private final RecensioneDAO receDAO;
    /** DAO per la gestione delle prenotazioni. */
    private final PrenotazioneDAO prenotazioneDAO;


    /**
     * Crea ed esporta il servizio remoto ristoratore inizializzando i relativi DAO.
     *
     * @throws RemoteException in caso di errore nell'esportazione dell'oggetto RMI
     */
    public RistoratoreInterfaceImpl() throws RemoteException {
        super();
        this.ristoDAO = new RistoranteDAOImpl();
        this.receDAO = new RecensioneDAOImpl();
        this.prenotazioneDAO = new PrenotazioneDAOImpl();
    }

    /**
     * Inserisce un nuovo ristorante associato al ristoratore.
     *
     * @param ristorante dati del ristorante da aggiungere
     * @return {@code true} se l'inserimento ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se non è possibile salvare il ristorante (es. email duplicata)
     */
    @Override
    public boolean aggiungiRistorante(Ristorante ristorante) throws RemoteException, InsertException {
        try{
            if(!ristoDAO.aggiungiRistorante(ristorante)){
                throw new InsertException("Impossibile aggiungere il ristorante");
            }
            return true;
        }catch (RuntimeException e){
            e.printStackTrace(); // Log completo su serverTK
            throw new RemoteException("Errore interno del server durante la aggiunta di un ristorante");
        }
    }

    /**
     * Elimina un ristorante gestito dal ristoratore.
     *
     * @param ristorante ristorante da eliminare
     * @return {@code true} se la rimozione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se il ristorante non può essere eliminato
     */
    @Override
    public boolean removeRistorante(Ristorante ristorante) throws RemoteException, DeleteException{
        try{
            if(!ristoDAO.removeRistorante(ristorante)){
                throw new DeleteException("Impossibile rimuovere il ristorante");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione del ristorante");
        }
    }

    /**
     * Restituisce tutti i ristoranti di proprietà del ristoratore indicato.
     *
     * @param idRistoratore identificativo del ristoratore
     * @return lista dei ristoranti del ristoratore
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public List<Ristorante> getRistoranteByIdRistoratore(int idRistoratore) throws RemoteException {
        try{
            return ristoDAO.getRistoranteByIdRistoratore(idRistoratore);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca del ristorante");
        }
    }

    /**
     * Pubblica la risposta del ristoratore a una recensione.
     *
     * @param recensione recensione con il testo della risposta da salvare
     * @return {@code true} se la risposta è stata salvata
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws InsertException se la risposta non può essere inserita
     */
    @Override
    public boolean rispondiRecensione(Recensione recensione) throws RemoteException, InsertException {
        try{
            if(!receDAO.rispondiRecensione(recensione)){
                throw new InsertException("Impossibile rispondere alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'inserimento della risposta alla recensione");
        }
    }

    /**
     * Rimuove la risposta associata a una recensione.
     *
     * @param recensione recensione da cui eliminare la risposta
     * @return {@code true} se la rimozione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se la risposta non può essere rimossa
     */
    @Override
    public boolean removeRispostaRec(Recensione recensione) throws RemoteException, DeleteException {
        try{
            if(!receDAO.removeRispostaRec(recensione)){
                throw new DeleteException("Impossibile rimuovere la risposta alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione della risposta alla recensione");
        }
    }

    /**
     * Modifica la risposta già pubblicata per una recensione.
     *
     * @param recensione recensione con il testo della risposta aggiornato
     * @return {@code true} se la modifica ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la risposta non può essere aggiornata
     */
    @Override
    public boolean modificaRispostaRec(Recensione recensione) throws RemoteException, ModificaException {
        try{
            if(!receDAO.modificaRispostaRec(recensione)){
                throw new ModificaException("Impossibile modificare la risposta alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della risposta alla recensione");
        }
    }

    /**
     * Aggiorna i dati di un ristorante esistente.
     *
     * @param ristorante ristorante con le informazioni aggiornate
     * @return {@code true} se la modifica ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws ModificaException se la modifica non va a buon fine (es. email già in uso)
     */
    @Override
    public boolean modificaRistorante(Ristorante ristorante) throws RemoteException, ModificaException {
        try{
            if(!ristoDAO.modificaRistorante(ristorante)){
                throw new ModificaException("Impossibile modificare il ristorante");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica del ristorante");
        }
    }

    /**
     * Recupera i dettagli e le statistiche aggiornate di un singolo ristorante.
     *
     * @param idRistorante identificativo del ristorante
     * @return dati del ristorante trovato, oppure {@code null} se inesistente
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public Ristorante riepilogoRistorante(int idRistorante) throws RemoteException {
        try{
            return ristoDAO.riepilogoRistorante(idRistorante);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il riepilogo del ristorante");
        }
    }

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
    @Override
    public List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria) throws RemoteException {
        try {
            return prenotazioneDAO.visualizzaPrenotazioniByRistorante(idRistorante, idRistoratore, data, fasciaOraria);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle prenotazioni del ristorante");
        }
    }
}
