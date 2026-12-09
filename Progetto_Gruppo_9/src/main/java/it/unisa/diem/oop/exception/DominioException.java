package it.unisa.diem.oop.exception;

/**
 * @brief Eccezione base controllata per gli errori di dominio e di I/O dell'applicazione.
 *
 * Tutte le eccezioni specifiche del progetto (validazione, duplicati, elementi
 * non trovati, conflitti, operazioni non consentite, persistenza) estendono
 * questa classe, così che un controller possa gestirle con un unico blocco
 * catch e mostrare il messaggio restituito da getMessage().
 *
 * @invariant getMessage() restituisce un testo in italiano comprensibile
 *            all'utente finale.
 *
 * @see ValidazioneException
 * @see DuplicatoException
 * @see ElementoNonTrovatoException
 * @see ConflittoPrenotazioneException
 * @see OperazioneNonConsentitaException
 * @see PersistenzaException
 */
public class DominioException extends Exception {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /*!
     * @brief Costruisce l'eccezione con un messaggio destinato all'utente.
     *
     * @param[in] messaggio descrizione dell'errore in italiano.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio) && getCause() == null
     */
    public DominioException(String messaggio) {
        super(messaggio);
    }

    /*!
     * @brief Costruisce l'eccezione con un messaggio e la causa tecnica originaria.
     *
     * La causa viene conservata ma non deve essere mostrata all'utente.
     *
     * @param[in] messaggio descrizione dell'errore in italiano.
     * @param[in] causa     eccezione che ha provocato l'errore.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio) && getCause() == causa
     */
    public DominioException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}