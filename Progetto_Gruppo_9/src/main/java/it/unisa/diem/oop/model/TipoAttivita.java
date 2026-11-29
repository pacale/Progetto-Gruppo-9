package it.unisa.diem.oop.model;

/**
 * @brief Tipologie di attività che possono essere svolte in un'aula prenotata.
 *
 * Ogni valore porta con sé una descrizione leggibile da mostrare nella GUI.
 *
 * @invariant descrizione != null && !descrizione.isEmpty() per ogni valore
 *
 * @see Prenotazione#getTipoAttivita()
 */
public enum TipoAttivita {
    /// Lezione di un corso.
    LEZIONE("Lezione"),
    /// Prova d'esame scritta o orale.
    ESAME("Esame"),
    /// Seminario .
    SEMINARIO("Seminario"),
    /// Ricevimento studenti.
    RICEVIMENTO("Ricevimento"),
    /// Convegno.
    CONVEGNO("Convegno"),
    /// Qualsiasi altra attività.
    ALTRO("Altro");

    /// @brief Descrizione leggibile del tipo di attività, mostrata all'utente.
    private final String descrizione;
    
    /*!
     * @brief Costruttore privato dell'enum: associa la descrizione al valore.
     *
     * @param[in] descrizione testo leggibile da mostrare nella GUI.
     *
     * @pre  descrizione != null && !descrizione.isEmpty()
     * 
     * @post getDescrizione().equals(descrizione)
     */
    private TipoAttivita(String descrizione) {
        this.descrizione = descrizione;
    }

    /** 
     * @brief Restituisce la descrizione leggibile della tipologia.
     * 
     * @return descrizione testuale, mai null. 
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * @brief Restituisce la descrizione leggibile, usata dalle ComboBox JavaFX.
     * 
     * @return la stessa stringa di getDescrizione().
     * 
     * @see getDescrizione()
     */
    @Override
    public String toString() {
        return descrizione;
    }
}