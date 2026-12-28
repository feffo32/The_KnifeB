/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK;

import com.example.theknife.ServerTK.ImplRemoteInterface.AuthInterfaceImpl;
import com.example.theknife.ServerTK.ImplRemoteInterface.ClienteInterfaceImpl;
import com.example.theknife.ServerTK.ImplRemoteInterface.RistoratoreInterfaceImpl;
import com.example.theknife.ServerTK.ImplRemoteInterface.UtenteInterfaceImpl;
import com.example.theknife.ServerTK.database.DBConnection;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Punto di ingresso del server della piattaforma TheKnife.
 * Stabilisce la connessione iniziale al database PostgreSQL e pubblica
 * sul registro RMI i servizi remoti accessibili dai client.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class ServerMain {
    /**
     * Avvia il server: verifica la connessione al database e registra i servizi RMI.
     *
     * @param args argomenti da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean connesso = false;

        while (!connesso) {
            System.out.print("Host DB : ");
            String dbHost = scanner.nextLine().trim();

            System.out.print("Username DB: ");
            String dbUser = scanner.nextLine().trim();

            System.out.print("Password DB: ");
            String dbPassword = scanner.nextLine();


            DBConnection.init(dbHost, dbUser, dbPassword);

            try (Connection testConn = DBConnection.getConnection()) {
                connesso = true;
                System.out.println("Connessione al database PostgreSQL riuscita!");
            } catch (SQLException e) {
                System.err.println("Errore di connessione al DB (host, username o password errati): " + e.getMessage());
                System.out.println("Riprova ad inserire i parametri.\n");
            }
        }

        // Creazione Registry e pubblicazione dei servizi corretti
        try {
            Registry registro = LocateRegistry.createRegistry(9999);

            registro.rebind("UtenteRis", new UtenteInterfaceImpl());
            registro.rebind("RistoratoreRis", new RistoratoreInterfaceImpl());
            registro.rebind("ClienteRis", new ClienteInterfaceImpl());
            registro.rebind("AuthRis", new AuthInterfaceImpl());

            System.out.println("Server TheKnife avviato e in ascolto sulla porta 9999...");
        } catch (RemoteException e) {
            System.err.println("Errore durante l'avvio del server RMI: " + e.getMessage());
            e.printStackTrace();
        }
    }
}