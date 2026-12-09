package it.unisa.diem.oop.service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import it.unisa.diem.oop.exception.DuplicatoException;
import it.unisa.diem.oop.exception.ElementoNonTrovatoException;
import it.unisa.diem.oop.exception.OperazioneNonConsentitaException;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Prenotazione;
import java.util.Collections;

/**
 * @brief Implementa i casi d'uso UC01–UC05 relativi alle aule.
 *
 * - inserimento: rifiuta codici già presenti in archivio o in prenotazioni
 *   di aule cancellate;
 * - modifica: aggiorna i dati dell'aula in tutte le prenotazioni associate,
 *   comprese le passate;
 * - cancellazione: bloccata se esistono prenotazioni future o in corso;
 *   le passate restano come storico;
 * - visualizzazione e ricerca per nome, codice o capienza minima.
 *
 * Ogni modifica passa per it.unisa.diem.oop.service.ArchivioService#salvaORollback, quindi in caso di
 * errore l'archivio resta invariato.
 *
 * @invariant archivio != null
 *
 * @see ArchivioService
 * @see it.unisa.diem.oop.controller.AulaController
 */
public class GestioneAule {

    /// @brief Servizio di archivio condiviso con gli altri servizi. 
    private final ArchivioService archivio;

    /*!
     * @brief Crea il servizio collegandolo all'archivio condiviso.
     *
     * @param[in] archivio servizio di archivio già caricato.
     *
     * @pre archivio != null
     * 
     * @post il servizio opera sullo stato di archivio
     */
    public GestioneAule(ArchivioService archivio) {
        this.archivio = archivio;
    }

    /*!
     * @brief Inserisce una nuova aula nell'archivio e salva su file.
     *
     * @param[in] aula aula da inserire.
     *
     * @pre  aula != null
     * 
     * @post se il metodo termina normalmente, elencaTutte() contiene aula e il file è aggiornato.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws DuplicatoException se il codice è già presente in archivio o nello storico delle prenotazioni.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see isCodiceInStorico(String)
     */
    public void inserisci(Aula aula) throws DuplicatoException, PersistenzaException {
        String codice = aula.getCodice();
        if (archivio.getAuleInterne().containsKey(codice) || isCodiceInStorico(codice))
            throw new DuplicatoException("Il codice aula " + codice + " è già in uso.");

        archivio.salvaORollback(() -> archivio.getAuleInterne().put(codice, aula));
    }

    /*!
     * @brief Sostituisce un'aula esistente con i nuovi dati e aggiorna le prenotazioni associate.
     *
     * @param[in] codiceOriginale codice dell'aula da modificare.
     * @param[in] nuovaAula aula con i dati aggiornati (il codice può cambiare).
     *
     * @pre  codiceOriginale != null && nuovaAula != null
     * 
     * @post se il metodo termina normalmente, l'aula con codiceOriginale è sostituita da nuovaAula
     *       e tutte le prenotazioni che la referenziavano (anche passate) referenziano nuovaAula.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws ElementoNonTrovatoException se non esiste un'aula con codiceOriginale.
     * @throws DuplicatoException se il nuovo codice è diverso da quello originale e già in uso.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see aggiornaRiferimentiPrenotazioni(String, Aula)
     */
    public void modifica(String codiceOriginale, Aula nuovaAula) throws ElementoNonTrovatoException, DuplicatoException, PersistenzaException {
        String chiaveOriginale = normalizzaChiave(codiceOriginale);
        Map<String, Aula> aule = archivio.getAuleInterne();
        if (!aule.containsKey(chiaveOriginale))
            throw new ElementoNonTrovatoException("L'aula " + chiaveOriginale + " non esiste in archivio.");

        String nuovoCodice = nuovaAula.getCodice();
        if (!nuovoCodice.equals(chiaveOriginale) && (aule.containsKey(nuovoCodice) || isCodiceInStorico(nuovoCodice)))
            throw new DuplicatoException("Il codice aula " + nuovoCodice + " è già in uso.");

        archivio.salvaORollback(() -> { aule.remove(chiaveOriginale); aule.put(nuovoCodice, nuovaAula); aggiornaRiferimentiPrenotazioni(chiaveOriginale, nuovaAula); });
    }

    /*!
     * @brief Indica se l'aula ha prenotazioni in corso o future.
     *
     * @param[in] codice codice dell'aula (confrontato case-insensitive).
     *
     * @pre  codice != null
     *
     * @return true se esiste almeno una prenotazione dell'aula con fine successiva all'istante corrente.
     *
     * @see it.unisa.diem.oop.model.Prenotazione#isAttivaOFutura(java.time.LocalDateTime)
     */
    public boolean hasPrenotazioniAttive(String codice) {
        String chiave = normalizzaChiave(codice);
        LocalDateTime adesso = archivio.getIstanteCorrente();
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            if (p.getAula().getCodice().equals(chiave) && p.isAttivaOFutura(adesso)) {
                return true;
            }
        }
        return false;
    }

    /*!
     * @brief Cancella un'aula senza prenotazioni future o in corso.
     *
     * @param[in] codice codice dell'aula da cancellare.
     *
     * @pre  codice != null
     * @pre  la conferma dell'utente è già stata acquisita dal controller
     * 
     * @post se il metodo termina normalmente, l'aula non è più in archivio; le prenotazioni passate
     *       associate restano invariate come storico.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @throws ElementoNonTrovatoException se l'aula non esiste.
     * @throws OperazioneNonConsentitaException se l'aula ha prenotazioni future o in corso.
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see hasPrenotazioniAttive(String)
     */
    public void cancella(String codice) throws ElementoNonTrovatoException, OperazioneNonConsentitaException, PersistenzaException {
        String chiave = normalizzaChiave(codice);
        if (!archivio.getAuleInterne().containsKey(chiave))
            throw new ElementoNonTrovatoException("L'aula " + chiave + " non esiste in archivio.");
        if (hasPrenotazioniAttive(chiave))
            throw new OperazioneNonConsentitaException("Impossibile cancellare l'aula " + chiave + ": ha prenotazioni in corso o future.");

        archivio.salvaORollback(() -> archivio.getAuleInterne().remove(chiave));
    }

    /**
     * @brief Restituisce l'elenco di tutte le aule in archivio ordinate per nome.
     * 
     * @post l'archivio non viene modificato.
     * 
     * @return nuova lista (eventualmente vuota) delle aule; modificarla non altera l'archivio.
     */
    public List<Aula> elencaTutte() {
        List<Aula> elenco = new ArrayList<>(archivio.getAuleInterne().values());
        Collections.sort(elenco);
        return elenco;
    }

    /*!
     * @brief Cerca le aule che soddisfano tutti i filtri valorizzati.
     *
     * @param[in] nome sottostringa del nome (case-insensitive), oppure null/vuoto per ignorarla.
     * @param[in] codice sottostringa del codice (case-insensitive), oppure null/vuoto per ignorarla.
     * @param[in] capienzaMinima capienza minima richiesta, oppure null per ignorarla.
     *
     * @pre  nessuna: capienzaMinima è validata dal metodo.
     * 
     * @post l'archivio non viene modificato.
     *
     * @return lista delle aule che soddisfano i filtri; tutte le aule se nessun filtro è valorizzato.
     *
     * @throws ValidazioneException se capienzaMinima non è positiva.
     *
     * @see corrispondeAiFiltri(Aula, String, String, Integer)
     */
    public List<Aula> cerca(String nome, String codice, Integer capienzaMinima) throws ValidazioneException {
        if (capienzaMinima != null && capienzaMinima <= 0)
            throw new ValidazioneException("La capienza minima deve essere un numero intero maggiore di zero.");

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : elencaTutte())
            if (corrispondeAiFiltri(aula, nome, codice, capienzaMinima)) risultato.add(aula);
        return risultato;
    }

    /*!
     * @brief Normalizza un codice per usarlo come chiave della mappa delle aule.
     * 
     * @param[in] codice codice grezzo.
     * 
     * @pre  codice != null
     * 
     * @return codice normalizzato, coerente con Aula::getCodice.
     */
    private String normalizzaChiave(String codice) {
        return codice.trim().toUpperCase();
    }

    /*!
     * @brief Sostituisce l'aula in tutte le prenotazioni che la referenziano, comprese le passate.
     *
     * @param[in] codiceOriginale codice dell'aula prima della modifica.
     * @param[in] nuovaAula aula aggiornata.
     *
     * @pre  invocato all'interno di it.unisa.diem.oop.service.ArchivioService#salvaORollback.
     * 
     * @post ogni prenotazione p con p.getAula().getCodice() uguale a codiceOriginale è sostituita
     *       da p.conAula(nuovaAula).
     *
     * @see it.unisa.diem.oop.model.Prenotazione#conAula(Aula)
     */
    private void aggiornaRiferimentiPrenotazioni(String codiceOriginale, Aula nuovaAula) {
        List<Prenotazione> prenotazioni = archivio.getPrenotazioniInterne();
        for (int i = 0; i < prenotazioni.size(); i++) {
            Prenotazione p = prenotazioni.get(i);
            if (!p.getAula().getCodice().equals(codiceOriginale)) continue;
            try {
                prenotazioni.set(i, p.conAula(nuovaAula));
            } catch (ValidazioneException e) {
                throw new IllegalStateException(e);   
            }
        }
    }

    /*!
     * @brief Verifica se un'aula soddisfa i filtri di ricerca valorizzati.
     *
     * @param[in] aula aula da controllare.
     * @param[in] nome filtro sul nome, oppure null.
     * @param[in] codice filtro sul codice, oppure null.
     * @param[in] capienzaMinima filtro sulla capienza, oppure null.
     *
     * @pre  aula != null
     *
     * @return true se aula soddisfa tutti i filtri non null.
     */
    private boolean corrispondeAiFiltri(Aula aula, String nome, String codice, Integer capienzaMinima) {
        return contieneIgnorandoMaiuscole(aula.getNome(), nome) && contieneIgnorandoMaiuscole(aula.getCodice(), codice) && (capienzaMinima == null || aula.getCapienza() >= capienzaMinima);
    }

    /*!
     * @brief Indica se il codice compare in prenotazioni di aule non più presenti in archivio.
     *
     * @param[in] codice codice da cercare (case-insensitive).
     *
     * @pre  codice != null
     *
     * @return true se esiste una prenotazione storica con quel codice aula e l'aula non è in archivio.
     *
     * @see inserisci(Aula)
     * @see modifica(String, Aula)
     */
    private boolean isCodiceInStorico(String codice) {
        String chiave = normalizzaChiave(codice);
        if (archivio.getAuleInterne().containsKey(chiave)) {
            return false;
        }
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            if (p.getAula().getCodice().equals(chiave)) {
                return true;
            }
        }
        return false;
    }

    /*!
     * @brief Indica se testo contiene filtro, senza distinguere maiuscole e minuscole.
     *
     * @pre testo != null.
     *
     * @param[in] testo  testo in cui cercare (non null).
     * @param[in] filtro sottostringa da cercare, oppure null/vuoto per non filtrare.
     *
     * @return true se il filtro è assente o è contenuto in testo.
     */
    private static boolean contieneIgnorandoMaiuscole(String testo, String filtro) {
        return filtro == null || filtro.trim().isEmpty() || testo.toLowerCase().contains(filtro.trim().toLowerCase());
    }
}
