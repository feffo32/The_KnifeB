/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe di utilità per la configurazione e l'apertura delle connessioni
 * al database PostgreSQL della piattaforma TheKnife.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class DBConnection {

    private static String host;
    private static int port = 5432;
    private static String DBName = "TheKnife";
    private static String user;
    private static String password;

    // Caricamento statico del driver postgres JDBC
    static {
        try{
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Errore driver postgresSQL : JDBC non trovato");
            e.printStackTrace();
        }
    }

    /**
     * Configura i parametri di accesso al database forniti all'avvio del server.
     *
     * @param host indirizzo IP o hostname del server PostgreSQL
     * @param user nome utente per l'accesso al database
     * @param password password dell'utente del database
     */
    public static synchronized void init(String host, String user, String password) {
        DBConnection.host = host;
        DBConnection.user = user;
        DBConnection.password = password;
    }

    /**
     * Apre e restituisce una nuova connessione attiva verso il database PostgreSQL.
     * Viene utilizzato ogni volta che serve accedere al Database, come all'avvio del ServerMain e
     * nelle varie classi DAOImpl dove si effettuano delle query sul DB.
     *
     * @return connessione attiva al database
     * @throws SQLException se le credenziali non sono valide o il database non è raggiungibile
     */
    public static synchronized Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + DBName + "?connectTimeout=5";
        return DriverManager.getConnection(url, user, password);
    }

}
