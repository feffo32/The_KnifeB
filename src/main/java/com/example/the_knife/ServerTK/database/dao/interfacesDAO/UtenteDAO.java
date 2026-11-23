package com.example.the_knife.ServerTK.database.dao.interfacesDAO;

import com.example.the_knife.Exceptions.RegisterException;
import com.example.the_knife.ServerTK.common.model.Utente;



public interface UtenteDAO {

    public Utente login (String username, String password) ;
    public boolean register (Utente utente) throws RegisterException;
    public boolean deleteUtente (Utente utente) ;
    public boolean modificaUte (Utente utente) ;
    public boolean verificaPassword (String username, String password) ;
    public Utente riepilogoUtente (int idUtente) ;

}
