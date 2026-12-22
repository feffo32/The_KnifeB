package com.example.the_knife.ServerTK;

import com.example.the_knife.ServerTK.ImplRemoteInterface.AuthInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.ClienteInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.RistoratoreInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.UtenteInterfaceImpl;
import com.example.the_knife.ServerTK.database.DBConnection;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class ServerMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean connesso = false;

        while (!connesso) {
            /*System.out.print("Host DB : ");
            String dbHost = scanner.nextLine().trim();

            System.out.print("Username DB: ");
            String dbUser = scanner.nextLine().trim();

            System.out.print("Password DB: ");
            String dbPassword = scanner.nextLine();*/

            String dbHost = "localhost";
            String dbUser = "postgres";
            String dbPassword = "12345";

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