package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Common.model.Recensione;
import com.example.theknife.Common.model.Ristorante;

import java.util.List;

public interface RecensioneDAO {

    public List<Recensione> visualizzaRecensioneByRistorante (Ristorante ristorante);
    public List<Recensione> visualizzaRecensioniByCliente (int idCliente);
    public boolean rispondiRecensione (Recensione recensione) ;
    public boolean removeRispostaRec (Recensione recensione) ;
    public boolean modificaRispostaRec (Recensione recensione) ;
    public boolean aggiungiRecensione (Recensione newRecensione) ;
    public boolean removeRecensione (Recensione recensione) ;
    public boolean modificaRecensione (Recensione recensione, String testoRecensione, Integer valutazione);
}
