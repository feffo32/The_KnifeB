package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.common.model.Prenotazione;

import java.time.LocalDate;
import java.util.List;

public interface PrenotazioneDAO {
    public boolean prenota (Prenotazione prenotazione) ;
    public boolean annullaPrenotazione (Prenotazione prenotazione) ;
    public boolean modificaPrenotazione (Prenotazione prenotazione,Prenotazione newPrenotazione) ;
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente);
    List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria);
}
