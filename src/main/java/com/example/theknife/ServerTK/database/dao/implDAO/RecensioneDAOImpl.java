package com.example.theknife.ServerTK.database.dao.implDAO;

import com.example.theknife.Exceptions.MaxNumRecensioniException;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.ServerTK.database.DBConnection;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecensioneDAOImpl implements RecensioneDAO {
    @Override
    public List<Recensione> visualizzaRecensioneByRistorante(Ristorante ristorante) {
        String sqlVisualizzaRecensioneRistorante = "SELECT r.*, u.username " +
                "FROM recensione r " +
                "JOIN utente u ON r.idCliente = u.idUtente " +
                "WHERE r.idRistorante = ?";
        List<Recensione> recensione = new ArrayList<Recensione>();

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlVisualizzaRecensioneRistorante);
                ) {
            stmt.setInt(1, ristorante.getIdRistorante());

            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()) {
                    recensione.add(mapResultSetToRecensione(rs));
                }
                return recensione;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    @Override
    public List<Recensione> visualizzaRecensioniByCliente(int idCliente) {
        String sql = "SELECT rec.*, u.username, rist.Nome AS NomeRistorante " +
                "FROM recensione rec " +
                "JOIN utente u ON rec.idCliente = u.idUtente " +
                "JOIN ristorante rist ON rec.idRistorante = rist.idRistorante " +
                "WHERE rec.idCliente = ? " +
                "ORDER BY rec.DataRecensione DESC";
        List<Recensione> risultati = new ArrayList<>();

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
        ) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Recensione rec = mapResultSetToRecensione(rs);
                    rec.setNomeRistorante(rs.getString("NomeRistorante"));
                    risultati.add(rec);
                }
            }
            return risultati;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean rispondiRecensione(Recensione recensione) {
        String sqlRispostaRecensione = "UPDATE recensione SET testoRisposta = ? WHERE idRecensione = ?";
        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRispostaRecensione);
                ) {
            stmt.setString(1, recensione.getTestoRisposta());
            stmt.setInt(2, recensione.getIdRecensione());
            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean removeRispostaRec(Recensione recensione) {
        String sqlRemoveRispostaRec = "UPDATE recensione SET testoRisposta = NULL WHERE idRecensione = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRemoveRispostaRec);
        ) {
            stmt.setInt(1, recensione.getIdRecensione());
            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean modificaRispostaRec(Recensione recensione) {

        String sqlModificaRispostaRec = "UPDATE recensione SET testoRisposta = ? WHERE idRecensione = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlModificaRispostaRec);
        ) {
            stmt.setString(1, recensione.getTestoRisposta());
            stmt.setInt(2, recensione.getIdRecensione());
            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean aggiungiRecensione(Recensione newRecensione) {
        String sqlVerificaEsistente = "SELECT 1 FROM Recensione WHERE IdCliente = ? AND IdRistorante = ?";
        String sqlAggiungiRecensione = "INSERT INTO recensione (IdCliente, IdRistorante, TestoRecensione, Valutazione, DataRecensione, TestoRisposta) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Blocca conflitti se più clienti recensiscono nello stesso istante
                if (!bloccaRistorante(conn, newRecensione.getIdRistorante())) {
                    conn.rollback();
                    return false;
                }

                // Al massimo 1 recensione per cliente su ciascun ristorante
                try (PreparedStatement stmtCheck = conn.prepareStatement(sqlVerificaEsistente)) {
                    stmtCheck.setInt(1, newRecensione.getIdCliente());
                    stmtCheck.setInt(2, newRecensione.getIdRistorante());
                    try (ResultSet rs = stmtCheck.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            throw new MaxNumRecensioniException("Hai già inserito una recensione per questo ristorante. Puoi modificare o eliminare quella esistente.");
                        }
                    }
                }

                int rowsAffected;
                try (PreparedStatement stmt = conn.prepareStatement(sqlAggiungiRecensione)) {
                    stmt.setInt(1, newRecensione.getIdCliente());
                    stmt.setInt(2, newRecensione.getIdRistorante());
                    stmt.setString(3, newRecensione.getTestoRecensione());
                    stmt.setInt(4, newRecensione.getValutazione());
                    stmt.setDate(5, Date.valueOf(newRecensione.getDataRecensione()));
                    stmt.setString(6, newRecensione.getTestoRisposta());
                    rowsAffected = stmt.executeUpdate();
                }

                if (rowsAffected > 0) {
                    aggiornaStatisticheRistorante(conn, newRecensione.getIdRistorante());
                }

                conn.commit();
                return rowsAffected > 0;

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
                // Il codice "23505" serve a dire che c'è già un recensione con l'id del cliente
                if ("23505".equals(e.getSQLState())) {
                    throw new MaxNumRecensioniException("Hai già inserito una recensione per questo ristorante. Puoi modificare o eliminare quella esistente.");
                }
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean removeRecensione(Recensione recensione) {
        String sqlTrovaRist = "SELECT IdRistorante FROM recensione WHERE idRecensione = ?";
        String sqlRemoveRecensione = "DELETE FROM recensione WHERE idRecensione = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Integer idRistorante = null;
                try (PreparedStatement stmtTrova = conn.prepareStatement(sqlTrovaRist)) {
                    stmtTrova.setInt(1, recensione.getIdRecensione());
                    try (ResultSet rs = stmtTrova.executeQuery()) {
                        if (rs.next()) {
                            idRistorante = rs.getInt("IdRistorante");
                        }
                    }
                }

                if (idRistorante == null) {
                    conn.rollback();
                    return false;
                }

                // Blocca la riga del ristorante prima di eliminare e ricalcolare media e numero recensioni
                bloccaRistorante(conn, idRistorante);

                int rowsAffected;
                try (PreparedStatement stmt = conn.prepareStatement(sqlRemoveRecensione)) {
                    stmt.setInt(1, recensione.getIdRecensione());
                    rowsAffected = stmt.executeUpdate();
                }

                if (rowsAffected > 0) {
                    aggiornaStatisticheRistorante(conn, idRistorante);
                }

                conn.commit();
                return rowsAffected > 0;

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean modificaRecensione(Recensione rec, String nuovoTesto, Integer nuovaValutazione) {
        if ((nuovoTesto == null || nuovoTesto.isBlank()) && nuovaValutazione == null) {
            return false;
        }

        String sqlTrovaRist = "SELECT IdRistorante FROM Recensione WHERE IdRecensione = ?";

        StringBuilder sqlModificaRecensione = new StringBuilder("UPDATE Recensione SET ");
        List<Object> parametri = new ArrayList<>();
        boolean aggiungiVirgola = false;

        if (nuovoTesto != null && !nuovoTesto.isBlank()) {
            sqlModificaRecensione.append("TestoRecensione = ?");
            parametri.add(nuovoTesto);
            aggiungiVirgola = true;
        }

        if (nuovaValutazione != null) {
            if (aggiungiVirgola) {
                sqlModificaRecensione.append(", ");
            }
            sqlModificaRecensione.append("Valutazione = ?");
            parametri.add(nuovaValutazione);
        }

        sqlModificaRecensione.append(" WHERE IdRecensione = ?");
        parametri.add(rec.getIdRecensione());

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Integer idRistorante = null;
                try (PreparedStatement stmtTrova = conn.prepareStatement(sqlTrovaRist)) {
                    stmtTrova.setInt(1, rec.getIdRecensione());
                    try (ResultSet rs = stmtTrova.executeQuery()) {
                        if (rs.next()) {
                            idRistorante = rs.getInt("IdRistorante");
                        }
                    }
                }

                if (idRistorante == null) {
                    conn.rollback();
                    return false;
                }

                // Blocca la riga del ristorante prima di aggiornare recensione e media
                bloccaRistorante(conn, idRistorante);

                int rowsAffected;
                try (PreparedStatement stmt = conn.prepareStatement(sqlModificaRecensione.toString())) {
                    for (int i = 0; i < parametri.size(); i++) {
                        stmt.setObject(i + 1, parametri.get(i));
                    }
                    rowsAffected = stmt.executeUpdate();
                }

                if (rowsAffected > 0) {
                    aggiornaStatisticheRistorante(conn, idRistorante);
                }

                conn.commit();
                return rowsAffected > 0;

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
                System.err.println("Errore durante la modifica della recensione: " + e.getMessage());
                throw new RuntimeException("Impossibile modificare la recensione", e);
            }
        } catch (SQLException e) {
            System.err.println("Errore durante la modifica della recensione: " + e.getMessage());
            throw new RuntimeException("Impossibile modificare la recensione", e);
        }
    }

    private boolean bloccaRistorante(Connection conn, int idRistorante) throws SQLException {
        String sqlLock = "SELECT IdRistorante FROM Ristorante WHERE IdRistorante = ? FOR UPDATE"; // Blocca la l'update sulla riga di quel ristorante finche non viene rilasciato il lock
        try (PreparedStatement stmt = conn.prepareStatement(sqlLock)) {
            stmt.setInt(1, idRistorante);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void aggiornaStatisticheRistorante(Connection conn, int idRistorante) throws SQLException {
        String sqlCalcola = "SELECT COALESCE(ROUND(AVG(Valutazione), 2), 0.0) AS media, COUNT(*) AS numero " +
                "FROM Recensione WHERE IdRistorante = ?"; // Selezione la media delle recensioni arrotondandola con due cifre dopo la virgola e in caso di ris vuoto lo metto a 0.0
        String sqlAggiorna = "UPDATE Ristorante SET MediaRecensioni = ?, NumRecensioni = ? WHERE IdRistorante = ?";

        double media = 0.0;
        int numero = 0;


        try (PreparedStatement stmtCalcola = conn.prepareStatement(sqlCalcola)) {
            stmtCalcola.setInt(1, idRistorante);
            try (ResultSet rs = stmtCalcola.executeQuery()) {
                if (rs.next()) {
                    media = rs.getDouble("media");
                    numero = rs.getInt("numero");
                }
            }
        }

        try (PreparedStatement stmtAggiorna = conn.prepareStatement(sqlAggiorna)) {
            stmtAggiorna.setDouble(1, media);
            stmtAggiorna.setInt(2, numero);
            stmtAggiorna.setInt(3, idRistorante);
            stmtAggiorna.executeUpdate();
        }
    }

    private Recensione mapResultSetToRecensione(ResultSet rs) throws SQLException {
        Recensione rec = new Recensione();

        rec.setIdRecensione(rs.getInt("IdRecensione"));
        rec.setIdCliente(rs.getInt("IdCliente"));
        rec.setIdRistorante(rs.getInt("IdRistorante"));
        rec.setUsername(rs.getString("username"));
        rec.setTestoRecensione(rs.getString("TestoRecensione"));
        rec.setValutazione(rs.getInt("Valutazione"));
        Date dataRec = rs.getDate("DataRecensione");
        if(dataRec != null){
            rec.setDataRecensione(dataRec.toLocalDate());
        }
        rec.setTestoRisposta(rs.getString("TestoRisposta"));

        return rec;

    }
}
