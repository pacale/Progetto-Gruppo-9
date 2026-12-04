package it.unisa.diem.oop.service;


import java.util.List;
import it.unisa.diem.oop.exception.DuplicatoException;
import it.unisa.diem.oop.exception.ElementoNonTrovatoException;
import it.unisa.diem.oop.exception.OperazioneNonConsentitaException;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.model.Docente;

/**
 * @brief Implementa i casi d'uso UC06–UC10 relativi ai docenti.
 *
 * - inserimento e modifica: rifiutano e-mail già presenti in archivio o in
 *   prenotazioni di docenti cancellati;
 * - modifica: aggiorna i dati del docente in tutte le prenotazioni associate,
 *   comprese le passate;
 * - cancellazione: bloccata se esistono prenotazioni future o in corso;
 * - elenco ordinato per cognome e nome e ricerca per cognome e/o e-mail
 *   case-insensitive.
 *
 * @invariant archivio != null
 *
 * @see ArchivioService
 * @see it.unisa.diem.oop.controller.DocenteController
 */
public class GestioneDocenti {

    /// @brief Servizio di archivio condiviso con gli altri servizi. */
    private final ArchivioService archivio;

    /*!
     * @brief Crea il servizio collegandolo all'archivio condiviso.
     *
     * @param[in] archivio servizio di archivio già caricato.
     *
     * @pre  archivio != null
     */
    public GestioneDocenti(ArchivioService archivio) {
        this.archivio = archivio;
    }

    /*!
     * @brief Inserisce un nuovo docente nell'archivio e salva su file.
     *
     * @param[in] docente docente da inserire (già validato dal costruttore di Docente).
     *
     * @pre  docente != null
     * 
     * @post se il metodo termina normalmente, elencaOrdinati() contiene docente e il file è aggiornato.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws DuplicatoException se l'e-mail è già in archivio o nello storico delle prenotazioni.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see isEmailInStorico(String)
     */
    public void inserisci(Docente docente) throws DuplicatoException, PersistenzaException {
       String email = docente.getEmail();
        if (archivio.getDocentiInterni().containsKey(email) || isEmailInStorico(email))
            throw new DuplicatoException("L'e-mail " + email + " è già associata a un docente.");

        archivio.salvaORollback(() -> archivio.getDocentiInterni().put(email, docente));
    }

    /*!
     * @brief Sostituisce un docente esistente e aggiorna le prenotazioni associate.
     *
     * @param[in] emailOriginale e-mail del docente da modificare.
     * @param[in] nuovoDocente   docente con i dati aggiornati (l'e-mail può cambiare).
     *
     * @pre  emailOriginale != null && nuovoDocente != null
     * 
     * @post se il metodo termina normalmente, tutte le prenotazioni (anche passate) che
     *       referenziavano il docente originale referenziano nuovoDocente.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws ElementoNonTrovatoException se non esiste un docente con emailOriginale.
     * @throws DuplicatoException se la nuova e-mail è diversa dall'originale e già in uso.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see aggiornaRiferimentiPrenotazioni(String, Docente)
     */
    public void modifica(String emailOriginale, Docente nuovoDocente)
            throws ElementoNonTrovatoException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Indica se il docente ha prenotazioni in corso o future.
     *
     * @param[in] email e-mail del docente (confrontata case-insensitive).
     *
     * @pre  email != null
     *
     * @return true se esiste almeno una prenotazione del docente con fine successiva all'istante corrente.
     */
    public boolean hasPrenotazioniAttive(String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Cancella un docente senza prenotazioni future o in corso.
     *
     * @param[in] email e-mail del docente da cancellare.
     *
     * @pre  email != null
     * @pre  la conferma dell'utente è già stata acquisita dal controller
     *
     * @post se il metodo termina normalmente, il docente non è più in archivio; le prenotazioni passate
     *       associate restano come storico.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws ElementoNonTrovatoException se il docente non esiste.
     * @throws OperazioneNonConsentitaException se il docente ha prenotazioni future o in corso.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see hasPrenotazioniAttive(String)
     */
    public void cancella(String email)
            throws ElementoNonTrovatoException, OperazioneNonConsentitaException, PersistenzaException {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e nome.
     * 
     * @post l'archivio non viene modificato.
     * 
     * @return nuova lista ordinata secondo Docente::compareTo.
     * 
     * @see it.unisa.diem.oop.model.Docente#compareTo(Docente)
     */
    public List<Docente> elencaOrdinati() {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Cerca i docenti per cognome e/o e-mail, mantenendo l'ordinamento.
     *
     * Se entrambi i filtri sono valorizzati devono essere soddisfatti entrambi.
     *
     * @param[in] cognome filtro sul cognome (case-insensitive), oppure null/vuoto.
     * @param[in] email   filtro sull'e-mail (case-insensitive), oppure null/vuoto.
     *
     * @post l'archivio non viene modificato.
     *
     * @return lista ordinata dei docenti che soddisfano i filtri; tutti se nessun filtro è valorizzato.
     *
     * @see corrispondeAiFiltri(Docente, String, String)
     */
    public List<Docente> cerca(String cognome, String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Indica se l'e-mail compare in prenotazioni di docenti non più presenti in archivio.
     * 
     * @param[in] email e-mail da cercare (case-insensitive).
     * 
     * @pre  email != null
     * 
     * @return true se l'e-mail è presente solo nello storico delle prenotazioni.
     */
    private boolean isEmailInStorico(String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Normalizza un'e-mail per usarla come chiave della mappa dei docenti.
     * 
     * @param[in] email e-mail grezza.
     * 
     * @pre  email != null
     * 
     * @return e-mail normalizzata, coerente con it.unisa.diem.oop.Docente#getEmail.
     */
    private String normalizzaEmail(String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Sostituisce il docente in tutte le prenotazioni che lo referenziano, comprese le passate.
     *
     * @param[in] emailOriginale e-mail del docente prima della modifica.
     * @param[in] nuovoDocente   docente aggiornato.
     *
     * @pre  invocato all'interno di ArchivioService::salvaORollback
     * 
     * @post ogni prenotazione p del docente originale è sostituita da p.conDocente(nuovoDocente).
     *
     * @see it.unisa.diem.oop.model.Prenotazione#conDocente(Docente)
     */
    private void aggiornaRiferimentiPrenotazioni(String emailOriginale, Docente nuovoDocente) {
        throw new UnsupportedOperationException("TODO");
    }

    /*!
     * @brief Verifica se un docente soddisfa i filtri di ricerca valorizzati.
     *
     * @param[in] docente docente da controllare.
     * @param[in] cognome filtro sul cognome, oppure null.
     * @param[in] email   filtro sull'e-mail, oppure null.
     *
     * @pre  docente != null
     *
     * @return true se docente soddisfa tutti i filtri non null.
     */
    private boolean corrispondeAiFiltri(Docente docente, String cognome, String email) {
        throw new UnsupportedOperationException("TODO");
    }
}
