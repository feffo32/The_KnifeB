package com.example.the_knife.common.interfaces;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.Exceptions.ModificaException;
import com.example.the_knife.common.model.Prenotazione;
import com.example.the_knife.common.model.Recensione;

import java.rmi.RemoteException;
import java.util.List;

public interface ClienteInterface extends UtenteInterface {

    public void aggiungiRecensione (Recensione newRecensione) throws RemoteException, InsertException;
    public void removeRecensione (Recensione recensione) throws RemoteException, DeleteException;
    public void modificaRecensione (Recensione recensione, String testoRecensione, Integer valutazione) throws RemoteException, ModificaException;
    public boolean prenota (Prenotazione prenotazione) throws RemoteException, InsertException;
    public boolean annullaPrenotazione (Prenotazione prenotazione) throws RemoteException, DeleteException;
    public boolean modificaPrenotazione (Prenotazione prenotazione, Prenotazione newPrenotazione) throws RemoteException, ModificaException, InsertException;
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente) throws RemoteException;
    public List<Recensione> visualizzaRecensioniByCliente(int idCliente) throws RemoteException;
}
