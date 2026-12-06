
package it.unisa.diem.oop.exception;

/**
 * @brief Segnala che i dati forniti non rispettano i vincoli di dominio.
 *
 * Casi tipici: campi obbligatori vuoti, e-mail in formato non valido,
 * capienza non positiva, ora di fine non successiva all'ora di inizio,
 * data di termine della ricorrenza non successiva alla prima occorrenza,
 * filtri orari incoerenti.
 *
 * @see it.unisa.diem.oop.model.Aula
 * @see it.unisa.diem.oop.model.Docente
 * @see it.unisa.diem.oop.model.Prenotazione
 */
public class ValidazioneException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /*!
     * @brief Costruisce l'eccezione con il messaggio che descrive il vincolo violato.
     *
     * @param[in] messaggio descrizione in italiano del campo errato e del motivo.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public ValidazioneException(String messaggio) {
        super(messaggio);
    }
}
