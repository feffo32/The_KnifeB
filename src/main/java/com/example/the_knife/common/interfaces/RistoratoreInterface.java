package com.example.the_knife.common.interfaces;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.Exceptions.ModificaException;
import com.example.the_knife.common.model.Prenotazione;
import com.example.the_knife.common.model.Recensione;
import com.example.the_knife.common.model.Ristorante;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public interface RistoratoreInterface extends UtenteInterface {
    public boolean aggiungiRistorante ( Ristorante ristorante ) throws RemoteException, InsertException;
    public boolean removeRistorante ( Ristorante ristorante ) throws RemoteException, DeleteException;
    public List<Ristorante> getRistoranteByIdRistoratore (int idRistoratore ) throws RemoteException;
    public boolean rispondiRecensione (Recensione recensione) throws RemoteException, InsertException;
    public boolean removeRispostaRec (Recensione recensione) throws RemoteException, DeleteException;
    public boolean modificaRispostaRec (Recensione recensione) throws RemoteException, ModificaException;
    public boolean modificaRistorante (Ristorante ristorante) throws RemoteException, ModificaException;
    public Ristorante riepilogoRistorante (int idRistorante) throws RemoteException;
    public List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria) throws RemoteException;
}
