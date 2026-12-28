/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.interfaces.AuthInterface;
import com.example.theknife.Common.model.Utente;
import com.example.theknife.ServerTK.database.dao.implDAO.UtenteDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.UtenteDAO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementazione remota del servizio di autenticazione ({@link AuthInterface}).
 * Gestisce accesso, registrazione ed eliminazione account delegando al DAO utenti.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class AuthInterfaceImpl extends UnicastRemoteObject implements AuthInterface {

    private static final long serialVersionUID = 1L;
    /** DAO per l'accesso ai dati degli utenti. */
    private final UtenteDAO utente;

    /**
     * Crea ed esporta il servizio remoto di autenticazione.
     *
     * @throws RemoteException in caso di errore nell'esportazione dell'oggetto RMI
     */
    public AuthInterfaceImpl () throws RemoteException {
        super();
        utente = new UtenteDAOImpl();
    }

    /**
     * Esegue il login di un utente verificando le credenziali fornite.
     *
     * @param username nome utente
     * @param password password in chiaro
     * @return utente autenticato, oppure {@code null} se le credenziali non sono valide
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     */
    @Override
    public Utente login(String username, String password) throws RemoteException {
        try{
            return utente.login(username,password);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il login");
        }
    }

    /**
     * Registra un nuovo utente sulla piattaforma.
     *
     * @param ute dati dell'utente da registrare
     * @return {@code true} se la registrazione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws RegisterException se la registrazione fallisce o username/email sono già in uso
     */
    @Override
    public boolean register(Utente ute) throws RemoteException, RegisterException {
        try{
            if(!utente.register(ute)){
                throw new RegisterException("Impossibile registrarsi");
            }
            return true;
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la registrazione");
        }
    }

    /**
     * Elimina definitivamente un account utente.
     *
     * @param ute utente da eliminare
     * @return {@code true} se l'eliminazione ha successo
     * @throws RemoteException in caso di errore di comunicazione o errore interno del server
     * @throws DeleteException se non è possibile eliminare l'utente
     */
    @Override
    public boolean deleteUtente(Utente ute) throws RemoteException, DeleteException {
        try{
            if(!utente.deleteUtente(ute)){
                throw new DeleteException("Impossibile eliminare l'utente");
            }
            return true;
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'eliminazione dell'utente");
        }
    }
}
