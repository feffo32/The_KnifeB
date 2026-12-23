package com.example.theknife.ClientTK.Servizi;

import com.example.theknife.Common.interfaces.AuthInterface;
import com.example.theknife.Common.interfaces.ClienteInterface;
import com.example.theknife.Common.interfaces.RistoratoreInterface;
import com.example.theknife.Common.interfaces.UtenteInterface;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIClient {
    private static AuthInterface authService;
    private static UtenteInterface utenteService;
    private static ClienteInterface clienteService;
    private static RistoratoreInterface ristoratoreService;

    public static void connect(String host, int port) throws RemoteException, NotBoundException {
        Registry registro = LocateRegistry.getRegistry(host, port);
        authService = (AuthInterface) registro.lookup("AuthRis");
        utenteService = (UtenteInterface) registro.lookup("UtenteRis");
        clienteService = (ClienteInterface) registro.lookup("ClienteRis");
        ristoratoreService = (RistoratoreInterface) registro.lookup("RistoratoreRis");
    }

    public static AuthInterface getAuthService() {
        return authService;
    }

    public static UtenteInterface getUtenteService() {
        return utenteService;
    }

    public static ClienteInterface getClienteService() {
        return clienteService;
    }

    public static RistoratoreInterface getRistoratoreService() {
        return ristoratoreService;
    }
}
