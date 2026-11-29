package it.unisa.diem.oop.exception;

/**
 * @brief Segnala un tentativo di inserimento o modifica con una chiave già in uso.
 *
 * La chiave è considerata in uso se è presente nell'archivio corrente oppure
 * nelle prenotazioni storiche riferite ad aule o docenti cancellati. Il confronto è case-insensitive.
 *
 * @see it.unisa.diem.oop.service.GestioneAule#inserisci(it.unisa.diem.oop.model.Aula)
 * @see it.unisa.diem.oop.service.GestioneDocenti#inserisci(it.unisa.diem.oop.model.Docente)
 */
public class DuplicatoException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce l'eccezione indicando la chiave duplicata.
     *
     * @param[in] messaggio descrizione in italiano che riporta il codice o
     *                      l'e-mail già in uso.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio)
     */
    public DuplicatoException(String messaggio) {
        super(messaggio);
    }
}
