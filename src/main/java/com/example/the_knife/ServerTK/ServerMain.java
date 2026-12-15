package com.example.the_knife.ServerTK;

import com.example.the_knife.ServerTK.ImplRemoteInterface.AuthInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.ClienteInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.RistoratoreInterfaceImpl;
import com.example.the_knife.ServerTK.ImplRemoteInterface.UtenteInterfaceImpl;
import com.example.the_knife.ServerTK.database.DBConnection;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ServerMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Richiesta parametri DB all'avvio (da passare poi a DBConnection)
        /*System.out.print("Host DB (es. localhost): ");
        String dbHost = scanner.nextLine();
        System.out.print("Username DB: ");
        String dbUser = scanner.nextLine();
        System.out.print("Password DB: ");
        String dbPassword = scanner.nextLine();*/

        String dbHost = "localhost";
        String dbUser = "postgres";
        String dbPassword = "12345";



        DBConnection.init(dbHost, dbUser, dbPassword);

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
