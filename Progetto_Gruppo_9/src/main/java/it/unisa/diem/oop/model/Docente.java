package it.unisa.diem.oop.model;

import it.unisa.diem.oop.exception.ValidazioneException;
import java.io.Serializable;

    /**
    * @brief Modella un docente universitario immutabile, ordinabile per cognome e nome.
    * Il docente è identificato dall'e-mail istituzionale, confrontata senza
    * distinzione tra maiuscole e minuscole. L'ordinamento naturale
    * (compareTo) è per cognome e poi per nome.
    * 
    * @invariant email != null && email è in formato valido e normalizzata
    * @invariant nome != null && !nome.trim().isEmpty()
    * @invariant cognome != null && !cognome.trim().isEmpty()
    * @invariant i campi non cambiano dopo la costruzione (classe immutabile)
    * 
    * @see it.unisa.diem.oop.service.GestioneDocenti
    * @see Prenotazione#conDocente(Docente)
    */
public class Docente implements Serializable, Comparable<Docente>{
    /// @brief Versione di serializzazione, necessaria per la persistenza su file.
    private static final long serialVersionUID = 1L;
    
    /// @brief Formato accettato per l'e-mail normalizzata: parte locale senza spazi, dominio \@unisa.it.
    private static final String FORMATO_EMAIL = "[a-z0-9._%+-]+@unisa\\.it";

    /// @brief Nome del docente
    private final String nome;
    /// @brief Cognome del docente.
    private final String cognome;
    /// @brief E-mail istituzionale in forma normalizzata (chiave del docente).
    private final String email;
    
    /*!
     * @brief Costruisce un nuovo docente validandone i campi.
     *
     * @param[in] email   e-mail istituzionale (formato valido, confrontata case-insensitive).
     * @param[in] nome    nome del docente (non vuoto).
     * @param[in] cognome cognome del docente (non vuoto).
     *
     * @pre  nessuna: i vincoli sui parametri sono verificati dal costruttore.
     * @post getEmail() restituisce l'e-mail normalizzata
     * @post getNome() e getCognome() restituiscono i valori forniti
     *
     * @throws ValidazioneException se nome o cognome sono nulli o vuoti o l'e-mail non è valida.
     *
     * @see validaCampi
     * @see normalizzaEmail
     */
    public Docente(String email, String nome, String cognome) throws ValidazioneException {
        validaCampi(email, nome, cognome);
        this.email = normalizzaEmail(email);
        this.nome = nome;
        this.cognome = cognome;
    }
    
    /** 
      * @brief Restituisce l'e-mail istituzionale normalizzata.
      * 
      * @return e-mail del docente, mai null. 
     */
    public String getEmail() { 
        return email;
    }

    /** 
     * @brief Restituisce il nome del docente.
     * 
     * @return nome del docente, mai null. 
     */
    public String getNome() { 
        return nome;
    }

    /** 
     * @brief Restituisce il cognome del docente.
     * 
     * @return cognome del docente, mai null. 
     */
    public String getCognome() { 
        return cognome; 
    }

    /*!
     * @brief Confronta due docenti per cognome, a parità per nome e, a ulteriore parità, per e-mail
     *        (cognome e nome senza distinzione tra maiuscole e minuscole).
     *
     * @param[in] altro docente con cui confrontarsi.
     *
     * @pre  altro != null
     *
     * @post il metodo non modifica né this né altro.
     *
     * @return valore negativo, zero o positivo se this precede, è pari o segue altro.
     *
     * @see it.unisa.diem.oop.service.GestioneDocenti#elencaOrdinati()
     */
    @Override
    public int compareTo(Docente altro) { 
        int c = cognome.compareToIgnoreCase(altro.cognome);
        if (c == 0) c = nome.compareToIgnoreCase(altro.nome);
        return c != 0 ? c : email.compareTo(altro.email);
    }

    /*!
     * @brief Confronta due docenti in base alla sola e-mail normalizzata.
     *
     * @param[in] obj oggetto da confrontare.
     *
     * @pre  nessuna.
     *
     * @post il metodo non modifica né this né obj.
     *
     * @return true se obj è un Docente con la stessa e-mail, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) { 
        if (obj == null) return false;
        if (this == obj) return true;
        if (this.getClass() != obj.getClass()) return false;

        Docente d = (Docente) obj;
        return this.email.equals(d.email);
    }

    /**
     * @brief Calcola l'hash code coerente con equals (basato sulla sola e-mail).
     * 
     * @post due docenti con la stessa e-mail hanno lo stesso hash code.
     * 
     * @return valore hash.
     */
    @Override
    public int hashCode() { 
        return email.hashCode(); 
    }

    /** 
     * @brief Restituisce una rappresentazione testuale del docente.
     * 
     * @return stringa descrittiva. 
     */
    @Override
    public String toString() { 
        return cognome + " " + nome + " (" + email + ")"; 
    }

    /*!
     * @brief Verifica che nome e cognome non siano vuoti e che l'e-mail sia valida.
     *
     * @param[in] email   e-mail da validare.
     * @param[in] nome    nome da validare.
     * @param[in] cognome cognome da validare.
     *
     * @pre nessuna.
     *
     * @post se il metodo termina normalmente, email è valida e nome e cognome
     *       non sono null né vuoti.
     *
     * @throws ValidazioneException se almeno un vincolo è violato.
     *
     * @see isEmailValida
     */
    private void validaCampi(String email, String nome, String cognome) throws ValidazioneException{
        if (!isEmailValida(email))
            throw new ValidazioneException("L'e-mail deve essere un indirizzo istituzionale valido (@unisa.it).");
        if (nome == null || nome.trim().isEmpty())
            throw new ValidazioneException("Il nome del docente non può essere vuoto.");
        if (cognome == null || cognome.trim().isEmpty())
            throw new ValidazioneException("Il cognome del docente non può essere vuoto.");
    }

    /*!
     * @brief Verifica che l'e-mail abbia un formato sintatticamente valido per l'Università di Salerno (\@unisa.it).
     *
     * @param[in] email e-mail da controllare.
     *
     * @pre nessuna: email null viene gestita.
     *
     * @return true se email non è null e rispetta il formato atteso, false altrimenti.
     *
     * @see normalizzaEmail
     * @see FORMATO_EMAIL.
     */
    private boolean isEmailValida(String email) {
        return email != null && normalizzaEmail(email).matches(FORMATO_EMAIL);
    }

    /*!
     * @brief Normalizza l'e-mail (trim e minuscolo) per il confronto case-insensitive.
     *
     * @param[in] email e-mail grezza inserita dall'utente.
     *
     * @pre  email != null
     *
     * @post il risultato non contiene spazi iniziali/finali ed è tutto minuscolo
     *
     * @return e-mail normalizzata.
     */
    private String normalizzaEmail(String email) {
        return email.trim().toLowerCase();
    }   
}
