package com.example.theknife.ServerTK.database.dao.implDAO;

import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.model.Utente;
import com.example.theknife.ServerTK.database.DBConnection;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.UtenteDAO;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class UtenteDAOImpl implements UtenteDAO {


    @Override
    public Utente login(String username, String password) {
        String sql = "SELECT * FROM Utente WHERE username = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
        ) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String passwordHashDB = rs.getString("password");
                    if (password != null && passwordHashDB != null && BCrypt.checkpw(password, passwordHashDB)) {
                        return mapResultSetToUtente(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public boolean register(Utente utente) throws RegisterException {

        String sqlInsert = "INSERT INTO Utente ( Nome, Cognome, Email, Username, Password, " +
                "DataNascita, Telefono, Citta, Stato, Indirizzo, Ncivico, Cap, Ruolo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ? , ?, ?, ?, ?, ?, ?)";

        // Controllo unicità globale di username ed email indipendentemente dal ruolo
        String sqlVerificaUser = "SELECT 1 FROM Utente WHERE username = ? OR email = ?"; // SELECT 1 restituisce solo 1 invece dell'intera riga

        try (Connection conn = DBConnection.getConnection();){
            // Disabilitiamo l'autocommit per gestire manualmente la transazione
            conn.setAutoCommit(false);

            try(
                    PreparedStatement stmt = conn.prepareStatement(sqlInsert);
                    PreparedStatement stmtVerificaUser = conn.prepareStatement(sqlVerificaUser)) {

                stmtVerificaUser.setString(1, utente.getUsername());
                stmtVerificaUser.setString(2, utente.getEmail());

                try(ResultSet rs = stmtVerificaUser.executeQuery()){
                    if(rs.next()) {
                        conn.rollback();
                        throw new RegisterException("Esiste già un utente registrato con questo username o questa email.");
                    }
                }

                stmt.setString(1, utente.getNome());
                stmt.setString(2, utente.getCognome());
                stmt.setString(3, utente.getEmail());
                stmt.setString(4, utente.getUsername());
                stmt.setString(5, utente.getPassword());
                stmt.setDate(6, Date.valueOf(utente.getDataNascita()));
                stmt.setString(7, utente.getTelefono());
                stmt.setString(8, utente.getCitta());
                stmt.setString(9, utente.getStato());
                stmt.setString(10, utente.getIndirizzo());
                stmt.setString(11, utente.getnCivico());
                stmt.setString(12, utente.getCap());
                stmt.setString(13, utente.getRuolo());

                int rowsAffected = stmt.executeUpdate();

                // Se l'inserimento ha avuto successo, confermiamo la transazione
                conn.commit();
                return rowsAffected > 0;
            } catch (SQLException e){
                // In caso di errore (es. Username/Email duplicati), annulliamo la transazione
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
                // Il codice "23505" parte quando due persone tentano di fare concorrentemente la registrazione con gli stessi dati
                if ("23505".equals(e.getSQLState())) {
                    throw new RegisterException("Esiste già un utente registrato con questo username o questa email.");
                }
                System.err.println("Errore/Conflitto durante la registrazione: " + e.getMessage());
                return false;
            }

        }
        catch (SQLException e) {
            System.err.println("Errore di connessione durante la registrazione: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteUtente(Utente utente) {

        String sqlDelete = "DELETE FROM Utente WHERE idutente = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlDelete);) {
            stmt.setInt(1, utente.getIdUtente());
            int rowsAffected = stmt.executeUpdate();

            // stmt.executeUpdate() ritorna un numero > 0 se la query ha avuto successo
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean modificaUte(Utente utente) throws ModificaException {

        String sqlUpdateUte = "UPDATE Utente SET nome = ?, cognome=?, email=?, username=?, password=?, datanascita=?, telefono=?," +
                " citta=?, stato=?, indirizzo=?, ncivico=?, cap=?, ruolo=? " +
                "WHERE idutente = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlUpdateUte);
                )
        {
            stmt.setString(1, utente.getNome());
            stmt.setString(2, utente.getCognome());
            stmt.setString(3, utente.getEmail());
            stmt.setString(4, utente.getUsername());
            stmt.setString(5, utente.getPassword());
            stmt.setDate(6, Date.valueOf(utente.getDataNascita()));
            stmt.setString(7, utente.getTelefono());
            stmt.setString(8, utente.getCitta());
            stmt.setString(9, utente.getStato());
            stmt.setString(10, utente.getIndirizzo());
            stmt.setString(11, utente.getnCivico());
            stmt.setString(12, utente.getCap());
            stmt.setString(13, utente.getRuolo());
            stmt.setInt(14, utente.getIdUtente());

            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;
        }catch(SQLException e){
            // Il codice "23505" significa che il DB ha bloccato un duplicato su username o email già in uso da un altro utente
            if ("23505".equals(e.getSQLState())) {
                String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
                if (msg.contains("email")) {
                    throw new ModificaException("Questa email è già utilizzata da un altro utente.");
                } else if (msg.contains("username")) {
                    throw new ModificaException("Questo username è già utilizzato da un altro utente.");
                }
                throw new ModificaException("Username o email già utilizzati da un altro utente.");
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean verificaPassword(String username, String password) {
        return login(username, password) != null;
    }

    @Override
    public Utente riepilogoUtente(int idUtente) {
        String sqlRiepilogoUte = "SELECT * FROM Utente WHERE idutente = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRiepilogoUte);
        ){
            stmt.setInt(1,idUtente);

            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()) {
                    return mapResultSetToUtente(rs);
                }
            }
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }


    private Utente mapResultSetToUtente(ResultSet rs) throws SQLException {
        Utente utente = new Utente();
        utente.setIdUtente(rs.getInt("idutente"));
        utente.setNome(rs.getString("nome"));
        utente.setCognome(rs.getString("cognome"));
        utente.setEmail(rs.getString("email"));
        utente.setUsername(rs.getString("username"));
        utente.setPassword(rs.getString("password"));
        Date dataNascitaSql = rs.getDate("datanascita");
        if (dataNascitaSql != null) {
            utente.setDataNascita(dataNascitaSql.toLocalDate());
        }
        utente.setTelefono(rs.getString("telefono"));
        utente.setCitta(rs.getString("citta"));
        utente.setStato(rs.getString("stato"));
        utente.setIndirizzo(rs.getString("indirizzo"));
        utente.setnCivico(rs.getString("ncivico"));
        utente.setCap(rs.getString("cap"));
        utente.setRuolo(rs.getString("ruolo"));


        return utente;
    }
}

