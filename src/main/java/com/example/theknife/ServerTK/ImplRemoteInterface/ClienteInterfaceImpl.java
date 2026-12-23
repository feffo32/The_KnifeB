package com.example.theknife.ServerTK.ImplRemoteInterface;

import com.example.theknife.Exceptions.*;
import com.example.theknife.Common.interfaces.ClienteInterface;
import com.example.theknife.Common.model.Prenotazione;
import com.example.theknife.Common.model.Recensione;
import com.example.theknife.ServerTK.database.dao.implDAO.PrenotazioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.PrenotazioneDAO;
import com.example.theknife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;

import java.rmi.RemoteException;
import java.util.List;

public class ClienteInterfaceImpl extends UtenteInterfaceImpl  implements ClienteInterface {
    private static final long serialVersionUID = 1L;
    private final RecensioneDAO recensioneDAO;
    private final PrenotazioneDAO prenotazioneDAO;

    public ClienteInterfaceImpl() throws RemoteException {
        super();
        this.recensioneDAO = new RecensioneDAOImpl();
        this.prenotazioneDAO = new PrenotazioneDAOImpl();
    }

    @Override
    public void aggiungiRecensione(Recensione newRecensione) throws RemoteException, InsertException {
        try{
            if(!recensioneDAO.aggiungiRecensione(newRecensione)){
                throw new InsertException("Impossibile aggiungere la recensione");
            }
        }catch(MaxNumRecensioniException e){
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'aggiunta recensione");
        }

    }

    @Override
    public void removeRecensione(Recensione recensione) throws RemoteException, DeleteException {
        try{
            if(!recensioneDAO.removeRecensione(recensione)) {
                throw new DeleteException("Impossibile rimuovere la recensione");
            }
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione della recensione");
        }
    }

    @Override
    public void modificaRecensione(Recensione rec, String testoRecensione, Integer valutazione) throws RemoteException, ModificaException {
        try{
            if(!recensioneDAO.modificaRecensione(rec,testoRecensione,valutazione)){
                throw new ModificaException("Impossibile modificare la recensione");
            }
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della recensione");
        }
    }

    @Override
    public boolean prenota(Prenotazione prenotazione) throws RemoteException, InsertException {
        try{
            if(!prenotazioneDAO.prenota(prenotazione)){
                throw new InsertException("Impossibile prenotare il ristorante");
            }
            return true;
        } catch (PrenotaException e) {
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la prenotazione");
        }
    }

    @Override
    public boolean annullaPrenotazione(Prenotazione prenotazione) throws RemoteException, DeleteException {
        try{
            if(!prenotazioneDAO.annullaPrenotazione(prenotazione)){
                throw new DeleteException("Impossibile annullare la prenotazione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'annullamento della prenotazione");
        }
    }

    @Override
    public boolean modificaPrenotazione(Prenotazione prenotazione, Prenotazione newPrenotazione) throws RemoteException, ModificaException, InsertException {
        try{
            if(!prenotazioneDAO.modificaPrenotazione(prenotazione,newPrenotazione)){
                throw new ModificaException("Impossibile modificare la prenotazione");
            }
            return true;
        } catch (PrenotaException e) {
            throw new InsertException(e.getMessage());
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della prenotazione");
        }
    }

    @Override
    public List<Prenotazione> visualizzaPrenotazioniByCliente(int idCliente) throws RemoteException {
        try {
            return prenotazioneDAO.visualizzaPrenotazioniByCliente(idCliente);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle prenotazioni");
        }
    }

    @Override
    public List<Recensione> visualizzaRecensioniByCliente(int idCliente) throws RemoteException {
        try {
            return recensioneDAO.visualizzaRecensioniByCliente(idCliente);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle recensioni del cliente");
        }
    }

}
