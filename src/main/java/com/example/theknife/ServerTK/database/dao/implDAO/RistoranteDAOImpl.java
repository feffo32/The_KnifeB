/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.implDAO;

import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.model.Ristorante;
import com.example.theknife.ServerTK.database.DBConnection;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione di {@link RistoranteDAO} per la ricerca e la gestione dei ristoranti sul DB PostgreSQL,
 * comprensiva del calcolo automatico delle coordinate geografiche e della ricerca per prossimità.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public class RistoranteDAOImpl implements RistoranteDAO {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Cerca i ristoranti combinando i filtri opzionali (luogo o nome, cucina, fascia di prezzo,
     * delivery, prenotazione online e media stelle minima). Quando viene indicato un luogo,
     * include anche i locali entro un raggio di 40 km.
     *
     * @param luogoOrName città, indirizzo o nome del ristorante
     * @param tipoCucina tipologia di cucina
     * @param fasciaPrezzo fascia di prezzo (da {@code €} a {@code €€€€})
     * @param delivery disponibilità del servizio delivery
     * @param bookOnline disponibilità della prenotazione online
     * @param mediaStelleMin soglia minima della media recensioni
     * @return lista dei ristoranti trovati, ordinati per valutazione media decrescente
     */
    @Override
    public List<Ristorante> cercaRistorante(String luogoOrName, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) {

        List<Ristorante> risultati = new ArrayList<>();
        boolean haTesto = luogoOrName != null && !luogoOrName.isBlank();
        String testo = haTesto ? luogoOrName.trim() : "";

        try (Connection conn = DBConnection.getConnection()) {

            // Calcola le coordinate del testo inserito (se non è un luogo valido, restituisce null)
            double[] coordinateLuogo = haTesto ? coordinate(testo, true) : null;

            StringBuilder sql = new StringBuilder("SELECT * FROM Ristorante WHERE 1=1");
            List<Object> parametri = new ArrayList<>();

            if (tipoCucina != null && !tipoCucina.isBlank()) {
                sql.append(" AND TipoCucina = ?");
                parametri.add(tipoCucina);
            }

            if (fasciaPrezzo != null && !fasciaPrezzo.isBlank()) {
                sql.append(" AND FasciaPrezzi = ?");
                parametri.add(fasciaPrezzo);
            }

            if (delivery != null) {
                sql.append(" AND Delivery = ?");
                parametri.add(delivery);
            }

            if (bookOnline != null) {
                sql.append(" AND PrenotazioneOnline = ?");
                parametri.add(bookOnline);
            }

            if (mediaStelleMin != null) {
                sql.append(" AND MediaRecensioni >= ?");
                parametri.add(mediaStelleMin);
            }

            if (haTesto) {
                sql.append(" AND (Nome ILIKE ? OR Citta ILIKE ?"); //ILIKE non case sensitive
                parametri.add("%" + testo + "%"); //con % se scrivo nella barra milano, mi esce anche trattoria milano
                parametri.add(testo);

                if (coordinateLuogo != null && (coordinateLuogo[0] != 0.0 || coordinateLuogo[1] != 0.0)) {
                    sql.append(" OR (Latitudine <> 0 AND Longitudine <> 0 AND 6371 * acos(LEAST(1.0, GREATEST(-1.0,\n" +
                            "    cos(radians(?)) * cos(radians(Latitudine)) *\n" +
                            "    cos(radians(Longitudine) - radians(?)) +\n" +
                            "    sin(radians(?)) * sin(radians(Latitudine))\n" +
                            "))) <= 40)");

                    parametri.add(coordinateLuogo[0]); // Latitudine target
                    parametri.add(coordinateLuogo[1]); // Longitudine target
                    parametri.add(coordinateLuogo[0]); // Latitudine target
                }

                sql.append(")");
            }

            sql.append(" ORDER BY MediaRecensioni DESC, NumRecensioni DESC");

            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < parametri.size(); i++) {
                    stmt.setObject(i + 1, parametri.get(i));
                }

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        risultati.add(mapResultSetToRistorante(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Errore durante la ricerca dei ristoranti: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return risultati;
    }

    /**
     * Recupera i 10 ristoranti con la media recensioni più alta tra tutti i ristoranti nel DB,
     * ordinati per media recensioni e numero recensioni.
     *
     * @return lista dei migliori 10 ristoranti
     */
    @Override
    public List<Ristorante> cercaTop10() {
        String sqlCercaTop10 = "SELECT * FROM Ristorante ORDER BY MediaRecensioni DESC, NumRecensioni DESC LIMIT 10";
        List<Ristorante> risultati = new ArrayList<>();

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlCercaTop10);
        ) {
            try(ResultSet ris =  stmt.executeQuery();) {
                while (ris.next()) {
                    risultati.add(mapResultSetToRistorante(ris));
                }
            }
            return risultati;
        }catch (SQLException e) {
            System.err.println("Errore durante la ricerca dei ristoranti: " + e.getMessage());
            throw new RuntimeException("Impossibile recuperare la classifica Top 10 dal database", e);
        }
    }

    /**
     * Inserisce un nuovo ristorante nel database calcolandone le coordinate.
     *
     * @param ristorante ristorante da salvare
     * @return {@code true} se l'inserimento ha avuto successo, {@code false} altrimenti
     * @throws InsertException se esiste già un ristorante registrato con la stessa email
     */
    @Override
    public boolean aggiungiRistorante(Ristorante ristorante) throws InsertException {
        // Se il client passa 0.0, 0.0 calcoliamo le coordinate lato server
        if (ristorante.getLatitudine() == 0.0 && ristorante.getLongitudine() == 0.0) {
            double[] coord = calcolaCoordinateRistorante(ristorante);
            if (coord != null) {
                ristorante.setLatitudine(coord[0]);
                ristorante.setLongitudine(coord[1]);
            }
        }

        String sqlAddRist = "INSERT INTO Ristorante " +
                "(idristoratore, nome, citta, stato, indirizzo, ncivico, cap, latitudine, longitudine, email, telefono, websiteurl, descrizione, servizi, numerostelle, fasciaprezzi, tipocucina, delivery, prenotazioneOnline, numeroPosti, mediaRecensioni, numRecensioni) " +
                "VALUES " +
                "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlAddRist);
        ) {
            stmt.setInt(1, ristorante.getIdRistoratore());
            stmt.setString(2, ristorante.getNome());
            stmt.setString(3, ristorante.getCitta());
            stmt.setString(4, ristorante.getStato());
            stmt.setString(5, ristorante.getIndirizzo());
            stmt.setString(6, ristorante.getnCivico());
            stmt.setString(7, ristorante.getCap());
            stmt.setDouble(8, ristorante.getLatitudine());
            stmt.setDouble(9, ristorante.getLongitudine());
            stmt.setString(10, ristorante.getEmail());
            stmt.setString(11, ristorante.getTelefono());
            stmt.setString(12, ristorante.getWebsiteUrl());
            stmt.setString(13, ristorante.getDescrizione());
            stmt.setString(14, ristorante.getServizi());
            stmt.setInt(15, ristorante.getNumeroStelle());
            stmt.setString(16, ristorante.getFasciaPrezzi());
            stmt.setString(17, ristorante.getTipoCucina());
            stmt.setBoolean(18, ristorante.isDelivery());
            stmt.setBoolean(19, ristorante.isPrenotazioneOnline());
            stmt.setInt(20, ristorante.getNumPosti());
            stmt.setDouble(21, 0.00);
            stmt.setInt(22, 0);

            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);

        } catch (SQLException e) {
            // Il codice "23505" significa che il DB ha bloccato un duplicato sull'email già usata da un altro ristorante
            if ("23505".equals(e.getSQLState())) {
                throw new InsertException("Esiste già un ristorante registrato con questa email.");
            }
            System.err.println("Errore durante l'inserimento del ristorante: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Elimina un ristorante dal database.
     *
     * @param ristorante ristorante da rimuovere
     * @return {@code true} se la rimozione ha avuto successo, {@code false} altrimenti
     */
    @Override
    public boolean removeRistorante(Ristorante ristorante) {

        String sqlRemoveRist =  "DELETE FROM Ristorante WHERE IdRistorante = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRemoveRist);
        ){
            stmt.setInt(1, ristorante.getIdRistorante());
            int rowsAffected = stmt.executeUpdate();
            return (rowsAffected > 0);
        }catch (SQLException e) {
            System.err.println("Errore durante la rimozione del ristorante: " + e.getMessage());
        }
        return false;
    }

    /**
     * Restituisce tutti i ristoranti appartenenti al ristoratore indicato.
     *
     * @param idRistoratore identificativo del ristoratore
     * @return lista dei ristoranti gestiti dal ristoratore
     */
    @Override
    public List<Ristorante> getRistoranteByIdRistoratore(int  idRistoratore) {
        String sqlGetRistById = "SELECT * FROM Ristorante WHERE IdRistoratore = ?";
        List<Ristorante> risultati = new ArrayList<>();

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlGetRistById);
        ) {
            stmt.setInt(1, idRistoratore);

            try (ResultSet rs = stmt.executeQuery();) { // try fatto apposta per andare a chiudere il cursore nel DB postgres
                while (rs.next()) {
                    risultati.add(mapResultSetToRistorante(rs));
                }
            }
            if(!risultati.isEmpty()){
                return risultati;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return risultati;
    }

    /**
     * Aggiorna i dati di un ristorante esistente, ricalcolando le coordinate geografiche se necessario
     * (ad esempio se viene cambiato l'indirizzo o la città).
     *
     * @param ristorante ristorante con i dati aggiornati
     * @return {@code true} se la modifica ha avuto successo, {@code false} altrimenti
     * @throws ModificaException se la nuova email è già utilizzata da un altro ristorante
     */
    @Override
    public boolean modificaRistorante(Ristorante ristorante) throws ModificaException {
        // Se latitudine/longitudine sono 0.0 (es. dopo modifica indirizzo/città/stato), ricalcola le coordinate
        if (ristorante.getLatitudine() == 0.0 && ristorante.getLongitudine() == 0.0) {
            double[] coord = calcolaCoordinateRistorante(ristorante);
            if (coord != null) {
                ristorante.setLatitudine(coord[0]);
                ristorante.setLongitudine(coord[1]);
            }
        }

        String sqlUpdateRist = "UPDATE Ristorante SET " +
                "idristoratore = ?, nome = ?, citta = ?, stato = ?, indirizzo = ?, ncivico = ?, cap = ?, " +
                "latitudine = ?, longitudine = ?, email = ?, telefono = ?, websiteurl = ?, descrizione = ?, " +
                "servizi = ?, numerostelle = ?, fasciaprezzi = ?, tipocucina = ?, delivery = ?, " +
                "prenotazioneOnline = ?, numeroPosti = ? " +
                "WHERE idristorante = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlUpdateRist);
        ) {
            stmt.setInt(1, ristorante.getIdRistoratore());
            stmt.setString(2, ristorante.getNome());
            stmt.setString(3, ristorante.getCitta());
            stmt.setString(4, ristorante.getStato());
            stmt.setString(5, ristorante.getIndirizzo());
            stmt.setString(6, ristorante.getnCivico());
            stmt.setString(7, ristorante.getCap());
            stmt.setDouble(8, ristorante.getLatitudine());
            stmt.setDouble(9, ristorante.getLongitudine());
            stmt.setString(10, ristorante.getEmail());
            stmt.setString(11, ristorante.getTelefono());
            stmt.setString(12, ristorante.getWebsiteUrl());
            stmt.setString(13, ristorante.getDescrizione());
            stmt.setString(14, ristorante.getServizi());
            stmt.setInt(15, ristorante.getNumeroStelle());
            stmt.setString(16, ristorante.getFasciaPrezzi());
            stmt.setString(17, ristorante.getTipoCucina());
            stmt.setBoolean(18, ristorante.isDelivery());
            stmt.setBoolean(19, ristorante.isPrenotazioneOnline());
            stmt.setInt(20, ristorante.getNumPosti());
            stmt.setInt(21, ristorante.getIdRistorante());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            // Il codice "23505" significa che il DB ha bloccato un duplicato sull'email già usata da un altro ristorante
            if ("23505".equals(e.getSQLState())) {
                throw new ModificaException("Esiste già un ristorante registrato con questa email.");
            }
            throw new RuntimeException(e);
        }
    }

    /**
     * Recupera i dettagli completi di un singolo ristorante tramite il suo identificativo.
     *
     * @param idRistorante identificativo del ristorante
     * @return ristorante trovato, oppure {@code null} se non esiste
     */
    @Override
    public Ristorante riepilogoRistorante(int idRistorante) {
        String sqlRiepilogoRist = "SELECT * FROM Ristorante WHERE IdRistorante = ?";
        Ristorante ristorante = null;

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlRiepilogoRist);
        ) {
            stmt.setInt(1,idRistorante);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ristorante = mapResultSetToRistorante(rs);
                }
            }
            return ristorante;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Mappa la riga corrente di un {@link ResultSet} in un oggetto {@link Ristorante}.
     *
     * @param rs risultato della query sul database
     * @return istanza di {@link Ristorante} popolata con i dati della riga
     * @throws SQLException in caso di errore nella lettura delle colonne
     */
    public Ristorante mapResultSetToRistorante(ResultSet rs) throws SQLException {
        Ristorante r = new Ristorante();
        r.setIdRistorante(rs.getInt("IdRistorante"));
        r.setIdRistoratore(rs.getInt("IdRistoratore"));
        r.setNome(rs.getString("Nome"));
        r.setCitta(rs.getString("Citta"));
        r.setStato(rs.getString("Stato"));
        r.setIndirizzo(rs.getString("Indirizzo"));
        r.setnCivico(rs.getString("Ncivico"));
        r.setCap(rs.getString("Cap"));
        r.setLatitudine(rs.getDouble("Latitudine"));
        r.setLongitudine(rs.getDouble("Longitudine"));
        r.setEmail(rs.getString("Email"));
        r.setTelefono(rs.getString("Telefono"));
        r.setWebsiteUrl(rs.getString("WebsiteUrl"));
        r.setDescrizione(rs.getString("Descrizione"));
        r.setServizi(rs.getString("Servizi"));
        r.setNumeroStelle(rs.getObject("NumeroStelle", Integer.class));
        r.setFasciaPrezzi(rs.getString("FasciaPrezzi"));
        r.setTipoCucina(rs.getString("TipoCucina"));
        r.setDelivery(rs.getBoolean("Delivery"));
        r.setPrenotazioneOnline(rs.getBoolean("PrenotazioneOnline"));
        r.setNumPosti(rs.getInt("NumeroPosti"));
        r.setMediaRecensioni(rs.getDouble("MediaRecensioni"));
        r.setNumRecensioni(rs.getInt("NumRecensioni"));
        return r;
    }

    /**
     * Compone l'indirizzo completo del ristorante e ne ricava latitudine e longitudine tramite geocoding.
     * Se l'indirizzo completo non produce risultati, tenta un fallback su "Città, Stato".
     *
     * @param ristorante ristorante di cui calcolare le coordinate geografiche
     * @return array {@code [latitudine, longitudine]}, oppure {@code null} se non è stato possibile geocodificare il luogo
     */
    private double[] calcolaCoordinateRistorante(Ristorante ristorante) {
        StringBuilder indirizzoCompleto = new StringBuilder();
        if (ristorante.getIndirizzo() != null && !ristorante.getIndirizzo().isBlank()) {
            indirizzoCompleto.append(ristorante.getIndirizzo().trim());
        }
        if (ristorante.getnCivico() != null && !ristorante.getnCivico().isBlank()) {
            if (!indirizzoCompleto.isEmpty()) indirizzoCompleto.append(" ");
            indirizzoCompleto.append(ristorante.getnCivico().trim());
        }
        if (ristorante.getCap() != null && !ristorante.getCap().isBlank()) {
            if (!indirizzoCompleto.isEmpty()) indirizzoCompleto.append(", ");
            indirizzoCompleto.append(ristorante.getCap().trim());
        }
        if (ristorante.getCitta() != null && !ristorante.getCitta().isBlank()) {
            if (!indirizzoCompleto.isEmpty()) indirizzoCompleto.append(", ");
            indirizzoCompleto.append(ristorante.getCitta().trim());
        }
        if (ristorante.getStato() != null && !ristorante.getStato().isBlank()) {
            if (!indirizzoCompleto.isEmpty()) indirizzoCompleto.append(", ");
            indirizzoCompleto.append(ristorante.getStato().trim());
        }

        double[] coord = coordinate(indirizzoCompleto.toString(),false);
        if (coord != null) {
            return coord;
        }

        // Fallback su "Città, Stato"
        StringBuilder soloLuogo = new StringBuilder();
        if (ristorante.getCitta() != null && !ristorante.getCitta().isBlank()) {
            soloLuogo.append(ristorante.getCitta().trim());
        }
        if (ristorante.getStato() != null && !ristorante.getStato().isBlank()) {
            if (!soloLuogo.isEmpty()) soloLuogo.append(", ");
            soloLuogo.append(ristorante.getStato().trim());
        }
        return coordinate(soloLuogo.toString(),false);
    }

    /**
     * Ricava le coordinate geografiche (latitudine e longitudine) di una stringa di testo
     * interrogando il servizio di geocoding OpenStreetMap Nominatim.
     * <p>
     * Flusso operativo del metodo:
     * <ol>
     *   <li>Se {@code luogo} è {@code null} o vuoto, restituisce subito {@code null}.</li>
     *   <li>Codifica il testo in formato URL (UTF-8) e invia una richiesta HTTP GET a
     *       {@code https://nominatim.openstreetmap.org/search?q=...&format=json&limit=1}
     *       con timeout di 5 secondi e header {@code User-Agent: TheKnifeApp/1.0} (richiesto da Nominatim).</li>
     *   <li>Se il server risponde con codice HTTP {@code 200} e l'array JSON contiene almeno un elemento,
     *       estrae il primo risultato restituito.</li>
     *   <li>Se {@code soloLuoghiGeografici} è {@code true} (usato durante la ricerca nella barra città/nome),
     *       controlla il campo {@code class} di OpenStreetMap: accetta solo le classi geografiche
     *       {@code place} (città/località), {@code boundary} (confini amministrativi), {@code highway} (vie/strade)
     *       e {@code building} (edifici/civici). Se il risultato è invece un punto di interesse o un locale
     *       (es. {@code amenity}, {@code shop}), restituisce {@code null} così da non attivare il raggio di 40 km
     *       quando l'utente sta cercando il nome di un ristorante.</li>
     *   <li>Se {@code soloLuoghiGeografici} è {@code false} (usato in inserimento/modifica ristorante),
     *       accetta direttamente le coordinate del primo risultato.</li>
     *   <li>In caso di nessun risultato, errore HTTP, timeout di rete o errore di parsing JSON,
     *       registra l'errore su {@code System.err} e restituisce {@code null} senza interrompere la chiamata.</li>
     * </ol>
     *
     * @param luogo testo del luogo o dell'indirizzo da geocodificare (es. {@code "Varese"} o {@code "Via Roma 10, 21100, Varese, Italia"})
     * @param soloLuoghiGeografici {@code true}, messo a true solo nella ricerca di un ristorante perchè controlla che
     *                                         luogoOrName non sia un nome di un riatorante preciso,
     *                                         se è un nome di un ristorante preciso il metodo ritorna null così
     *                                         da non attivare la ricerca nel raggio dei 40km (nel metodo cercaRistorante())
     *                             {@code false} per accettare qualsiasi risultato restituito da Nominatim, messo a false
     *                                         in modifica e inserimento ristorante
     * @return array {@code double[2]} nel formato {@code {latitudine, longitudine}}, oppure {@code null} se non trovato o in caso di errore
     */
    private double[] coordinate(String luogo, boolean soloLuoghiGeografici) {
        if (luogo == null || luogo.isBlank()) {
            return null;
        }
        try {
            String encoded = URLEncoder.encode(luogo.trim(), StandardCharsets.UTF_8);
            URI uri = URI.create("https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=1");

            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(5))
                    .header("User-Agent", "TheKnifeApp/1.0")
                    .GET()
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode results = OBJECT_MAPPER.readTree(response.body());
                if (results.isArray() && !results.isEmpty()) {
                    JsonNode first = results.get(0);
                    if (soloLuoghiGeografici) {
                        String cls = first.has("class") ? first.get("class").asText() : "";
                        if (!cls.equals("place") && !cls.equals("boundary") && !cls.equals("highway") && !cls.equals("building")) {
                            return null; // È un ristorante/negozio/POI, non una città o luogo
                        }
                    }
                    return new double[]{
                            first.get("lat").asDouble(),
                            first.get("lon").asDouble()
                    };
                }
            }
        } catch (Exception e) {
            System.err.println("Errore durante il geocoding di '" + luogo + "': " + e.getMessage());
        }
        return null;
    }
}