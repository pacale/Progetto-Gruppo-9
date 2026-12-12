package it.unisa.diem.oop.service;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import it.unisa.diem.oop.exception.ConflittoPrenotazioneException;
import it.unisa.diem.oop.exception.ElementoNonTrovatoException;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

/**
 * @brief Implementa i casi d'uso UC11–UC14 relativi alle prenotazioni.
 *
 * - ricerca delle aule libere in una data/fascia oraria con eventuale capienza minima;
 * - inserimento singolo e ricorrente settimanale con verifica di non
 *   sovrapposizione su aula e docente: se anche una sola occorrenza è in
 *   conflitto viene rifiutata l'intera serie;
 * - elenco cronologico filtrabile per aula, docente, data e fascia oraria;
 * - cancellazione della singola occorrenza o delle occorrenze successive di una serie.
 *
 * @invariant archivio != null
 *
 * @see ArchivioService
 * @see it.unisa.diem.oop.controller.PrenotazioneController
 */
public class GestionePrenotazioni {

    /// @brief Servizio di archivio condiviso con gli altri servizi.
    private final ArchivioService archivio;
    
    /// @brief Formato delle date nei messaggi per l'utente.
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /*!
     * @brief Crea il servizio collegandolo all'archivio condiviso.
     *
     * @param[in] archivio servizio di archivio già caricato.
     *
     * @pre  archivio != null
     */
    public GestionePrenotazioni(ArchivioService archivio) {
        this.archivio = archivio;
    }

    /*!
     * @brief Restituisce le aule libere nella data e fascia oraria indicate.
     *
     * @param[in] data           data della ricerca.
     * @param[in] oraInizio      inizio della fascia oraria.
     * @param[in] oraFine        fine della fascia oraria.
     * @param[in] capienzaMinima capienza minima richiesta, oppure null per ignorarla.
     *
     * @pre nessuna: i parametri temporali sono validati dal metodo.
     * 
     * @post l'archivio non viene modificato.
     *
     * @return aule senza prenotazioni sovrapposte alla fascia e con capienza &gt;= capienzaMinima.
     *
     * @throws ValidazioneException se un parametro temporale manca o oraFine non segue oraInizio,
     *         o se capienzaMinima non è positiva.
     *
     * @see isAulaLibera(Aula, LocalDate, LocalTime, LocalTime)
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine,Integer capienzaMinima) throws ValidazioneException {
        if (data == null || oraInizio == null || oraFine == null)
            throw new ValidazioneException("Data, ora di inizio e ora di fine sono obbligatorie.");
        if (!oraInizio.isBefore(oraFine))
            throw new ValidazioneException("L'ora di fine deve essere successiva all'ora di inizio.");
        if (capienzaMinima != null && capienzaMinima <= 0)
            throw new ValidazioneException("La capienza minima deve essere un numero intero maggiore di zero.");

        List<Aula> libere = new ArrayList<>();
        for (Aula aula : archivio.getAuleInterne().values())
            if ((capienzaMinima == null || aula.getCapienza() >= capienzaMinima) && isAulaLibera(aula, data, oraInizio, oraFine))
                libere.add(aula);
        Collections.sort(libere);
        return libere;
    }

    /*!
     * @brief Registra una prenotazione singola dopo aver verificato l'assenza di conflitti.
     *
     * @param[in] codiceAula    codice dell'aula da prenotare.
     * @param[in] emailDocente  e-mail del docente responsabile.
     * @param[in] tipoAttivita  tipo di attività.
     * @param[in] denominazione denominazione dell'attività.
     * @param[in] data          giorno della prenotazione.
     * @param[in] oraInizio     ora di inizio.
     * @param[in] oraFine       ora di fine.
     *
     * @pre  nessuna: i dati sono validati dal metodo.
     * 
     * @post se il metodo termina normalmente, la prenotazione restituita è in archivio con un id
     *       univoco e serieId == null, e il file è aggiornato.
     * @post se viene sollevata un'eccezione, l'archivio è invariato.
     *
     * @return la prenotazione creata.
     *
     * @throws ElementoNonTrovatoException    se aula o docente non esistono.
     * @throws ValidazioneException           se i dati non rispettano RFD05.
     * @throws ConflittoPrenotazioneException se l'aula o il docente sono già occupati.
     * @throws PersistenzaException           se il salvataggio su file fallisce.
     *
     * @see verificaAssenzaConflitti(List)
     * @see generaIdUnivoco()
     */
    public Prenotazione inserisciSingola(String codiceAula, String emailDocente, TipoAttivita tipoAttivita, String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ElementoNonTrovatoException, ValidazioneException, ConflittoPrenotazioneException, PersistenzaException {
        Aula aula = trovaAulaEsistente(codiceAula);
        Docente docente = trovaDocenteEsistente(emailDocente);
        Prenotazione nuova = new Prenotazione(generaIdUnivoco(), null, aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, null);
        verificaAssenzaConflitti(Collections.singletonList(nuova));

        archivio.salvaORollback(() -> archivio.getPrenotazioniInterne().add(nuova));
        return nuova;
    }

    /*!
     * @brief Registra una serie ricorrente settimanale, tutta o niente.
     *
     * @param[in] codiceAula    codice dell'aula da prenotare.
     * @param[in] emailDocente  e-mail del docente responsabile.
     * @param[in] tipoAttivita  tipo di attività.
     * @param[in] denominazione denominazione dell'attività.
     * @param[in] dataInizio    data della prima occorrenza.
     * @param[in] dataTermine   data di termine della serie (strettamente successiva a dataInizio e non oltre un anno da essa).
     * @param[in] oraInizio     ora di inizio di ogni occorrenza.
     * @param[in] oraFine       ora di fine di ogni occorrenza.
     *
     * @pre nessuna: i dati sono validati dal metodo.
     * 
     * @post se il metodo termina normalmente, tutte le occorrenze settimanali da dataInizio a
     *       dataTermine sono in archivio con id distinti, stesso serieId e stessa dataTermineSerie.
     * @post se viene sollevata un'eccezione, nessuna occorrenza è stata registrata.
     *
     * @return lista delle occorrenze create, in ordine cronologico.
     *
     * @throws ElementoNonTrovatoException    se aula o docente non esistono.
     * @throws ValidazioneException           se i dati o l'intervallo di ricorrenza non sono validi (inclusa durata superiore a un anno).
     * @throws ConflittoPrenotazioneException se almeno un'occorrenza è in conflitto.
     * @throws PersistenzaException           se il salvataggio su file fallisce.
     *
     * @see generaDateSettimanali(LocalDate, LocalDate)
     * @see validaIntervalloRicorrenza(LocalDate, LocalDate)
     */
    public List<Prenotazione> inserisciRicorrente(String codiceAula, String emailDocente,TipoAttivita tipoAttivita, String denominazione,LocalDate dataInizio, LocalDate dataTermine,LocalTime oraInizio, LocalTime oraFine)throws ElementoNonTrovatoException, ValidazioneException, ConflittoPrenotazioneException,PersistenzaException {
        validaIntervalloRicorrenza(dataInizio, dataTermine);
        Aula aula = trovaAulaEsistente(codiceAula);
        Docente docente = trovaDocenteEsistente(emailDocente);

        String serieId = generaIdUnivoco();
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (LocalDate data : generaDateSettimanali(dataInizio, dataTermine))
            occorrenze.add(new Prenotazione(generaIdUnivoco(), serieId, aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, dataTermine));
        verificaAssenzaConflitti(occorrenze);

        archivio.salvaORollback(() -> archivio.getPrenotazioniInterne().addAll(occorrenze));
        return occorrenze;
    }

    /*!
     * @brief Restituisce le prenotazioni in ordine cronologico, filtrate sui parametri valorizzati.
     *
     * @param[in] codiceAula   codice dell'aula, oppure null per tutte.
     * @param[in] emailDocente e-mail del docente, oppure null per tutti.
     * @param[in] dataDa       primo giorno dell'intervallo (incluso), oppure null per nessun limite.
     * @param[in] dataA        ultimo giorno dell'intervallo (incluso), oppure null per nessun limite.
     * @param[in] oraInizio    inizio della fascia oraria, oppure null.
     * @param[in] oraFine      fine della fascia oraria, oppure null.
     *
     * @post l'archivio non viene modificato.
     *
     * @return lista ordinata secondo it.unisa.diem.oop.model.Prenotazione#compareTo.
     *
     * @throws ValidazioneException se dataDa è successiva a dataA, oppure se la fascia oraria
     *         è incompleta (solo un estremo) o incoerente.
     *
     * @see validaFiltriTemporali(LocalDate, LocalDate, LocalTime, LocalTime)
     * @see it.unisa.diem.oop.model.Prenotazione#eCompresaIn(LocalDate, LocalDate, LocalTime, LocalTime)
     */
    public List<Prenotazione> elencaFiltrate(String codiceAula, String emailDocente, LocalDate dataDa, LocalDate dataA, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        validaFiltriTemporali(dataDa, dataA, oraInizio, oraFine);
        String chiaveAula = codiceAula == null ? null : codiceAula.trim().toUpperCase();
        String chiaveDocente = emailDocente == null ? null : emailDocente.trim().toLowerCase();

        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioniInterne())
            if ((chiaveAula == null || p.getAula().getCodice().equals(chiaveAula)) && (chiaveDocente == null || p.getDocente().getEmail().equals(chiaveDocente)) && p.eCompresaIn(dataDa, dataA, oraInizio, oraFine))
                risultato.add(p);
        Collections.sort(risultato);
        return risultato;
    }

    /*!
     * @brief Cancella una singola prenotazione (passata, in corso o futura).
     *
     * @param[in] idPrenotazione id della prenotazione da cancellare.
     *
     * @pre  idPrenotazione != null
     * @pre  la conferma dell'utente è già stata acquisita dal controller
     * 
     * @post se il metodo termina normalmente, nessuna prenotazione ha id idPrenotazione.
     *
     * @throws ElementoNonTrovatoException se la prenotazione non esiste.
     * @throws PersistenzaException        se il salvataggio su file fallisce.
     */
    public void cancellaSingola(String idPrenotazione) throws ElementoNonTrovatoException, PersistenzaException {
        boolean trovata = false;
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            if (p.getId().equals(idPrenotazione)) {
                trovata = true;
            break;
            }
        }
        
        if (!trovata) {
            throw new ElementoNonTrovatoException("La prenotazione selezionata non esiste in archivio.");
        }

        archivio.salvaORollback(() -> archivio.getPrenotazioniInterne().removeIf(p -> p.getId().equals(idPrenotazione)));
    }

    /*!
     * @brief Cancella l'occorrenza indicata e tutte le occorrenze successive della serie.
     *
     * @param[in] serieId          identificativo della serie.
     * @param[in] dataDaCancellare data dell'occorrenza selezionata (inclusa).
     *
     * @pre  serieId != null && dataDaCancellare != null
     * 
     * @post se il metodo termina normalmente, nessuna occorrenza della serie ha data &gt;= dataDaCancellare;
     *       le occorrenze precedenti restano invariate.
     *
     * @return numero di occorrenze cancellate (&gt;= 1).
     *
     * @throws ElementoNonTrovatoException se la serie non esiste o non ha occorrenze da quella data.
     * @throws PersistenzaException        se il salvataggio su file fallisce.
     */
    public int cancellaSerieDaData(String serieId, LocalDate dataDaCancellare) throws ElementoNonTrovatoException, PersistenzaException {
        
        List<Prenotazione> daRimuovere = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            if (serieId.equals(p.getSerieId()) && !p.getData().isBefore(dataDaCancellare)) {
                daRimuovere.add(p);
            }
        }
        if (daRimuovere.isEmpty()) {
            throw new ElementoNonTrovatoException("Nessuna occorrenza della serie da cancellare a partire dal " + dataDaCancellare.format(FORMATO_DATA) + ".");
        }

        archivio.salvaORollback(() -> archivio.getPrenotazioniInterne().removeAll(daRimuovere));
        return daRimuovere.size();
    }

    /*!
     * @brief Recupera un'aula esistente dal codice.
     * 
     * @param[in] codiceAula codice dell'aula (case-insensitive).
     * 
     * @return l'aula corrispondente, mai null.
     * 
     * @throws ElementoNonTrovatoException se l'aula non è in archivio.
     */
    private Aula trovaAulaEsistente(String codiceAula) throws ElementoNonTrovatoException {
        Aula aula = codiceAula == null ? null : archivio.getAuleInterne().get(codiceAula.trim().toUpperCase());
        if (aula == null)
            throw new ElementoNonTrovatoException("L'aula " + codiceAula + " non esiste in archivio.");
        return aula;
    }

    /*!
     * @brief Recupera un docente esistente dall'e-mail.
     * 
     * @param[in] emailDocente e-mail del docente (case-insensitive).
     * 
     * @return il docente corrispondente, mai null.
     * 
     * @throws ElementoNonTrovatoException se il docente non è in archivio.
     */
    private Docente trovaDocenteEsistente(String emailDocente) throws ElementoNonTrovatoException {
        Docente docente = emailDocente == null ? null : archivio.getDocentiInterni().get(emailDocente.trim().toLowerCase());
        
        if (docente == null)
            throw new ElementoNonTrovatoException("Il docente " + emailDocente + " non esiste in archivio.");
        
        return docente;
    }

    /*!
     * @brief Genera le date settimanali di una serie, dallo stesso giorno della settimana di dataInizio.
     *
     * @param[in] dataInizio  data della prima occorrenza.
     * @param[in] dataTermine data di termine (inclusa se cade nello stesso giorno della settimana).
     *
     * @pre  dataInizio != null && dataTermine != null && dataInizio.isBefore(dataTermine)
     * 
     * @post il primo elemento è dataInizio, elementi consecutivi distano 7 giorni,
     *       l'ultimo elemento non supera dataTermine.
     *
     * @return lista ordinata delle date delle occorrenze (almeno un elemento).
     */
    private List<LocalDate> generaDateSettimanali(LocalDate dataInizio, LocalDate dataTermine) {
        List<LocalDate> date = new ArrayList<>();
        
        for (LocalDate data = dataInizio; !data.isAfter(dataTermine); data = data.plusWeeks(1))
            date.add(data);
        
        return date;
    }

    /*!
     * @brief Verifica che nessuna candidata sia in conflitto con le prenotazioni esistenti.
     *
     * @param[in] candidate prenotazioni da inserire (una o tutte le occorrenze di una serie).
     *
     * @pre  candidate != null && !candidate.isEmpty()
     *
     * @post l'archivio non viene modificato.
     *
     * @throws ConflittoPrenotazioneException al primo conflitto trovato, con la sua data e risorsa.
     *
     * @see it.unisa.diem.oop.model.Prenotazione#confliggeCon(Prenotazione)
     */
    private void verificaAssenzaConflitti(List<Prenotazione> candidate) throws ConflittoPrenotazioneException {
        // le candidate sono in ordine cronologico: il primo conflitto trovato è il primo in data
        for (Prenotazione candidata : candidate) {
            for (Prenotazione esistente : archivio.getPrenotazioniInterne()) {
                if (!candidata.confliggeCon(esistente)) continue;

                boolean stessaAula = candidata.getAula().equals(esistente.getAula());
                String risorsa = stessaAula ? "Aula " + candidata.getAula().getCodice(): "Docente " + candidata.getDocente().getEmail();
                
                String messaggio = (stessaAula
                        ? "L'aula " + candidata.getAula().getCodice() + " è già occupata"
                        : "Il docente " + candidata.getDocente().getEmail() + " è già impegnato")
                        + " il " + candidata.getData().format(FORMATO_DATA)
                        + " dalle " + esistente.getOraInizio() + " alle " + esistente.getOraFine()
                        + " (" + esistente.getDenominazione() + ").";
                throw new ConflittoPrenotazioneException(messaggio, candidata.getData(), risorsa);
            }
        }
    }

        /*!
     * @brief Controlla la coerenza dei filtri temporali.
     *
     * @param[in] dataDa    inizio dell'intervallo di date, oppure null.
     * @param[in] dataA     fine dell'intervallo di date, oppure null.
     * @param[in] oraInizio inizio fascia, oppure null.
     * @param[in] oraFine   fine fascia, oppure null.
     *
     * @post se il metodo termina normalmente, dataDa non è successiva a dataA (quando entrambe
     *       valorizzate) e oraInizio e oraFine sono entrambi null o entrambi valorizzati con
     *       oraInizio.isBefore(oraFine).
     *
     * @throws ValidazioneException se l'intervallo di date è invertito o la fascia è incompleta o incoerente.
     */
    private void validaFiltriTemporali(LocalDate dataDa, LocalDate dataA, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        if (dataDa != null && dataA != null && dataDa.isAfter(dataA))
            throw new ValidazioneException("La data \"Dal\" non può essere successiva alla data \"Al\".");
        if ((oraInizio == null) != (oraFine == null))
            throw new ValidazioneException("Per filtrare per fascia oraria indicare sia l'ora di inizio sia l'ora di fine.");
        if (oraInizio != null && !oraInizio.isBefore(oraFine))
            throw new ValidazioneException("L'ora di fine della fascia deve essere successiva all'ora di inizio.");
    }

    /*!
     * @brief Indica se un'aula non ha prenotazioni sovrapposte alla fascia indicata.
     *
     * @param[in] aula      aula da controllare.
     * @param[in] data      data della fascia.
     * @param[in] oraInizio inizio della fascia.
     * @param[in] oraFine   fine della fascia.
     *
     * @pre  tutti i parametri non null && oraInizio.isBefore(oraFine)
     *
     * @return true se nessuna prenotazione dell'aula si sovrappone alla fascia.
     *
     * @see it.unisa.diem.oop.model.Prenotazione#siSovrapponeA(LocalDate, LocalTime, LocalTime)
     */
    private boolean isAulaLibera(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            if (p.getAula().equals(aula) && p.siSovrapponeA(data, oraInizio, oraFine)) {
                return false;
            }
        }
        return true;
    }

    /*!
     * @brief Genera un identificativo univoco per una prenotazione o una serie.
     * 
     * @post il valore restituito è diverso da ogni id e serieId già presenti in archivio.
     * 
     * @return nuovo identificativo, mai null.
     */
    private String generaIdUnivoco() {
        return UUID.randomUUID().toString();
    }

    /*!
     * @brief Verifica che la data di termine segua strettamente la prima occorrenza e non superi un anno di durata.
     *
     * @param[in] dataInizio  data della prima occorrenza.
     * @param[in] dataTermine data di termine della serie.
     *
     * @post se il metodo termina normalmente, dataInizio.isBefore(dataTermine)e !dataTermine.isAfter(dataInizio.plusYears(1)).
     *
     * @throws ValidazioneException se una delle date è null o dataTermine non è successiva a dataInizio o la serie supera un anno dalla prima occorrenza..
     */
    private void validaIntervalloRicorrenza(LocalDate dataInizio, LocalDate dataTermine) throws ValidazioneException {
        if (dataInizio == null || dataTermine == null)
            throw new ValidazioneException("Per una prenotazione ricorrente indicare la data della prima occorrenza e la data di termine.");
        if (!dataInizio.isBefore(dataTermine))
            throw new ValidazioneException("La data di termine deve essere successiva alla data della prima occorrenza.");
         if (dataTermine.isAfter(dataInizio.plusYears(1)))
            throw new ValidazioneException("Una serie ricorrente non può durare più di un anno dalla prima occorrenza.");
    }
}