package com.example.the_knife.ServerTK.database.dao.implDAO;

import com.example.the_knife.common.model.Ristorante;
import com.example.the_knife.ServerTK.database.DBConnection;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RistoranteDAOImpl implements RistoranteDAO {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public List<Ristorante> cercaRistorante(String luogoOrName, String tipoCucina, String fasciaPrezzo, boolean delivery, boolean bookOnline) {

        List<Ristorante> risultati = new ArrayList<>();
        boolean haLuogo = luogoOrName != null && !luogoOrName.isBlank();

        try (Connection conn = DBConnection.getConnection()) {

            // MATCH PER NOME ESATTO (Priorità massima)
            if (haLuogo) {
                String sqlName = "SELECT * FROM Ristorante WHERE Nome ILIKE ?"; // ILIKE è case-insensitive in PostgreSQL
                try (PreparedStatement stmtName = conn.prepareStatement(sqlName)) {
                    stmtName.setString(1, luogoOrName);
                    try (ResultSet rs = stmtName.executeQuery()) {
                        // Usiamo il while per ciclare su tutti i ristoranti omonimi
                        while (rs.next()) {
                            risultati.add(mapResultSetToRistorante(rs));
                        }

                        // Se abbiamo trovato almeno un ristorante con quel nome,
                        // ritorniamo la lista intera e fermiamo la ricerca
                        if (!risultati.isEmpty()) {
                            return risultati;
                        }
                    }
                }
            }

            // CALCOLO COORDINATE (Se non è un nome esatto, lo trattiamo come luogo)
            double[] coordinateLuogo = haLuogo ? coordinate(luogoOrName) : null;

            // Se abbiamo un luogo ma non troviamo le coordinate, falliamo come nel file JSON
            if (haLuogo && (coordinateLuogo == null || coordinateLuogo[0] == 0)) {
                return risultati;
            }

            // COSTRUZIONE DELLA QUERY DINAMICA PER I FILTRI BASE
            StringBuilder sql = new StringBuilder("SELECT * FROM Ristorante WHERE 1=1");
            // 1=1 permette di creare la clausola WHERE
            // per poi fare la concatenazione tramite gli AND però quella 1=1
            // restituisce sempre true e permette di andare avanti con la query dinamica
            List<Object> parametri = new ArrayList<>();

            if (tipoCucina != null && !tipoCucina.isBlank()) {
                sql.append(" AND TipoCucina = ?");
                parametri.add(tipoCucina);
            }

            if (fasciaPrezzo != null && !fasciaPrezzo.isBlank()) {
                sql.append(" AND FasciaPrezzi = ?");
                parametri.add(fasciaPrezzo);
            }

            if(delivery) {
                sql.append(" AND Delivery = true");
            }

            if (bookOnline) {
                sql.append(" AND PrenotazioneOnline = true");
            }

            // FILTRO PER DISTANZA (Formula di Haversine SQL)
            if (coordinateLuogo != null) {
                // Formula per calcolare i km di distanza tra due punti tramite Latitudine e Longitudine
                sql.append(" AND 6371 * acos(LEAST(1.0, GREATEST(-1.0,\n" +
                        "    cos(radians(?)) * cos(radians(Latitudine)) *\n" +
                        "    cos(radians(Longitudine) - radians(?)) +\n" +
                        "    sin(radians(?)) * sin(radians(Latitudine))\n" +
                        "))) <= 40");

                parametri.add(coordinateLuogo[0]); // Latitudine target
                parametri.add(coordinateLuogo[1]); // Longitudine target
                parametri.add(coordinateLuogo[0]); // Latitudine target
            }

            // ESECUZIONE DELLA QUERY PRINCIPALE
            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                // Imposta tutti i parametri raccolti dinamicamente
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

    @Override
    public List<Ristorante> cercaTop10() {
        String sqlCercaTop10 = "SELECT * FROM Ristorante ORDER BY mediaRecensioni DESC LIMIT 10";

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

    @Override
    public boolean aggiungiRistorante(Ristorante ristorante) {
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
            if (ristorante.getNumeroStelle() != null) {
                stmt.setInt(15, ristorante.getNumeroStelle());
            } else {
                stmt.setNull(15, Types.INTEGER);
            }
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
            System.err.println("Errore durante l'inserimento del ristorante: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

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
            System.err.println("Errore durante la ricerca dei ristoranti: " + e.getMessage());
        }
        return false;
    }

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

    @Override
    public boolean modificaRistorante(Ristorante ristorante) {

        String sqlUpdateRist = "UPDATE Ristorante SET idristoratore = ?,nome = ?,citta = ?,indirizzo = ?,ncivico = ?,cap = ?,latitudine = ?,longitudine = ?,email = ?,telefono = ?,websiteurl = ?,descrizione = ?,servizi = ?,numerostelle = ?,fasciaprezzi = ?,tipocucina = ?,delivery = ?,prenotazioneOnline = ?, numeroPosti =? WHERE idristorante = ?";

        try(
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sqlUpdateRist);
        ) {
            stmt.setInt(1, ristorante.getIdRistoratore());
            stmt.setString(2, ristorante.getNome());
            stmt.setString(3, ristorante.getCitta());
            stmt.setString(4, ristorante.getIndirizzo());
            stmt.setString(5,ristorante.getnCivico());
            stmt.setString(6,ristorante.getCap());
            stmt.setDouble(7, ristorante.getLatitudine());
            stmt.setDouble(8, ristorante.getLongitudine());
            stmt.setString(9, ristorante.getEmail());
            stmt.setString(10, ristorante.getTelefono());
            stmt.setString(11,ristorante.getWebsiteUrl());
            stmt.setString(12,ristorante.getDescrizione());
            stmt.setString(13,ristorante.getServizi());
            stmt.setInt(14,ristorante.getNumeroStelle());
            stmt.setString(15,ristorante.getFasciaPrezzi());
            stmt.setString(16,ristorante.getTipoCucina());
            stmt.setBoolean(17,ristorante.isDelivery());
            stmt.setBoolean(18,ristorante.isPrenotazioneOnline());
            stmt.setInt(19,ristorante.getIdRistorante());
            stmt.setInt(20,ristorante.getNumPosti());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0 ;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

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


    // Metodo helper per mappare il ResultSet
    private Ristorante mapResultSetToRistorante(ResultSet rs) throws SQLException {
        Ristorante r = new Ristorante();
        r.setIdRistorante(rs.getInt("IdRistorante"));
        r.setIdRistoratore(rs.getInt("IdRistoratore"));
        r.setNome(rs.getString("Nome"));
        r.setCitta(rs.getString("Citta"));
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
        r.setNumeroStelle(rs.getInt("NumeroStelle"));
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
     * Compone la stringa dell'indirizzo del ristorante e ricava latitudine/longitudine tramite Nominatim.
     * Se l'indirizzo completo non viene trovato, effettua un fallback su "Città, Stato".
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

        double[] coord = coordinate(indirizzoCompleto.toString());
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
        return coordinate(soloLuogo.toString());
    }

    public double[] coordinate(String luogo) {
        try {
            String encoded = URLEncoder.encode(luogo.trim(), StandardCharsets.UTF_8); // Prepara la stringa luogo in un formato valido per un URL
            URI uri = URI.create("https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=1"); // Prepara l'URI per la chiamata API a openstreetsmap dove q = luogo da cercare, format = tipo di formato che ci restituisce, limit = chiedo di ricevere al massimo un risultato

            HttpRequest request = HttpRequest.newBuilder(uri) // prepara una richiesta HTTP verso un URI
                    .header("User-Agent", "TheKnifeApp/1.0") // aggiunge l'intestazione HTTP che identifica la nostra app. È obbligatoria per le policy di Nominatim (senza, il server può rifiutare la richiesta con errore 403)
                    .GET() // imposta il metodo HTTP GET (richiesta di sola lettura).
                    .build(); // finalizza e crea l'oggetto HttpRequest

            // HTTP_CLIENT.send(...): invia fisicamente la richiesta in rete e attende la risposta dal server di Nominatim.
            //HttpResponse.BodyHandlers.ofString(): dice a HttpClient di leggere il corpo della risposta direttamente come una String in memoria.
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            // Se lo status code è uguale a 200 allora la risposta è andata a buon fine
            if (response.statusCode() == 200) {
                JsonNode results = OBJECT_MAPPER.readTree(response.body()); // Converte la stringa json ricevuta in una struttura ad albero
                if (results.isArray() && !results.isEmpty()) {
                    JsonNode first = results.get(0);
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