package com.example.the_knife.ServerTK;

import com.example.the_knife.ServerTK.ImplRemoteInterface.UtenteInterfaceImpl;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class server {
    public static void main(String[] args) {
        try {
            Registry registro = LocateRegistry.createRegistry(9999);
            registro.rebind("UtenteRis",new UtenteInterfaceImpl());
            registro.rebind("RistoratoreRis",new UtenteInterfaceImpl());
            registro.rebind("ClienteRis",new UtenteInterfaceImpl());
            registro.rebind("AuthRis",new UtenteInterfaceImpl());


        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}
