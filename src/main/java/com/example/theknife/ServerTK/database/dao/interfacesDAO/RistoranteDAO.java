package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Exceptions.InsertException;
import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Common.model.Ristorante;
import java.util.List;

public interface RistoranteDAO {

    public List<Ristorante> cercaRistorante (String luogoOrName, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) ;
    public List<Ristorante> cercaTop10 () ;
    public boolean aggiungiRistorante ( Ristorante ristorante ) throws InsertException;
    public boolean removeRistorante ( Ristorante ristorante ) ;
    public List<Ristorante> getRistoranteByIdRistoratore (int idRistoratore ) ;
    public boolean modificaRistorante (Ristorante ristorante) throws ModificaException;
    public Ristorante riepilogoRistorante (int idRistorante) ;
}
