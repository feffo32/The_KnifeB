package com.example.the_knife.ServerTK.common.interfaces;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.Exceptions.ModificaException;
import com.example.the_knife.ServerTK.common.model.Prenotazione;
import com.example.the_knife.ServerTK.common.model.Recensione;
import com.example.the_knife.ServerTK.common.model.Ristorante;

import java.rmi.RemoteException;

public interface ClienteInterface extends UtenteInterface {

    public void aggiungiRecensione (Recensione newRecensione) throws RemoteException, InsertException;
    public void removeRecensione (Recensione recensione) throws RemoteException, DeleteException;
    public void modificaRecensione (Recensione recensione, String testoRecensione, Integer valutazione) throws RemoteException, ModificaException;
    public boolean prenota (Prenotazione prenotazione) throws RemoteException, InsertException;
    public boolean annullaPrenotazione (Prenotazione prenotazione) throws RemoteException, DeleteException;
    public boolean modificaPrenotazione (Prenotazione prenotazione, Prenotazione newPrenotazione) throws RemoteException, ModificaException;
}
