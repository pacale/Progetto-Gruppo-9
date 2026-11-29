
package it.unisa.diem.oop.exception;

/**
 * @brief Segnala che l'elemento richiesto non esiste nell'archivio.
 *
 * Viene sollevata quando si tenta di modificare, cancellare o referenziare
 * un'aula, un docente, una prenotazione o una serie ricorrente non presente.
 *
 * @see it.unisa.diem.oop.service.GestionePrenotazioni#cancellaSingola(String)
 * @see it.unisa.diem.oop.service.GestionePrenotazioni#cancellaSerieDaData(String, java.time.LocalDate)
 */
public class ElementoNonTrovatoException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce l'eccezione indicando l'elemento non trovato.
     *
     * @param[in] messaggio descrizione in italiano dell'elemento cercato.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public ElementoNonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
