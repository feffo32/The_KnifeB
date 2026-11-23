package com.example.the_knife.ServerTK.common.interfaces;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.RegisterException;
import com.example.the_knife.ServerTK.common.model.Utente;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthInterface extends Remote {

    public Utente login (String username, String password) throws RemoteException;
    public boolean register (Utente utente) throws RemoteException, RegisterException;
    public boolean deleteUtente (Utente utente) throws RemoteException, DeleteException;
}
