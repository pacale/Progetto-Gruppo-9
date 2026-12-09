package it.unisa.diem.oop.exception;

/**
 * @brief Segnala che un'operazione è stata bloccata per preservare l'integrità dell'archivio.
 *
 * Caso principale: cancellazione di un'aula o di un docente a cui sono
 * associate prenotazioni future o in corso.
 *
 * @see it.unisa.diem.oop.service.GestioneAule#cancella(String)
 * @see it.unisa.diem.oop.service.GestioneDocenti#cancella(String)
 */
public class OperazioneNonConsentitaException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /*!
     * @brief Costruisce l'eccezione spiegando perché l'operazione è vietata.
     *
     * @param[in] messaggio descrizione in italiano del vincolo che impedisce
     *                      l'operazione.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
}
