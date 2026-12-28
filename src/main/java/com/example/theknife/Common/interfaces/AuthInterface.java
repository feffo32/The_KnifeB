/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.Common.interfaces;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.model.Utente;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaccia remota RMI per il servizio di autenticazione e gestione account.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface AuthInterface extends Remote {

    /**
     * Esegue il login di un utente verificando le credenziali fornite.
     *
     * @param username nome utente
     * @param password password in chiaro
     * @return utente autenticato, oppure {@code null} se le credenziali non sono valide
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    public Utente login (String username, String password) throws RemoteException;

    /**
     * Registra un nuovo utente sulla piattaforma.
     *
     * @param utente dati dell'utente da registrare
     * @return {@code true} se la registrazione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws RegisterException se la registrazione fallisce o username/email sono già in uso
     */
    public boolean register (Utente utente) throws RemoteException, RegisterException;

    /**
     * Elimina definitivamente un account utente.
     *
     * @param utente utente da eliminare
     * @return {@code true} se l'eliminazione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se non è possibile eliminare l'utente
     */
    public boolean deleteUtente (Utente utente) throws RemoteException, DeleteException;
}
