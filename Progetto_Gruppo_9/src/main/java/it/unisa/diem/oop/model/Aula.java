package it.unisa.diem.oop.model;

import java.io.Serializable;
import it.unisa.diem.oop.exception.ValidazioneException;

/**
 * @brief Modella un'aula universitaria immutabile.
 */
public class Aula implements Serializable  {
    private static final long serialVersionUID = 1L;

    private final String codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;
    
    /**
     * @brief Costruisce una nuova aula validandone i campi.
     * @param codice codice identificativo univoco (non vuoto, confrontato case-insensitive).
     * @param nome nome dell'aula (non vuoto).
     * @param edificio edificio di appartenenza (non vuoto).
     * @param piano piano dell'edificio.
     * @param capienza numero massimo di posti (strettamente positivo).
     * @throws ValidazioneException se uno o più campi non rispettano i vincoli.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
    
    /** 
     * @brief Restituisce il codice identificativo normalizzato dell'aula. 
     * @return codice dell'aula. 
     */
    public String getCodice() {
        return codice; 
    }

    /** 
     * @brief Restituisce il nome dell'aula. 
     * @return nome dell'aula. 
     */
    public String getNome() {
        return nome;
    }

    /**  
     * @brief Restituisce l'edificio in cui si trova l'aula. 
     * @return nome dell'edificio. 
     */
    public String getEdificio() {
        return edificio;
    }

    /** 
     * @brief Restituisce il piano dell'aula. 
     * @return numero di piano. 
     */
    public int getPiano() { 
        return piano;
    }

    /** 
     * @brief Restituisce la capienza dell'aula. 
     * @return numero di posti disponibili. 
     */
    public int getCapienza() {
        return capienza;
    }
    
    /**
     * @brief Confronta due aule in base al codice identificativo. 
     * @param obj oggetto da confrontare. 
     * @return true se uguali. 
     */
    @Override
    public boolean equals(Object obj) { 
        throw new UnsupportedOperationException("TODO"); 
    }

    /** 
     * @brief Calcola l'hash code coerente con equals. 
     * @return valore hash. 
     */
    @Override
    public int hashCode() { 
        throw new UnsupportedOperationException("TODO"); 
    }

    /** 
     * @brief Restituisce una rappresentazione testuale leggibile dell'aula. 
     * @return stringa descrittiva. 
     */
    @Override
    public String toString() { 
        throw new UnsupportedOperationException("TODO"); 
    }
    
    /**
     * @brief Verifica che codice, nome ed edificio non siano vuoti e che la capienza sia positiva.
     * @param codice codice identificativo da validare.
     * @param nome nome dell'aula da validare.
     * @param edificio edificio da validare.
     * @param capienza capienza da validare (> 0).
     * @throws ValidazioneException se almeno un vincolo è violato.
     */
    private void validaCampi(String codice, String nome, String edificio, int capienza) {
        throw new UnsupportedOperationException("TODO");
    }
    
    /**
     * @brief Normalizza il codice aula (trim e formato uniforme) per il confronto case-insensitive.
     * @param codice codice grezzo inserito.
     * @return codice normalizzato.
     */
    private String normalizzaCodice(String codice) {
        throw new UnsupportedOperationException("TODO");
    }
}
