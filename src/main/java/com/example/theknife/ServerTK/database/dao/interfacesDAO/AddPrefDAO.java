/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Common.model.Ristorante;
import java.util.List;

/**
 * Interfaccia DAO per la gestione dei ristoranti preferiti degli utenti sul database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface AddPrefDAO {
    /**
     * Aggiunge un ristorante alla lista dei preferiti di un utente.
     *
     * @param ristorante ristorante da aggiungere ai preferiti
     * @param IdUte identificativo dell'utente
     * @return {@code true} se l'inserimento va a buon fine, {@code false} altrimenti
     */
    public boolean  addPrefe (Ristorante ristorante, int IdUte) ;

    /**
     * Rimuove un ristorante dalla lista dei preferiti di un utente.
     *
     * @param ristorante ristorante da rimuovere dai preferiti
     * @param IdUte identificativo dell'utente
     * @return {@code true} se la rimozione va a buon fine, {@code false} altrimenti
     */
    public boolean  removePrefe (Ristorante ristorante, int IdUte) ;

    /**
     * Restituisce l'elenco dei ristoranti preferiti di un utente.
     *
     * @param IdUte identificativo dell'utente
     * @return lista dei ristoranti preferiti dall'utente
     */
    public List<Ristorante> prefUte (int IdUte) ;
}
