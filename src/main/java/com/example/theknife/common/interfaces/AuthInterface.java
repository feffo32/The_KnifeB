package com.example.theknife.common.interfaces;

import com.example.theknife.Exceptions.DeleteException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.common.model.Utente;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthInterface extends Remote {

    public Utente login (String username, String password) throws RemoteException;
    public boolean register (Utente utente) throws RemoteException, RegisterException;
    public boolean deleteUtente (Utente utente) throws RemoteException, DeleteException;
}
