/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.model.Utente;



/**
 * Interfaccia DAO per l'autenticazione e la gestione degli utenti sul database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface UtenteDAO {

    /**
     * Autentica un utente verificando username e password.
     *
     * @param username nome utente inserito
     * @param password password in chiaro inserita
     * @return l'oggetto {@link Utente} autenticato, oppure {@code null} se le credenziali sono errate
     */
    public Utente login (String username, String password) ;

    /**
     * Registra un nuovo utente verificando l'unicità di username ed email.
     *
     * @param utente dati dell'utente da registrare
     * @return {@code true} se la registrazione va a buon fine, {@code false} altrimenti
     * @throws RegisterException se username o email risultano già presenti
     */
    public boolean register (Utente utente) throws RegisterException;

    /**
     * Elimina definitivamente un account utente dal database.
     *
     * @param utente utente da eliminare
     * @return {@code true} se l'eliminazione va a buon fine, {@code false} altrimenti
     */
    public boolean deleteUtente (Utente utente) ;

    /**
     * Aggiorna i dati anagrafici e di accesso di un utente esistente.
     *
     * @param utente utente con i dati aggiornati
     * @return {@code true} se la modifica va a buon fine, {@code false} altrimenti
     * @throws ModificaException se il nuovo username o la nuova email sono già in uso
     */
    public boolean modificaUte (Utente utente) throws ModificaException;

    /**
     * Verifica la corrispondenza tra username e password attuale di un utente.
     *
     * @param username nome utente
     * @param password password in chiaro da verificare
     * @return {@code true} se la password è corretta, {@code false} altrimenti
     */
    public boolean verificaPassword (String username, String password) ;

    /**
     * Recupera i dati completi di un utente tramite il suo identificativo.
     *
     * @param idUtente identificativo dell'utente
     * @return utente trovato, oppure {@code null} se non esiste
     */
    public Utente riepilogoUtente (int idUtente) ;

}
