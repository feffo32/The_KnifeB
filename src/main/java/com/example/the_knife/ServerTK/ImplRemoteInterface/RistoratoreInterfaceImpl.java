package com.example.the_knife.ServerTK.ImplRemoteInterface;

import com.example.the_knife.Exceptions.DeleteException;
import com.example.the_knife.Exceptions.InsertException;
import com.example.the_knife.Exceptions.ModificaException;
import com.example.the_knife.ServerTK.database.dao.implDAO.PrenotazioneDAOImpl;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.PrenotazioneDAO;
import com.example.the_knife.common.interfaces.RistoratoreInterface;
import com.example.the_knife.common.model.Prenotazione;
import com.example.the_knife.common.model.Recensione;
import com.example.the_knife.common.model.Ristorante;
import com.example.the_knife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.the_knife.ServerTK.database.dao.implDAO.RistoranteDAOImpl;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public class RistoratoreInterfaceImpl extends UtenteInterfaceImpl implements RistoratoreInterface {

    private static final long serialVersionUID = 1L;
    private final RistoranteDAO ristoDAO;
    private final RecensioneDAO receDAO;
    private final PrenotazioneDAO prenotazioneDAO;


    public RistoratoreInterfaceImpl() throws RemoteException {
        super();
        this.ristoDAO = new RistoranteDAOImpl();
        this.receDAO = new RecensioneDAOImpl();
        this.prenotazioneDAO = new PrenotazioneDAOImpl();
    }

    @Override
    public boolean aggiungiRistorante(Ristorante ristorante) throws RemoteException, InsertException {
        try{
            if(!ristoDAO.aggiungiRistorante(ristorante)){
                throw new InsertException("Impossibile aggiungere il ristorante");
            }
            return true;
        }catch (RuntimeException e){
            e.printStackTrace(); // Log completo su serverTK
            throw new RemoteException("Errore interno del server durante la aggiunta di un ristorante");
        }
    }

    @Override
    public boolean removeRistorante(Ristorante ristorante) throws RemoteException, DeleteException{
        try{
            if(!ristoDAO.removeRistorante(ristorante)){
                throw new DeleteException("Impossibile rimuovere il ristorante");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione del ristorante");
        }
    }

    @Override
    public List<Ristorante> getRistoranteByIdRistoratore(int idRistoratore) throws RemoteException {
        try{
            return ristoDAO.getRistoranteByIdRistoratore(idRistoratore);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca del ristorante");
        }
    }

    @Override
    public boolean rispondiRecensione(Recensione recensione) throws RemoteException, InsertException {
        try{
            if(!receDAO.rispondiRecensione(recensione)){
                throw new InsertException("Impossibile rispondere alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'inserimento della risposta alla recensione");
        }
    }

    @Override
    public boolean removeRispostaRec(Recensione recensione) throws RemoteException, DeleteException {
        try{
            if(!receDAO.removeRispostaRec(recensione)){
                throw new DeleteException("Impossibile rimuovere la risposta alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione della risposta alla recensione");
        }
    }

    @Override
    public boolean modificaRispostaRec(Recensione recensione) throws RemoteException, ModificaException {
        try{
            if(!receDAO.modificaRispostaRec(recensione)){
                throw new ModificaException("Impossibile modificare la risposta alla recensione");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica della risposta alla recensione");
        }
    }

    @Override
    public boolean modificaRistorante(Ristorante ristorante) throws RemoteException, ModificaException {
        try{
            if(!ristoDAO.modificaRistorante(ristorante)){
                throw new ModificaException("Impossibile modificare il ristorante");
            }
            return true;
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la modifica del ristorante");
        }
    }

    @Override
    public Ristorante riepilogoRistorante(int idRistorante) throws RemoteException {
        try{
            return ristoDAO.riepilogoRistorante(idRistorante);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il riepilogo del ristorante");
        }
    }

    @Override
    public List<Prenotazione> visualizzaPrenotazioniByRistorante(int idRistorante, int idRistoratore, LocalDate data, String fasciaOraria) throws RemoteException {
        try {
            return prenotazioneDAO.visualizzaPrenotazioniByRistorante(idRistorante, idRistoratore, data, fasciaOraria);
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il recupero delle prenotazioni del ristorante");
        }
    }
}
