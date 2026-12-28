/*
 * Progetto: TheKnife
 * Autori:
 *   - Federico Maria Lux, Matricola: 762549, Sede: VA
 *   - Alessandro Rollone, Matricola: 762548, Sede: VA
 */
package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Common.model.Prenotazione;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaccia DAO per la gestione delle prenotazioni ai ristoranti sul database.
 *
 * @author Federico Maria Lux (Matricola: 762549, Sede: VA)
 * @author Alessandro Rollone (Matricola: 762548, Sede: VA)
 */
public interface PrenotazioneDAO {
    /**
     * Registra una nuova prenotazione verificando la disponibilità dei posti e
     * l'assenza di conflitti per lo stesso cliente nella medesima fascia oraria (cena/pranzo).
     *
     * @param prenotazione dati della prenotazione da inserire
     * @return {@code true} se la prenotazione è stata salvata, {@code false} altrimenti
     */
    public boolean prenota (Prenotazione prenotazione) ;

    /**
     * Annulla ed elimina una prenotazione esistente.
     *
     * @param prenotazione prenotazione da annullare
     * @return {@code true} se l'eliminazione va a buon fine, {@code false} altrimenti
     */
    public boolean annullaPrenotazione (Prenotazione prenotazione) ;

    /**
     * Aggiorna i dati di una prenotazione esistente ricontrollando disponibilità e conflitti.
     *
     * @param prenotazione prenotazione originale da modificare
     * @param newPrenotazione nuovi dati della prenotazione
     * @return {@code true} se la modifica va a buon fine, {@code false} altrimenti
     */
    public boolean modificaPrenotazione (Prenotazione prenotazione,Prenotazione newPrenotazione) ;

    /**
     * Recupera tutte le prenotazioni effettuate da un cliente.
     *
     * @param idCliente identificativo del cliente
     * @return lista delle prenotazioni del cliente
     */
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente);

    /**
     * Recupera le prenotazioni ricevute da un ristorante per una data e fascia oraria specifiche.
     *
     * @param idRistorante identificativo del ristorante
     * @param idRistoratore identificativo del ristoratore proprietario
     * @param data giorno della prenotazione
     * @param fasciaOraria fascia oraria richiesta (es. "Pranzo" o "Cena")
     * @return lista delle prenotazioni corrispondenti ai filtri
     */
    List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria);
}
