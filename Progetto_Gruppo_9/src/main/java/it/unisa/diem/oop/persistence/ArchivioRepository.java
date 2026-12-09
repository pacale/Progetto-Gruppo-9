
package it.unisa.diem.oop.persistence;

import java.util.List;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;

/**
 * @brief Contratto di persistenza di aule, docenti e prenotazioni, indipendente dal supporto.
 *
 * ArchivioService dipende da questa interfaccia e non da un formato concreto,
 * così che nei test JUnit si possa sostituire l'implementazione su file con
 * una in memoria. Regole comuni a tutte le implementazioni:
 * - se l'archivio non esiste, i metodi di caricamento restituiscono liste vuote;
 * - se l'archivio esiste ma è illeggibile o malformato, sollevano
 *   PersistenzaException senza modificarlo.
 * - il salvataggio è atomico: se fallisce, l'archivio resta nello stato precedente.
 *
 * @see FileArchivioRepository
 * @see it.unisa.diem.oop.service.ArchivioService
 */
public interface ArchivioRepository {

    /**
     * @brief Carica tutte le aule salvate.
     *
     * @pre  nessuna.
     * @post l'archivio persistente non viene modificato.
     *
     * @return lista (eventualmente vuota) delle aule; mai null.
     *
     * @throws PersistenzaException se l'archivio esiste ma è illeggibile o malformato.
     */
    List<Aula> caricaAule() throws PersistenzaException;

    /**
     * @brief Carica tutti i docenti salvati.
     *
     * @pre  nessuna.
     * @post l'archivio persistente non viene modificato.
     *
     * @return lista (eventualmente vuota) dei docenti; mai null.
     *
     * @throws PersistenzaException se l'archivio esiste ma è illeggibile o malformato.
     */
    List<Docente> caricaDocenti() throws PersistenzaException;

    /**
     * @brief Carica tutte le prenotazioni salvate, comprese quelle passate (storico).
     *
     * @pre  nessuna.
     * @post l'archivio persistente non viene modificato.
     *
     * @return lista (eventualmente vuota) delle prenotazioni; mai null.
     *
     * @throws PersistenzaException se l'archivio esiste ma è illeggibile o malformato.
     */
    List<Prenotazione> caricaPrenotazioni() throws PersistenzaException;

    /*!
     * @brief Salva in un'unica operazione lo stato completo dell'archivio.
     *
     * @param[in] aule         elenco completo delle aule da salvare.
     * @param[in] docenti      elenco completo dei docenti da salvare.
     * @param[in] prenotazioni elenco completo delle prenotazioni da salvare.
     *
     * @pre  aule != null && docenti != null && prenotazioni != null
     * @post se il metodo termina normalmente, caricaAule(), caricaDocenti() e
     *       caricaPrenotazioni() restituiscono liste con elementi equivalenti
     *       a quelli salvati e nello stesso ordine.
     * @post se viene sollevata l'eccezione, l'archivio persistente resta nello stato precedente
     *       (se non esisteva, continua a non esistere).
     * @post le liste passate come parametro non vengono modificate.
     * @post se l'archivio non esisteva, viene creato.
     *
     * @throws PersistenzaException se la scrittura non va a buon fine.
     */
    void salvaTutto(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws PersistenzaException;
}
