package it.unisa.diem.oop.exception;

/**
 * @brief Segnala un errore di I/O sull'archivio o un file illeggibile/malformato.
 *
 * Se sollevata in fase di caricamento, il file esistente non viene
 * sovrascritto e l'applicazione termina dopo aver mostrato il messaggio. Se sollevata in fase di salvataggio, lo stato in memoria viene
 * riportato a quello precedente l'operazione.
 *
 * @see it.unisa.diem.oop.persistence.ArchivioRepository
 * @see it.unisa.diem.oop.service.ArchivioService#salvaORollback(Runnable)
 */
public class PersistenzaException extends DominioException {

    /// @brief Versione di serializzazione della classe. 
    private static final long serialVersionUID = 1L;

    /*!
     * @brief Costruisce l'eccezione con il solo messaggio per l'utente.
     *
     * @param[in] messaggio descrizione in italiano del problema sul file.
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio) && getCause() == null
     */
    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

    /*!
     * @brief Costruisce l'eccezione conservando l'errore di I/O originario.
     *
     * @param[in] messaggio descrizione in italiano del problema sul file.
     * @param[in] causa     eccezione tecnica originaria (es. IOException,
     *                      ClassNotFoundException).
     *
     * @pre  messaggio != null && !messaggio.isEmpty()
     * @post getMessage().equals(messaggio) && getCause() == causa
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
