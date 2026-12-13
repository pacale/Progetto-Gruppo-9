/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.controller;

import it.unisa.diem.oop.controller.*;
import it.unisa.diem.oop.controller.SceltaCancellazioneSerie;
import it.unisa.diem.oop.controller.VistaAule;
import it.unisa.diem.oop.controller.VistaDisponibilita;
import it.unisa.diem.oop.controller.VistaDocenti;
import it.unisa.diem.oop.controller.VistaMessaggi;
import it.unisa.diem.oop.controller.VistaPrenotazioni;
import it.unisa.diem.oop.model.*;
import java.util.*;


public class VisteFinte implements VistaMessaggi, VistaAule, VistaDocenti, VistaPrenotazioni, VistaDisponibilita {
    
    //risposte simulate dell'utente
    public boolean rispostaConferma = true;
    public SceltaCancellazioneSerie rispostaSerie = SceltaCancellazioneSerie.ANNULLA;

    // chiamate registrate
    public final List<String> errori = new ArrayList<>();
    public final List<String> info = new ArrayList<>();
    public final List<String> erroriForm = new ArrayList<>();
    public int conferme = 0;
    public int filtriPuliti = 0;
    public List<Aula> auleMostrate;
    public List<Docente> docentiMostrati;
    public List<Prenotazione> prenotazioniMostrate;
    public List<Aula> auleDisponibiliMostrate;
    public List<Aula> auleSelettori;
    public List<Docente> docentiSelettori;
    public boolean formAperto = false;
    public Object elementoNelForm;

    //VistaMessaggi
    @Override 
    public void mostraErrore(String messaggio) { 
        errori.add(messaggio); 
    }
    
    @Override 
    public void mostraInfo(String messaggio) { 
        info.add(messaggio); 
    }
    
    @Override
    public boolean chiediConferma(String titolo, String messaggio) { 
        conferme++; 
        return rispostaConferma; 
    }

    // VistaAule
    @Override 
    public void mostraAule(List<Aula> aule) { 
        auleMostrate = aule; 
    }
    
    @Override 
    public void apriFormAula(Aula aulaDaModificare) { 
        formAperto = true; 
        elementoNelForm = aulaDaModificare; 
    }

    // VistaDocenti
    @Override 
    public void mostraDocenti(List<Docente> docenti) { 
        docentiMostrati = docenti; 
    }
    
    @Override 
    public void apriFormDocente(Docente docenteDaModificare) { 
        formAperto = true; 
        elementoNelForm = docenteDaModificare; 
    }

    // VistaPrenotazioni
    @Override
    public void mostraPrenotazioni(List<Prenotazione> prenotazioni) { 
        prenotazioniMostrate = prenotazioni; 
    }
    
    @Override 
    public void aggiornaSelettoriFiltro(List<Aula> aule, List<Docente> docenti) { 
        auleSelettori = aule; 
        docentiSelettori = docenti; 
    }
    
    @Override 
    public SceltaCancellazioneSerie chiediModalitaCancellazioneSerie(Prenotazione p) {
        return rispostaSerie; 
    }
    
    @Override 
    public void apriFormPrenotazione(List<Aula> aule, List<Docente> docenti) {
        formAperto = true; 
    }

    //VistaDisponibilita
    @Override 
    public void mostraAuleDisponibili(List<Aula> aule) { 
        auleDisponibiliMostrate = aule; 
    }

    //comuni a più viste
    @Override 
    public void pulisciFiltri() { 
        filtriPuliti++; 
    }
    
    @Override
    public void mostraErroreForm(String messaggio) { 
        erroriForm.add(messaggio); 
    }
}
