package com.example.theknife.ServerTK.database.dao.interfacesDAO;

import com.example.theknife.Exceptions.ModificaException;
import com.example.theknife.Exceptions.RegisterException;
import com.example.theknife.Common.model.Utente;



public interface UtenteDAO {

    public Utente login (String username, String password) ;
    public boolean register (Utente utente) throws RegisterException;
    public boolean deleteUtente (Utente utente) ;
    public boolean modificaUte (Utente utente) throws ModificaException;
    public boolean verificaPassword (String username, String password) ;
    public Utente riepilogoUtente (int idUtente) ;

}
