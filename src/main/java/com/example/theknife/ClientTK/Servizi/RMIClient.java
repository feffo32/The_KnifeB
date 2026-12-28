/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ClientTK.Servizi;

import com.example.theknife.Common.interfaces.AuthInterface;
import com.example.theknife.Common.interfaces.ClienteInterface;
import com.example.theknife.Common.interfaces.RistoratoreInterface;
import com.example.theknife.Common.interfaces.UtenteInterface;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Gestore della connessione RMI lato client.
 * Stabilisce il collegamento con il registro RMI del server e mette a disposizione
 * i riferimenti ai servizi remoti utilizzati dai controller JavaFX.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RMIClient {
    private static AuthInterface authService;
    private static UtenteInterface utenteService;
    private static ClienteInterface clienteService;
    private static RistoratoreInterface ristoratoreService;

    /**
     * Connette il client al registro RMI del server e recupera tutti i servizi remoti pubblicati.
     *
     * @param host indirizzo IP o hostname del server
     * @param port porta su cui è in ascolto il registro RMI
     * @throws RemoteException se il server non è raggiungibile o si verifica un errore di rete
     * @throws NotBoundException se uno dei servizi attesi non è registrato sul server
     */
    public static void connect(String host, int port) throws RemoteException, NotBoundException {
        Registry registro = LocateRegistry.getRegistry(host, port);
        authService = (AuthInterface) registro.lookup("AuthRis");
        utenteService = (UtenteInterface) registro.lookup("UtenteRis");
        clienteService = (ClienteInterface) registro.lookup("ClienteRis");
        ristoratoreService = (RistoratoreInterface) registro.lookup("RistoratoreRis");
    }

    /**
     * Restituisce il servizio remoto per autenticazione, registrazione ed eliminazione account.
     *
     * @return stub remoto di {@link AuthInterface}
     */
    public static AuthInterface getAuthService() {
        return authService;
    }

    /**
     * Restituisce il servizio remoto per le operazioni comuni agli utenti.
     *
     * @return stub remoto di {@link UtenteInterface}
     */
    public static UtenteInterface getUtenteService() {
        return utenteService;
    }

    /**
     * Restituisce il servizio remoto dedicato alle funzionalità del cliente.
     *
     * @return stub remoto di {@link ClienteInterface}
     */
    public static ClienteInterface getClienteService() {
        return clienteService;
    }

    /**
     * Restituisce il servizio remoto dedicato alle funzionalità del ristoratore.
     *
     * @return stub remoto di {@link RistoratoreInterface}
     */
    public static RistoratoreInterface getRistoratoreService() {
        return ristoratoreService;
    }
}
