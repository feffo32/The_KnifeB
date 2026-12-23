package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.interfaces.AuthInterface;
import com.example.theknife.Common.model.Utente;
import com.example.theknife.ServerTK.database.dao.implDAO.UtenteDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.UtenteDAO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AuthInterfaceImpl extends UnicastRemoteObject implements AuthInterface {

    private static final long serialVersionUID = 1L;
    private final UtenteDAO utente;

    public AuthInterfaceImpl () throws RemoteException {
        super();
        utente = new UtenteDAOImpl();
    }

    @Override
    public Utente login(String username, String password) throws RemoteException {
        try{
            return utente.login(username,password);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il login");
        }
    }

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
