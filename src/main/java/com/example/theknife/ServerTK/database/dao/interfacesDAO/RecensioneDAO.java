/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;

import java.util.List;

/**
 * Interfaccia DAO per la gestione delle recensioni e delle risposte dei ristoratori sul database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface RecensioneDAO {

    /**
     * Recupera tutte le recensioni associate a un ristorante.
     *
     * @param ristorante ristorante di cui visualizzare le recensioni
     * @return lista delle recensioni del ristorante
     */
    public List<Recensione> visualizzaRecensioneByRistorante (Ristorante ristorante);

    /**
     * Recupera tutte le recensioni pubblicate da un cliente.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle recensioni del cliente
     */
    public List<Recensione> visualizzaRecensioniByCliente (int idCliente);

    /**
     * Salva la risposta del ristoratore a una recensione.
     *
     * @param recensione recensione contenente il testo della risposta
     * @return {@code true} se la risposta è stata salvata, {@code false} altrimenti
     */
    public boolean rispondiRecensione (Recensione recensione) ;

    /**
     * Rimuove la risposta associata a una recensione.
     *
     * @param recensione recensione da cui rimuovere la risposta
     * @return {@code true} se la rimozione va a buon fine, {@code false} altrimenti
     */
    public boolean removeRispostaRec (Recensione recensione) ;

    /**
     * Modifica la risposta già presente per una recensione.
     *
     * @param recensione recensione contenente il nuovo testo della risposta
     * @return {@code true} se la modifica va a buon fine, {@code false} altrimenti
     */
    public boolean modificaRispostaRec (Recensione recensione) ;

    /**
     * Inserisce una nuova recensione per un ristorante e aggiorna media e numero recensioni del locale.
     *
     * @param newRecensione recensione da inserire
     * @return {@code true} se l'inserimento va a buon fine, {@code false} altrimenti
     */
    public boolean aggiungiRecensione (Recensione newRecensione) ;

    /**
     * Elimina una recensione esistente e aggiorna media e numero recensioni del ristorante.
     *
     * @param recensione recensione da eliminare
     * @return {@code true} se l'eliminazione va a buon fine, {@code false} altrimenti
     */
    public boolean removeRecensione (Recensione recensione) ;

    /**
     * Modifica il testo e/o la valutazione di una recensione esistente, aggiornando media e numero recensioni del locale.
     *
     * @param recensione recensione da modificare
     * @param testoRecensione nuovo testo del commento (opzionale se si aggiorna solo il voto)
     * @param valutazione nuova valutazione in stelle da 1 a 5 (opzionale se si aggiorna solo il testo)
     * @return {@code true} se la modifica va a buon fine, {@code false} altrimenti
     */
    public boolean modificaRecensione (Recensione recensione, String testoRecensione, Integer valutazione);
}
