package com.example.the_knife.ServerTK.ImplRemoteInterface;

import com.example.the_knife.Exceptions.*;
import com.example.the_knife.common.interfaces.UtenteInterface;
import com.example.the_knife.common.model.Recensione;
import com.example.the_knife.common.model.Ristorante;
import com.example.the_knife.common.model.Utente;
import com.example.the_knife.ServerTK.database.dao.implDAO.AddPrefDAOImpl;
import com.example.the_knife.ServerTK.database.dao.implDAO.RecensioneDAOImpl;
import com.example.the_knife.ServerTK.database.dao.implDAO.RistoranteDAOImpl;
import com.example.the_knife.ServerTK.database.dao.implDAO.UtenteDAOImpl;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.AddPrefDAO;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RecensioneDAO;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.RistoranteDAO;
import com.example.the_knife.ServerTK.database.dao.interfacesDAO.UtenteDAO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class UtenteInterfaceImpl extends UnicastRemoteObject implements UtenteInterface {

    private static final long serialVersionUID = 1L;
    private final UtenteDAO utenteDAO;
    private final AddPrefDAO addPrefDAO;
    private final RistoranteDAO ristoranteDAO;
    private final RecensioneDAO recensioneDAO;

    public UtenteInterfaceImpl() throws RemoteException {
        super();
        this.addPrefDAO = new AddPrefDAOImpl();
        this.utenteDAO = new UtenteDAOImpl();
        this.ristoranteDAO = new RistoranteDAOImpl();
        this.recensioneDAO = new RecensioneDAOImpl();
    }

    @Override
    public void modificaUte(Utente utente) throws RemoteException, ModificaException {
        try {
            if (!utenteDAO.modificaUte(utente)) {
                throw new ModificaException("Impossibile modificare i dati dell'utente.");
            }
        } catch (RuntimeException e) {
            e.printStackTrace(); // Log completo su serverTK
            throw new RemoteException("Errore interno del server durante la modifica utente");
        }
    }

    @Override
    public boolean verificaPassword(String username, String password) throws RemoteException {
            try {
                if(!utenteDAO.verificaPassword(username, password)){
                    return false;
                } else return true;

            } catch (RuntimeException e) {
                e.printStackTrace();
                throw new RemoteException("Errore interno del server durante la verifica password");
            }
    }

    @Override
    public void addPrefe(Ristorante ristorante, int IdUte) throws RemoteException, InsertException {
        try{
            if(!addPrefDAO.addPrefe(ristorante,IdUte)){
                throw new InsertException("Impossibile aggiunegere ai preferiti il ristorante");
            }
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante l'aggiunta del ristorante preferito");
        }
    }

    @Override
    public void removePrefe(Ristorante ristorante, int idUte) throws RemoteException, DeleteException {
        try{
            if(!addPrefDAO.removePrefe(ristorante, idUte)){
                throw new DeleteException("Impossibile rimuovere dai preferiti il ristorante");
            }
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la rimozione del ristorante preferito");
        }
    }

    @Override
    public List<Ristorante> cercaRistorante(String luogo, String tipoCucina, String fasciaPrezzo, Boolean delivery, Boolean bookOnline, Double mediaStelleMin) throws RemoteException {
        try{
            return ristoranteDAO.cercaRistorante(luogo, tipoCucina, fasciaPrezzo, delivery, bookOnline, mediaStelleMin);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca del ristorante");
        }
    }

    @Override
    public List<Ristorante> cercaTop10() throws RemoteException {
        try{
            return ristoranteDAO.cercaTop10();
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca dei top 10 ristoranti");
        }
    }

    @Override
    public List<Ristorante> prefUte(int IdUte) throws RemoteException {
        try{
            return addPrefDAO.prefUte(IdUte);
        }catch(RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la ricerca dei ristoranti preferiti");
        }
    }

    @Override
    public List<Recensione> visualizzaRecensioneByRistorante(Ristorante ristorante) throws RemoteException {
        try{
            return recensioneDAO.visualizzaRecensioneByRistorante(ristorante);
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante la visualizzazione delle recensioni");
        }
    }

    @Override
    public Utente riepilogoUtente(int idUtente) throws RemoteException, RiepilogoUtenteException {
        try{
            Utente ute = utenteDAO.riepilogoUtente(idUtente);
            if(ute == null){
                throw new RiepilogoUtenteException("Impossibile visualizzare i dati dell'utente");
            }
            return ute;
        }catch (RuntimeException e){
            e.printStackTrace();
            throw new RemoteException("Errore interno del server durante il riepilogo utente");
        }
    }
}
