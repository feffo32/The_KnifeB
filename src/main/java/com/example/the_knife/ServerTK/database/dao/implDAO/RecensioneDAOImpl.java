package com.example.the_knife.ServerTK.database.dao.implDAO;

import com.example.the_knife.common.model.Recensione;
import com.example.the_knife.common.model.Ristorante;
import com.example.the_knife.ServerTK.database.DBConnection;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;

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

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlVisualizzaRecensioneRistorante);
        ) {
            stmt.setInt(1, ristorante.getIdRistorante());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    recensione.add(mapResultSetToRecensione(rs));
                }
                return recensione;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public boolean rispondiRecensione(Recensione recensione) {
        String sqlRispostaRecensione = "UPDATE recensione SET testoRisposta = ? WHERE idRecensione = ?";
        try (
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

        try (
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

        try (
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
        String sqlAggiungiRecensione = "INSERT INTO recensione (IdCliente, IdRistorante, TestoRecensione, Valutazione, DataRecensione, TestoRisposta) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlAggiungiRecensione)) {
                stmt.setInt(1, newRecensione.getIdCliente());
                stmt.setInt(2, newRecensione.getIdRistorante());
                stmt.setString(3, newRecensione.getTestoRecensione());
                stmt.setInt(4, newRecensione.getValutazione());
                stmt.setDate(5, Date.valueOf(newRecensione.getDataRecensione()));
                stmt.setString(6, newRecensione.getTestoRisposta());

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0 && updateMediaRecensioni(conn, newRecensione.getIdRistorante(), OperazioneMedia.AGGIUNGI, 0, newRecensione.getValutazione())) {
                    conn.commit();
                    return true;
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean removeRecensione(Recensione recensione) {
        String sqlRemoveRecensione = "DELETE FROM recensione WHERE idRecensione = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlRemoveRecensione)) {
                stmt.setInt(1, recensione.getIdRecensione());

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0 && updateMediaRecensioni(conn, recensione.getIdRistorante(), OperazioneMedia.RIMUOVI, recensione.getValutazione(), 0)) {
                    conn.commit();
                    return true;
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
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

            try (PreparedStatement stmt = conn.prepareStatement(sqlModificaRecensione.toString())) {
                for (int i = 0; i < parametri.size(); i++) {
                    stmt.setObject(i + 1, parametri.get(i));
                }

                int rowsAffected = stmt.executeUpdate();
                boolean mediaOk = (nuovaValutazione == null)
                        || updateMediaRecensioni(conn, rec.getIdRistorante(), OperazioneMedia.MODIFICA, rec.getValutazione(), nuovaValutazione);

                if (rowsAffected > 0 && mediaOk) {
                    conn.commit();
                    return true;
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Errore durante la modifica della recensione: " + e.getMessage());
            throw new RuntimeException("Impossibile modificare la recensione", e);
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
        if (dataRec != null) {
            rec.setDataRecensione(dataRec.toLocalDate());
        }
        rec.setTestoRisposta(rs.getString("TestoRisposta"));

        return rec;
    }

    private enum OperazioneMedia {
        AGGIUNGI, MODIFICA, RIMUOVI
    }

    // Metodo per aggiornare la media delle recensioni di un ristorante
    private boolean updateMediaRecensioni(Connection conn, int idRistorante, OperazioneMedia op,
                                          int vecchiaValutazione, int nuovaValutazione) throws SQLException {

        String sqlSelect = "SELECT mediaRecensioni, numRecensioni FROM Ristorante WHERE IdRistorante = ? FOR UPDATE";
        String sqlUpdate = "UPDATE Ristorante SET mediaRecensioni = ?, numRecensioni = ? WHERE IdRistorante = ?";

        double mediaAttuale = 0.0;
        int numRecAttuale = 0;

        try (PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect)) {
            stmtSelect.setInt(1, idRistorante);
            try (ResultSet rs = stmtSelect.executeQuery()) {
                if (!rs.next()) {
                    return false; // Ristorante non trovato
                }
                mediaAttuale = rs.getDouble("mediaRecensioni");
                numRecAttuale = rs.getInt("numRecensioni");
            }
        }

        double nuovaMedia;
        int nuovoNumRec;

        switch (op) {
            case AGGIUNGI:
                nuovoNumRec = numRecAttuale + 1;
                nuovaMedia = (mediaAttuale * numRecAttuale + nuovaValutazione) / nuovoNumRec;
                break;

            case RIMUOVI:
                nuovoNumRec = Math.max(0, numRecAttuale - 1); // Serve per non fare andare il nuovoNumRec sotto 0
                if (nuovoNumRec == 0) {
                    nuovaMedia = 0.0; // Evita la divisione per zero
                } else {
                    nuovaMedia = (mediaAttuale * numRecAttuale - vecchiaValutazione) / nuovoNumRec;
                }
                break;

            case MODIFICA:
                nuovoNumRec = numRecAttuale;
                if (nuovoNumRec == 0) {
                    nuovaMedia = 0.0;
                } else {
                    nuovaMedia = (mediaAttuale * numRecAttuale - vecchiaValutazione + nuovaValutazione) / nuovoNumRec;
                }
                break;

            default:
                return false;
        }

        // Arrotondamento a 2 cifre decimali
        nuovaMedia = Math.round(nuovaMedia * 100.0) / 100.0;

        try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
            stmtUpdate.setDouble(1, nuovaMedia);
            stmtUpdate.setInt(2, nuovoNumRec);
            stmtUpdate.setInt(3, idRistorante);

            return stmtUpdate.executeUpdate() > 0;
        }
    }
}
