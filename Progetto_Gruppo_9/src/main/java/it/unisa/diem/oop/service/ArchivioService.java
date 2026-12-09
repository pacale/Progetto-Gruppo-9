package it.unisa.diem.oop.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.persistence.ArchivioRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * @brief Coordina lo stato complessivo dell'archivio (aule, docenti, prenotazioni) in memoria.
 *
 * Responsabilità:
 * - caricare i dati iniziali dal repository all'avvio;
 * - fornire l'istante corrente tramite un Clock, per distinguere
 *   prenotazioni passate da quelle in corso o future (e per renderlo
 *   controllabile nei test JUnit);
 * - eseguire ogni modifica secondo lo schema "salva o ripristina": se la
 *   scrittura su file fallisce, lo stato in memoria torna quello precedente
 *   all'operazione.
 *
 * Le collezioni interne sono accessibili solo ai servizi dello stesso package
 * (GestioneAule, GestioneDocenti, GestionePrenotazioni).
 *
 * @invariant repository != null && clock != null
 * @invariant aule, docenti e prenotazioni non sono mai null
 * @invariant per ogni coppia (k, a) in aule: k è il codice normalizzato di a
 * @invariant per ogni coppia (k, d) in docenti: k è l'e-mail normalizzata di d
 * @invariant non esistono due prenotazioni p, q con p.getId() diverso da q.getId() e p.confliggeCon(q)
 * @invariant ogni prenotazione attiva o futura si riferisce ad un'aula in aule
 *            e a un docente in docenti
 *
 * @see GestioneAule
 * @see GestioneDocenti
 * @see GestionePrenotazioni
 * @see ArchivioRepository
 */
public class ArchivioService {
    /// @brief Repository usato per caricare e salvare l'archivio. 
    private final ArchivioRepository repository;
    /// @brief Orologio da cui ricavare l'istante corrente. 
    private final Clock clock;
    /// @brief Aule correnti, indicizzate per codice normalizzato. 
    private Map<String, Aula> aule;
    /// @brief Docenti correnti, indicizzati per e-mail normalizzata. 
    private Map<String, Docente> docenti;
    /// @brief Tutte le prenotazioni, comprese le passate conservate come storico. 
    private List<Prenotazione> prenotazioni;

    /*!
     * @brief Crea il servizio usando l'orologio di sistema.
     *
     * @param[in] repository repository da cui caricare e su cui salvare i dati.
     *
     * @pre  repository != null
     *
     * @post l'archivio in memoria è vuoto finché non si invoca caricaDatiIniziali()
     *
     * @see ArchivioService(ArchivioRepository, Clock)
     */
    public ArchivioService(ArchivioRepository repository) {
        this(repository, Clock.systemDefaultZone());
    }

    /*!
     * @brief Crea il servizio con un orologio esplicito.
     *
     * @param[in] repository repository da cui caricare e su cui salvare i dati.
     * @param[in] clock orologio da cui ricavare l'istante corrente.
     *
     * @pre  repository != null && clock != null
     *
     * @post l'archivio in memoria è vuoto finché non si invoca caricaDatiIniziali()
     */
    public ArchivioService(ArchivioRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
        this.aule = new LinkedHashMap<>();
        this.docenti = new LinkedHashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Carica aule, docenti e prenotazioni dal repository, sostituendo lo stato in memoria.
     *
     * I dati letti sono assunti coerenti con gli invarianti della classe: non viene verificato
     * nulla (conflitti, riferimenti ad aule o docenti mancanti). Se due aule o due docenti
     * hanno la stessa chiave, l'ultimo letto sostituisce i precedenti.
     *
     * @pre  nessuna.
     *
     * @post se il metodo termina normalmente, lo stato in memoria rispecchia l'archivio
     *       (vuoto se l'archivio non esiste).
     * @post se viene sollevata l'eccezione, lo stato in memoria e l'archivio su disco sono invariati.
     *
     * @throws PersistenzaException se l'archivio esiste ma è illeggibile o malformato.
     * 
     * @see it.unisa.diem.oop.persistence.ArchivioRepository#caricaAule()
     * @see it.unisa.diem.oop.persistence.ArchivioRepository#caricaDocenti()
     * @see it.unisa.diem.oop.persistence.ArchivioRepository#caricaPrenotazioni()
     * @see it.unisa.diem.oop.app.Main
     */
    public void caricaDatiIniziali() throws PersistenzaException {
        List<Aula> auleLette = repository.caricaAule();
        List<Docente> docentiLetti = repository.caricaDocenti();
        List<Prenotazione> prenotazioniLette = repository.caricaPrenotazioni();

        aule.clear(); //clear per eliminare aule lette precedentemente
        for (Aula a : auleLette) //per inserire le aule lette
            aule.put(a.getCodice(), a);
        docenti.clear();
        for (Docente d : docentiLetti) 
            docenti.put(d.getEmail(), d);
        prenotazioni.clear();
        prenotazioni.addAll(prenotazioniLette);
    }

    /**
     * @brief Restituisce l'istante corrente secondo il Clock del servizio.
     * 
     * @return LocalDateTime corrente, mai null.
     * 
     * @see it.unisa.diem.oop.model.Prenotazione#isAttivaOFutura(LocalDateTime)
     */
    public LocalDateTime getIstanteCorrente() {
        return LocalDateTime.now(clock);
    }

    /*!
     * @brief Esegue una modifica dello stato in memoria e la salva; in caso di errore la annulla.
     * 
     * Sequenza: backup delle tre collezioni → esecuzione di operazione →
     * repository.salvaTutto(...). Se il salvataggio fallisce, ripristina i backup
     * e rilancia l'eccezione.
     *
     * @param[in] operazione modifica da applicare alle collezioni interne.
     *
     * @pre  operazione != null
     * @pre  operazione non viola gli invarianti della classe (le verifiche di dominio
     *       vanno fatte PRIMA di invocare questo metodo)
     *
     * @post se il metodo termina normalmente, memoria e file contengono lo stato modificato.
     * @post se viene sollevata un'eccezione, la memoria ha lo stesso contenuto (stessi elementi,
     *       stesso ordine) precedente alla chiamata e il file è nello stato garantito dal repository
     *       in caso di errore di salvataggio (invariato).
     *
     * @throws PersistenzaException se il salvataggio su file fallisce.
     *
     * @see ripristinaBackup(Map, Map, List)
     * @see it.unisa.diem.oop.persistence.ArchivioRepository#salvaTutto(List, List, List)
     */
    public void salvaORollback(Runnable operazione) throws PersistenzaException {
        Map<String, Aula> backupAule = creaBackupAule();
        Map<String, Docente> backupDocenti = creaBackupDocenti();
        List<Prenotazione> backupPrenotazioni = creaBackupPrenotazioni();
        try {
            operazione.run();
            repository.salvaTutto(new ArrayList<>(aule.values()), new ArrayList<>(docenti.values()), prenotazioni);
        } catch (PersistenzaException | RuntimeException e) {
            ripristinaBackup(backupAule, backupDocenti, backupPrenotazioni);
            throw e;
        }
    }

    /**
     * @brief Restituisce la mappa interna delle aule (visibilità package).
     *
     * @post la mappa restituita è sempre la stessa istanza: anche dopo un ripristino
     *       i riferimenti ottenuti in precedenza restano validi.
     *
     * @return riferimento diretto alla mappa interna, mai null.
     *
     * @note Le modifiche devono essere eseguite dentro l'operazione passata a
     *       salvaORollback(Runnable): altrimenti non vengono salvate su file né annullate in caso di errore.
     *
     * @see #salvaORollback(Runnable)
     */
    Map<String, Aula> getAuleInterne() {
        return aule;
    }

    /**
     * @brief Restituisce la mappa interna dei docenti (visibilità package).
     *
     * @post la mappa restituita è sempre la stessa istanza: anche dopo un ripristino
     *       i riferimenti ottenuti in precedenza restano validi.
     *
     * @return riferimento diretto alla mappa interna, mai null.
     *
     * @note Le modifiche devono essere eseguite dentro l'operazione passata a
     *       salvaORollback(Runnable): altrimenti non vengono salvate su file né annullate in caso di errore.
     *
     * @see #salvaORollback(Runnable)
     */
    Map<String, Docente> getDocentiInterni() {
        return docenti;
    }

    /**
     * @brief Restituisce la lista interna delle prenotazioni (visibilità package).
     *
     * @post la lista restituita è sempre la stessa istanza: anche dopo un ripristino
     *       i riferimenti ottenuti in precedenza restano validi.
     *
     * @return riferimento diretto alla lista interna, mai null.
     *
     * @note Le modifiche devono essere eseguite dentro l'operazione passata a
     *       salvaORollback(Runnable): altrimenti non vengono salvate su file né annullate in caso di errore.
     *
     * @see #salvaORollback(Runnable)
     */
    List<Prenotazione> getPrenotazioniInterne() {
        return prenotazioni;
    }

    /**
     * @brief Crea una copia della mappa delle aule da usare come backup.
     * 
     * @post il risultato è una nuova mappa con le stesse coppie di aule (copia superficiale:
     *       le Aula sono immutabili).
     * 
     * @return copia della mappa delle aule.
     */
    private Map<String, Aula> creaBackupAule() {
        return new LinkedHashMap<>(aule);
    }

    /**
     * @brief Crea una copia della mappa dei docenti da usare come backup.
     * 
     * @post il risultato è una nuova mappa con le stesse coppie di docenti.
     * 
     * @return copia della mappa dei docenti.
     */
    private Map<String, Docente> creaBackupDocenti() {
        return new LinkedHashMap<>(docenti);
    }

    /**
     * @brief Crea una copia della lista delle prenotazioni da usare come backup.
     * 
     * @post il risultato è una nuova lista con le stesse prenotazioni nello stesso ordine.
     * 
     * @return copia della lista delle prenotazioni.
     */
    private List<Prenotazione> creaBackupPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /*!
     * @brief Ripristina lo stato in memoria a partire dai backup.
     *
     * @param[in] backupAule         copia delle aule precedente all'operazione.
     * @param[in] backupDocenti      copia dei docenti precedente all'operazione.
     * @param[in] backupPrenotazioni copia delle prenotazioni precedente all'operazione.
     *
     * @pre  i tre backup sono stati ottenuti con creaBackupAule(), creaBackupDocenti(),
     *       creaBackupPrenotazioni() prima dell'operazione fallita.
     *
     * @post aule, docenti e prenotazioni hanno lo stesso contenuto dei backup.
     *
     * @see salvaORollback(Runnable)
     */
    private void ripristinaBackup(Map<String, Aula> backupAule, Map<String, Docente> backupDocenti, List<Prenotazione> backupPrenotazioni) {
        aule.clear();
        aule.putAll(backupAule);
        docenti.clear();
        docenti.putAll(backupDocenti);
        prenotazioni.clear();
        prenotazioni.addAll(backupPrenotazioni);
    }
}
