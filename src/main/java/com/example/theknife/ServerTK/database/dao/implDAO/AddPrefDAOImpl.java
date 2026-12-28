/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.implDAO;

import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.ServerTK.database.DBConnection;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.AddPrefDAO;
import com.example.theknife.ServerTK.database.dao.implDAO.RistoranteDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione di {@link AddPrefDAO} per la gestione dei ristoranti preferiti su DB PostgreSQL.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class AddPrefDAOImpl implements AddPrefDAO {
    private RistoranteDAOImpl RistoranteDAO = new RistoranteDAOImpl();

    /**
     * Aggiunge un ristorante ai preferiti di un utente.
     *
     * @param ristorante ristorante da salvare tra i preferiti
     * @param IdUte      identificativo dell'utente
     * @return {@code true} se inserito correttamente, {@code false} se già presente o non inserito
     */
    @Override
    public boolean addPrefe(Ristorante ristorante, int IdUte) {

        String sqlAddPrefe = "INSERT INTO AddPref (idcliente,idristorante) VALUES  (?,?) ";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlAddPrefe);
        ) {
            stmt.setInt(1, IdUte);
            stmt.setInt(2, ristorante.getIdRistorante());

            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                return false; // Già presente nei preferiti (es. inserimento concorrente)
            }
            throw new RuntimeException(e);
        }
    }

    /**
     * Rimuove un ristorante dai preferiti di un utente.
     *
     * @param ristorante ristorante da rimuovere
     * @param IdUte      identificativo dell'utente
     * @return {@code true} se la rimozione ha avuto successo, {@code false} altrimenti
     */
    @Override
    public boolean removePrefe(Ristorante ristorante, int IdUte) {

        String sqlRemovePrefe = "DELETE FROM AddPref WHERE idcliente = ? AND idristorante = ?";
        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRemovePrefe);
        ) {
            stmt.setInt(1, IdUte);
            stmt.setInt(2, ristorante.getIdRistorante());

            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Recupera tutti i ristoranti preferiti di un utente.
     *
     * @param IdUte identificativo dell'utente
     * @return lista dei ristoranti preferiti
     */
    @Override
    public List<Ristorante> prefUte(int IdUte) {
        String sqlPrefeUte = "SELECT Ristorante.* FROM Ristorante " +
                "JOIN AddPref ON Ristorante.idRistorante = AddPref.idRistorante " +
                "WHERE AddPref.idcliente = ?";
        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlPrefeUte);
        ) {
            stmt.setInt(1, IdUte);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Ristorante> listaRistoranti = new ArrayList<>();
                while (rs.next()) {
                    listaRistoranti.add(RistoranteDAO.mapResultSetToRistorante(rs));
                }
                return listaRistoranti;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
