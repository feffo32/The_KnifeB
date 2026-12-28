/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.implDAO;

import com.example.theknife.Exceptions.PrenotaException;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.ServerTK.database.DBConnection;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.PrenotazioneDAO;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione di {@link PrenotazioneDAO} per la gestione delle prenotazioni sul DB PostgreSQL.
 * Permette l'inserimento, la modifica e l'eliminazione di una prenotazione a un ristorante.
 * Garantisce il controllo concorrente dei posti disponibili e l'assenza di doppie prenotazioni
 * dello stesso cliente nella medesima data e fascia oraria.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class PrenotazioneDAOImpl implements PrenotazioneDAO {
    /**
     * Inserisce una nuova prenotazione verificando la disponibilità dei posti e
     * l'unicità della prenotazione del cliente nella stessa data e fascia oraria (cena/pranzo).
     *
     * @param p prenotazione da registrare
     * @return {@code true} se la prenotazione è stata salvata, {@code false} altrimenti
     * @throws PrenotaException se i posti disponibili sono insufficienti o esiste già una prenotazione nella stessa fascia
     */
    @Override
    public boolean prenota(Prenotazione p) {

        // La query restituirebbe NULL se non ci fossero prenotazioni, con COALESCE invece di restituire NULL restituisce 0
        String sqlPostiOccupati = "SELECT COALESCE(SUM(NumeroPersone), 0) AS Occupati FROM Prenotazione " +
                "WHERE IdRistorante = ? AND Data = ? AND FasciaOraria = ?";

        // FOR UPDATE blocca la riga Ristorante quando si entra nella transazione e la sblocca quando si esce
        String sqlNumPosti = "SELECT NumeroPosti FROM Ristorante WHERE IdRistorante = ? FOR UPDATE";

        String sqlPrenotazione = "INSERT INTO Prenotazione (IdCliente, IdRistorante, Data,Ora, FasciaOraria, Nominativo, Telefono, InfoAggiuntive, NumeroPersone) " +
                "VALUES (?, ?, ?, ?, ?, ?,?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Inizio transazione

            // Verifica che il cliente non abbia già una prenotazione nella stessa data e fascia oraria
            if (contaPrenotazioniUtenteInFascia(conn, p.getIdCliente(), p.getData(), p.getFasciaOraria(), null) > 0) {
                conn.rollback();
                throw new PrenotaException("Hai già una prenotazione per il " + p.getData() + " a " + p.getFasciaOraria());
            }

            int numeroPostiTotali = 0;

            // Leggiamo i posti totali del ristorante
            try (PreparedStatement stmtNumPosti = conn.prepareStatement(sqlNumPosti)) {
                stmtNumPosti.setInt(1, p.getIdRistorante());

                try (ResultSet rs = stmtNumPosti.executeQuery()) {
                    if (rs.next()) {
                        numeroPostiTotali = rs.getInt("NumeroPosti");
                    } else {
                        conn.rollback();
                        return false; // Ristorante non trovato
                    }
                }
            }

            // Calcoliamo i posti occupati per quella data/fascia
            int postiOccupati = 0;
            try (PreparedStatement stmtOccupati = conn.prepareStatement(sqlPostiOccupati)) {
                stmtOccupati.setInt(1, p.getIdRistorante());
                stmtOccupati.setDate(2, Date.valueOf(p.getData()));
                stmtOccupati.setString(3, p.getFasciaOraria());

                try (ResultSet rs = stmtOccupati.executeQuery()) {
                    if (rs.next()) {
                        postiOccupati = rs.getInt("Occupati");
                    }
                }
            }

            // Controllo disponibilità
            int postiDisponibili = Math.max(0, numeroPostiTotali - postiOccupati);
            if (p.getNumeroPersone() > postiDisponibili) {
                conn.rollback(); // Non c'è posto, annulliamo tutto
                throw new PrenotaException("Posti insufficienti per il " + p.getData() + " a " + p.getFasciaOraria()
                        + " (posti disponibili: " + postiDisponibili + ").");
            }

            // Inserimento della prenotazione
            try (PreparedStatement stmtInsert = conn.prepareStatement(sqlPrenotazione)) {
                stmtInsert.setInt(1, p.getIdCliente());
                stmtInsert.setInt(2, p.getIdRistorante());
                stmtInsert.setDate(3, Date.valueOf(p.getData()));
                stmtInsert.setTime(4, p.getOra());
                stmtInsert.setString(5, p.getFasciaOraria());
                stmtInsert.setString(6, p.getNominativo());
                stmtInsert.setString(7, p.getTelefono());
                stmtInsert.setString(8, p.getInfoAggiuntive());
                stmtInsert.setInt(9, p.getNumeroPersone());

                stmtInsert.executeUpdate();
            }

            conn.commit(); // Rilascio mutua esclusione
            return true;

        } catch (SQLException e) {
            System.err.println("Errore di concorrenza o DB durante la prenotazione: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una prenotazione esistente liberando i relativi posti.
     *
     * @param prenotazione prenotazione da annullare
     * @return {@code true} se l'annullamento ha avuto successo, {@code false} altrimenti
     */
    @Override
    public boolean annullaPrenotazione(Prenotazione prenotazione) {
        String sqlAnnullaPrenotazione = " DELETE FROM Prenotazione WHERE IdPrenotazione = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlAnnullaPrenotazione);
                ){

            stmt.setInt(1, prenotazione.getIdPrenotazione());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Aggiorna una prenotazione esistente verificando la disponibilità per i nuovi dati richiesti.
     *
     * @param prenotazione prenotazione originale da modificare
     * @param newPrenotazione nuovi dati della prenotazione
     * @return {@code true} se la modifica ha avuto successo, {@code false} altrimenti
     * @throws PrenotaException se i posti non bastano o il cliente ha già un'altra prenotazione nella nuova fascia
     */
    @Override
    public boolean modificaPrenotazione(Prenotazione prenotazione, Prenotazione newPrenotazione) {
        // Escludiamo la vecchia prenotazione dal conteggio per non auto-bloccarci i posti (con l' IdPrenotazione != ?)
        String sqlPostiOccupati = "SELECT COALESCE(SUM(NumeroPersone), 0) AS Occupati FROM Prenotazione " +
                "WHERE IdRistorante = ? AND Data = ? AND FasciaOraria = ? AND IdPrenotazione != ?";

        // FOR UPDATE blocca la riga Ristorante quando si entra nella transazione e la sblocca quando si esce
        String sqlNumPosti = "SELECT NumeroPosti FROM Ristorante WHERE IdRistorante = ? FOR UPDATE";

        String sqlUpdate = "UPDATE Prenotazione SET Data = ?, Ora = ?, FasciaOraria = ?, Nominativo = ?, " +
                "Telefono = ?, InfoAggiuntive = ?, NumeroPersone = ? WHERE IdPrenotazione = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Inizio transazione unica

            // Verifica che il cliente non abbia già un'altra prenotazione nella nuova data e fascia oraria
            if (contaPrenotazioniUtenteInFascia(conn, newPrenotazione.getIdCliente(), newPrenotazione.getData(),
                    newPrenotazione.getFasciaOraria(), prenotazione.getIdPrenotazione()) > 0) {
                conn.rollback();
                throw new PrenotaException("Hai già un'altra prenotazione per il " + newPrenotazione.getData() + " a " + newPrenotazione.getFasciaOraria() + ".");
            }

            int numeroPostiTotali = 0;

            // Lock sul ristorante
            // Prendo dal DB il numero totale dei posti
            try (PreparedStatement stmtNumPosti = conn.prepareStatement(sqlNumPosti)) {
                stmtNumPosti.setInt(1, newPrenotazione.getIdRistorante());
                try (ResultSet rs = stmtNumPosti.executeQuery()) {
                    if (rs.next()) {
                        numeroPostiTotali = rs.getInt("NumeroPosti");
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // Calcolo dei posti occupati (escludendo la prenotazione attuale)
            int postiOccupati = 0;
            try (PreparedStatement stmtOccupati = conn.prepareStatement(sqlPostiOccupati)) {
                stmtOccupati.setInt(1, newPrenotazione.getIdRistorante());
                stmtOccupati.setDate(2, Date.valueOf(newPrenotazione.getData()));
                stmtOccupati.setString(3, newPrenotazione.getFasciaOraria());
                stmtOccupati.setInt(4, prenotazione.getIdPrenotazione()); // Esclusione prenotazione già presente (da cambiare)

                try (ResultSet rs = stmtOccupati.executeQuery()) {
                    if (rs.next()) {
                        postiOccupati = rs.getInt("Occupati");
                    }
                }
            }

            // Controllo disponibilità per la nuova prenotazione
            int postiDisponibili = Math.max(0, numeroPostiTotali - postiOccupati);
            if (newPrenotazione.getNumeroPersone() > postiDisponibili) {
                conn.rollback();
                throw new PrenotaException("Posti insufficienti per il " + newPrenotazione.getData() + " a "
                        + newPrenotazione.getFasciaOraria() + " (posti disponibili: " + postiDisponibili + ").");
            }

            // Aggiornamento del record esistente
            try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                stmtUpdate.setDate(1, Date.valueOf(newPrenotazione.getData()));
                stmtUpdate.setTime(2,newPrenotazione.getOra());
                stmtUpdate.setString(3, newPrenotazione.getFasciaOraria());
                stmtUpdate.setString(4, newPrenotazione.getNominativo());
                stmtUpdate.setString(5, newPrenotazione.getTelefono());
                stmtUpdate.setString(6, newPrenotazione.getInfoAggiuntive());
                stmtUpdate.setInt(7, newPrenotazione.getNumeroPersone());
                stmtUpdate.setInt(8, prenotazione.getIdPrenotazione());

                stmtUpdate.executeUpdate();
            }

            conn.commit(); // Conferma definitiva
            return true;

        } catch (SQLException e) {
            System.err.println("Errore durante la modifica della prenotazione: " + e.getMessage());
            return false;
        }
    }

    /**
     * Recupera tutte le prenotazioni effettuate da un cliente, ordinate dalla più recente.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle prenotazioni del cliente
     */
    @Override
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente) {
        String sql = "SELECT p.*, r.Nome AS NomeRistorante " +
                "FROM Prenotazione p " +
                "JOIN Ristorante r ON p.IdRistorante = r.IdRistorante " +
                "WHERE p.IdCliente = ? " +
                "ORDER BY p.Data DESC, p.Ora DESC";
        List<Prenotazione> risultati = new ArrayList<>();

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
        ) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Prenotazione p = new Prenotazione();
                    p = mapResultSetPrenotazione(rs);
                    risultati.add(p);
                }
            }
            return risultati;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Serve per controllare che un'utente non abbia già una prenotazione per il giorno e fascia oraria selezionata.
     * Viene usato sia quando si fa una nuova prenotazione che quando si modifica.
     * Quando si usa per modificare una prenotazione viene esclusa la stessa prenotazione nella SELECT.
     *
     * @param conn connessione JDBC attiva nella transazione corrente
     * @param idCliente identificativo del cliente
     * @param data giorno della prenotazione
     * @param fasciaOraria fascia oraria (es. "Pranzo" o "Cena")
     * @param idPrenotazioneDaEscludere identificativo della prenotazione da escludere, oppure {@code null}
     * @return numero di prenotazioni trovate per il cliente nella fascia indicata
     * @throws SQLException in caso di errore nell'esecuzione della query
     */
    private int contaPrenotazioniUtenteInFascia(Connection conn, int idCliente, LocalDate data,
                                                String fasciaOraria, Integer idPrenotazioneDaEscludere) throws SQLException {
        String sql = (idPrenotazioneDaEscludere == null)
                ? "SELECT COUNT(*) FROM Prenotazione WHERE IdCliente = ? AND Data = ? AND FasciaOraria = ?"
                : "SELECT COUNT(*) FROM Prenotazione WHERE IdCliente = ? AND Data = ? AND FasciaOraria = ? AND IdPrenotazione != ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.setDate(2, Date.valueOf(data));
            stmt.setString(3, fasciaOraria);
            if (idPrenotazioneDaEscludere != null) {
                stmt.setInt(4, idPrenotazioneDaEscludere);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Recupera le prenotazioni ricevute da un ristorante in una specifica data e fascia oraria (pranzo/cena).
     *
     * @param idRistorante identificativo del ristorante
     * @param idRistoratore identificativo del ristoratore proprietario
     * @param data giorno selezionato
     * @param fasciaOraria fascia oraria (es. "Pranzo" o "Cena")
     * @return lista delle prenotazioni trovate, ordinate per orario
     */
    @Override
    public List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria) {
        String sql = "SELECT p.*, r.Nome AS NomeRistorante " +
                "FROM Prenotazione p " +
                "JOIN Ristorante r ON p.IdRistorante = r.IdRistorante " +
                "WHERE p.IdRistorante = ? AND r.IdRistoratore = ? AND p.Data = ? AND p.FasciaOraria = ? " +
                "ORDER BY p.Ora ASC";
        List<Prenotazione> risultati = new ArrayList<>();

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
        ) {
            stmt.setInt(1, idRistorante);
            stmt.setInt(2, idRistoratore);
            stmt.setDate(3, Date.valueOf(data));
            stmt.setString(4, fasciaOraria);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    risultati.add(mapResultSetPrenotazione(rs));
                }
            }
            return risultati;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Mappa la riga corrente di un {@link ResultSet} in un oggetto {@link Prenotazione}.
     *
     * @param rs risultato della query sul database
     * @return istanza di {@link Prenotazione} popolata con i dati della riga
     * @throws SQLException in caso di errore nella lettura delle colonne
     */
    private Prenotazione mapResultSetPrenotazione(ResultSet rs) throws SQLException {
        Prenotazione p = new Prenotazione();
        p.setIdPrenotazione(rs.getInt("IdPrenotazione"));
        p.setIdCliente(rs.getInt("IdCliente"));
        p.setIdRistorante(rs.getInt("IdRistorante"));
        Date d = rs.getDate("Data");
        if (d != null) {
            p.setData(d.toLocalDate());
        }
        p.setOra(rs.getTime("Ora"));
        p.setNominativo(rs.getString("Nominativo"));
        p.setTelefono(rs.getString("Telefono"));
        p.setInfoAggiuntive(rs.getString("InfoAggiuntive"));
        p.setFasciaOraria(rs.getString("FasciaOraria"));
        p.setNumeroPersone(rs.getInt("NumeroPersone"));
        p.setNomeRistorante(rs.getString("NomeRistorante"));
        return p;
    }



}
