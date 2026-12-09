package it.unisa.diem.oop.model;

import java.io.Serializable;
import it.unisa.diem.oop.exception.ValidazioneException;

/**
 * @brief Modella un'aula universitaria immutabile.
 *
 * Un'aula è identificata dal codice, confrontato senza distinzione tra
 * maiuscole e minuscole. Essendo immutabile, la modifica di un'aula
 * avviene sostituendo l'istanza e propagando la
 * nuova istanza alle prenotazioni tramite Prenotazione::conAula.
 *
 * @invariant codice != null && !codice.isEmpty() && codice è in forma normalizzata
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant capienza > 0
 * @invariant i campi non cambiano dopo la costruzione (classe immutabile)
 *
 * @see it.unisa.diem.oop.service.GestioneAule
 * @see Prenotazione#conAula(Aula)
 */
public class Aula implements Serializable, Comparable<Aula> {
    /// @brief Versione di serializzazione, necessaria per la persistenza su file.
    private static final long serialVersionUID = 1L;
    
    /// @brief Codice identificativo univoco, in forma normalizzata (chiave dell'aula).
    private final String codice;
    /// @brief Nome descrittivo dell'aula (es. "Aula Magna").
    private final String nome;
    /// @brief Edificio di appartenenza.
    private final String edificio;
    /// @brief Piano dell'edificio (può essere negativo o zero).
    private final int piano;
    /// @brief Numero massimo di posti, strettamente positivo.
    private final int capienza;
    
    /*!
     * @brief Costruisce una nuova aula validandone i campi.
     *
     * @param[in] codice   codice identificativo univoco (non vuoto, confrontato case-insensitive).
     * @param[in] nome     nome dell'aula (non vuoto).
     * @param[in] edificio edificio di appartenenza (non vuoto).
     * @param[in] piano    piano dell'edificio.
     * @param[in] capienza numero massimo di posti (strettamente positivo).
     *
     * @pre  nessuna: i vincoli sui parametri sono verificati dal costruttore.
     *
     * @post getCodice() restituisce il codice normalizzato
     * @post getNome(), getEdificio(), getPiano(), getCapienza() restituiscono i valori forniti
     *
     * @throws ValidazioneException se uno o più campi non rispettano i vincoli.
     *
     * @see validaCampi(String, String, String, int)
     * @see normalizzaCodice(String)
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) throws ValidazioneException {
        validaCampi(codice, nome, edificio, capienza);
        this.codice = normalizzaCodice(codice);
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
    
    /** 
     * @brief Restituisce il codice identificativo normalizzato dell'aula.
     * 
     * @return codice dell'aula, mai null. 
     */
    public String getCodice() {
        return codice; 
    }

    /** 
     * @brief Restituisce il nome dell'aula.
     * 
     * @return nome dell'aula, mai null.  
     */
    public String getNome() {
        return nome;
    }

    /**  
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * 
     * @return nome dell'edificio, mai null.  
     */
    public String getEdificio() {
        return edificio;
    }

    /** 
     * @brief Restituisce il piano dell'aula.
     * 
     * @return numero di piano.  
     */
    public int getPiano() { 
        return piano;
    }

    /** 
     * @brief Restituisce la capienza dell'aula.
     * 
     * @return numero di posti disponibili, sempre > 0. 
     */
    public int getCapienza() {
        return capienza;
    }
    
    /*!
     * @brief Confronta due aule in base al solo codice identificativo.
     * 
     * @param[in] obj oggetto da confrontare.
     * 
     * @pre  nessuna.
     * 
     * @post il metodo non modifica né this né obj.
     * 
     * @return true se obj è un'Aula con lo stesso codice normalizzato, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) { 
        if (obj == null) return false;
        if (this == obj) return true;
        if (this.getClass() != obj.getClass()) return false;

        Aula a = (Aula) obj;
        return this.codice.equals(a.codice);
    }

    /**
     * @brief Calcola l'hash code coerente con equals (basato sul solo codice).
     * 
     * @post due aule con lo stesso codice hanno lo stesso hash code.
     * 
     * @return valore hash.
     */
    @Override
    public int hashCode() { 
        return codice.hashCode();
    }
    
     /*!
     * @brief Confronta due aule in base per nome (ignorando maiuscole/minuscole) e, a parità di nome, per codice.
     *
     * @param[in] altra aula con cui confrontarsi.
     *
     * @pre  altra != null
     *
     * @post il metodo non modifica né this né altra.
     *
     * @note L'ordinamento naturale non è consistente con equals: equals considera il solo codice,
     *       quindi due aule con lo stesso codice e nome diverso sono uguali ma non hanno compareTo pari a zero.
     *       Nell'applicazione questo non accade perché GestioneAule garantisce l'unicità dei codici.
     *
     * @return un valore negativo, zero o positivo se this è rispettivamente
     *         minore, uguale o maggiore di altra nell'ordinamento descritto.
     */
    @Override
    public int compareTo(Aula altra) {
        int c = nome.compareToIgnoreCase(altra.nome);
        return (c != 0) ? c : codice.compareTo(altra.codice);
    }

     /**
     * @brief Restituisce una rappresentazione testuale leggibile dell'aula.
     * 
     * @return stringa descrittiva, mai null.
     */
    @Override
    public String toString() { 
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ", " + capienza + " posti)";
    }
    
     /*!
     * @brief Verifica che codice, nome ed edificio non siano vuoti e che la capienza sia positiva.
     * 
     * @param[in] codice   codice identificativo da validare.
     * @param[in] nome     nome dell'aula da validare.
     * @param[in] edificio edificio da validare.
     * @param[in] capienza capienza da validare.
     * 
     * @pre  nessuna.
     * 
     * @post se il metodo termina normalmente, codice, nome ed edificio non sono null né vuoti
     *       e capienza > 0.
     * 
     * @throws ValidazioneException se almeno un vincolo è violato; il messaggio indica il primo campo errato.
     */
    private void validaCampi(String codice, String nome, String edificio, int capienza) throws ValidazioneException{
        if (codice == null || codice.trim().isEmpty())
            throw new ValidazioneException("Il codice dell'aula non può essere vuoto.");
        if (nome == null || nome.trim().isEmpty())
            throw new ValidazioneException("Il nome dell'aula non può essere vuoto.");
        if (edificio == null || edificio.trim().isEmpty())
            throw new ValidazioneException("L'edificio dell'aula non può essere vuoto.");
        if (capienza <= 0)
            throw new ValidazioneException("La capienza dell'aula deve essere un numero intero maggiore di zero.");
    }
    
     /*!
     * @brief Normalizza il codice aula (trim e maiuscolo) per il confronto case-insensitive.
     * 
     * @param[in] codice codice grezzo inserito dall'utente.
     * 
     * @pre  codice != null
     * 
     * @post il risultato è codice senza spazi iniziali/finali e interamente in maiuscolo.
     * 
     * @return codice normalizzato.
     */
    private String normalizzaCodice(String codice) {
        return codice.trim().toUpperCase();
    }
}
