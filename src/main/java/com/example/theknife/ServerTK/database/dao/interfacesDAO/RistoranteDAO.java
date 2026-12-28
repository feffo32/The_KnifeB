/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.model.Ristorante;
import java.util.List;

/**
 * Interfaccia DAO per la ricerca e la gestione dei ristoranti sul database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface RistoranteDAO {

    /**
     * Cerca i ristoranti che soddisfano i criteri di ricerca specificati (tutti opzionali).
     *
     * @param luogoOrName città, indirizzo o nome del ristorante
     * @param tipoCucina tipologia di cucina
     * @param fasciaPrezzo fascia di prezzo (da {@code €} a {@code €€€€})
     * @param delivery disponibilità del servizio delivery
     * @param bookOnline disponibilità della prenotazione online
     * @param mediaStelleMin soglia minima della media recensioni
     * @return lista dei ristoranti trovati
     */
    public List<Ristorante> cercaRistorante (String luogoOrName, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) ;

    /**
     * Restituisce i 10 ristoranti con la valutazione media più alta.
     *
     * @return lista dei migliori 10 ristoranti
     */
    public List<Ristorante> cercaTop10 () ;

    /**
     * Inserisce un nuovo ristorante nel database.
     *
     * @param ristorante dati del ristorante da aggiungere
     * @return {@code true} se l'inserimento va a buon fine, {@code false} altrimenti
     * @throws InsertException se i dati violano i vincoli di inserimento (es. email già registrata)
     */
    public boolean aggiungiRistorante ( Ristorante ristorante ) throws InsertException;

    /**
     * Elimina un ristorante dal database.
     *
     * @param ristorante ristorante da eliminare
     * @return {@code true} se la rimozione va a buon fine, {@code false} altrimenti
     */
    public boolean removeRistorante ( Ristorante ristorante ) ;

    /**
     * Recupera tutti i ristoranti gestiti da un determinato ristoratore.
     *
     * @param idRistoratore identificativo del ristoratore
     * @return lista dei ristoranti del ristoratore
     */
    public List<Ristorante> getRistoranteByIdRistoratore (int idRistoratore ) ;

    /**
     * Aggiorna i dati di un ristorante esistente.
     *
     * @param ristorante ristorante con i dati aggiornati
     * @return {@code true} se la modifica va a buon fine, {@code false} altrimenti
     * @throws ModificaException se la modifica viola vincoli di unicità (es. email duplicata)
     */
    public boolean modificaRistorante (Ristorante ristorante) throws ModificaException;

    /**
     * Recupera i dettagli completi di un singolo ristorante tramite il suo identificativo.
     *
     * @param idRistorante identificativo del ristorante
     * @return ristorante trovato, oppure {@code null} se non esiste
     */
    public Ristorante riepilogoRistorante (int idRistorante) ;
}
