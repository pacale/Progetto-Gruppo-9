package it.unisa.diem.oop.model;

import it.unisa.diem.oop.exception.ValidazioneException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * @brief Modella una singola prenotazione di un'aula o una singola occorrenza di una serie ricorrente.
 *
 * Una prenotazione ricorrente settimanale è memorizzata come un insieme di
 * istanze di Prenotazione, una per occorrenza, che condividono lo stesso
 * serieId e la stessa dataTermineSerie. L'ordinamento naturale
 * è per data e ora di inizio e, a parità, per id.
 *
 * Due prenotazioni si sovrappongono se i loro intervalli hanno una parte in
 * comune; se la fine di una coincide con l'inizio dell'altra NON c'è
 * sovrapposizione.
 *
 * @invariant id != null && !id.trim().isEmpty()
 * @invariant aula != null && docente != null && tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant data != null && oraInizio != null && oraFine != null
 * @invariant oraInizio.isBefore(oraFine)
 * @invariant (serieId == null) == (dataTermineSerie == null)
 * @invariant serieId != null implica !data.isAfter(dataTermineSerie)
 * @invariant i campi non cambiano dopo la costruzione (classe immutabile)
 *
 * @see it.unisa.diem.oop.service.GestionePrenotazioni
 */
public class Prenotazione implements Serializable, Comparable<Prenotazione> {
    /// @brief Versione di serializzazione, necessaria per la persistenza su file.
    private static final long serialVersionUID = 1L;

    /// @brief Identificativo univoco della prenotazione, generato dal sistema.
    private final String id;
    /// @brief Identificativo della serie ricorrente; null se la prenotazione è singola.
    private final String serieId;
    /// @brief Data di termine della serie ricorrente; null se la prenotazione è singola.
    private final LocalDate dataTermineSerie;
    /// @brief Aula prenotata.
    private final Aula aula;
    /// @brief Docente responsabile dell'attività.
    private final Docente docente;
    /// @brief Tipologia dell'attività svolta.
    private final TipoAttivita tipoAttivita;
    /// @brief Denominazione dell'attività
    private final String denominazione;
    /// @brief Giorno in cui si svolge l'attività.       
    private final LocalDate data;
    ///@brief Ora di inizio (formato HH:mm).
    private final LocalTime oraInizio;
    /// @brief Ora di fine (formato HH:mm), strettamente successiva a oraInizio.
    private final LocalTime oraFine;
    
    /*!
     * @brief Costruisce una prenotazione validandone i dati.
     *
     * @param[in] id               identificativo univoco generato dal sistema.
     * @param[in] serieId          identificativo di serie, oppure null per una prenotazione singola.
     * @param[in] aula             aula prenotata.
     * @param[in] docente          docente responsabile.
     * @param[in] tipoAttivita     tipologia dell'attività.
     * @param[in] denominazione    denominazione dell'attività (non vuota).
     * @param[in] data             giorno dell'attività.
     * @param[in] oraInizio        ora di inizio.
     * @param[in] oraFine          ora di fine (successiva a oraInizio).
     * @param[in] dataTermineSerie data di termine della serie, oppure null per una prenotazione singola.
     *
     * @pre  nessuna: i vincoli sui parametri sono verificati dal costruttore.
     * 
     * @post tutti i getter restituiscono i valori forniti
     * @post isRicorrente() == (serieId != null)
     *
     * @throws ValidazioneException se un campo obbligatorio è null/vuoto, se oraFine non segue oraInizio,
     *         se serieId e dataTermineSerie non sono entrambi null o entrambi valorizzati,
     *         o se data è successiva a dataTermineSerie.
     *
     * @see validaDati(String, Aula, Docente, TipoAttivita, String, LocalDate, LocalTime, LocalTime)
     */
    public Prenotazione(String id, String serieId, Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine, LocalDate dataTermineSerie) throws ValidazioneException {
        
        validaDati(id, aula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine);  
        
        if ((serieId == null) != (dataTermineSerie == null))
            
            throw new ValidazioneException("Identificativo di serie e data di termine devono essere entrambi presenti o entrambi assenti.");
        
        if (dataTermineSerie != null && data.isAfter(dataTermineSerie))
            
            throw new ValidazioneException("La data dell'occorrenza non può essere successiva alla data di termine della serie.");

        
        this.id = id;
        this.serieId = serieId;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.dataTermineSerie = dataTermineSerie;
    }
    
    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * 
     * @return id, mai null.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * 
     * @return serieId, oppure null se la prenotazione è singola.
     * 
     * @see isRicorrente()
     */
    public String getSerieId() {
        return serieId;
    }

    /**
     * @brief Indica se la prenotazione è un'occorrenza di una serie ricorrente.
     * 
     * @return true se serieId != null, false se la prenotazione è singola.
     */
    public boolean isRicorrente() {
        return serieId != null;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * 
     * @return aula, mai null.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * 
     * @return docente, mai null.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la tipologia dell'attività.
     * 
     * @return tipo di attività, mai null.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * 
     * @return denominazione, mai null.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il giorno in cui si svolge l'attività.
     * 
     * @return data, mai null.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * 
     * @return ora di inizio, mai null.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * 
     * @return ora di fine, mai null.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce l'istante di fine combinando data e ora di fine.
     *
     * Serve a distinguere le prenotazioni passate da quelle in corso o future.
     *
     * @return LocalDateTime pari a data + oraFine.
     *
     * @see isAttivaOFutura(LocalDateTime)
     */
    public LocalDateTime getFineDateTime() {
        return LocalDateTime.of(data, oraFine);
    }

    /**
     * @brief Restituisce la data di termine della serie ricorrente.
     * 
     * @return data di termine, oppure null se la prenotazione è singola.
     */
    public LocalDate getDataTermineSerie() {
        return dataTermineSerie;
    }

   /*!
     * @brief Indica se la prenotazione è in corso o futura rispetto a un istante di riferimento.
     *
     * @param[in] riferimento istante rispetto a cui valutare (di norma it.unisa.diem.oop.service.ArchivioService#getIstanteCorrente()).
     *
     * @pre  riferimento != null
     * @post il metodo non modifica lo stato della prenotazione.
     *
     * @return true se getFineDateTime() è strettamente successivo a riferimento,
     *         false se la prenotazione è passata.
     *
     * @see getFineDateTime()
     * @see it.unisa.diem.oop.service.ArchivioService#getIstanteCorrente()
     */
    public boolean isAttivaOFutura(LocalDateTime riferimento) {
        return getFineDateTime().isAfter(riferimento);
    }

    /*!
     * @brief Verifica se la prenotazione si sovrappone a un intervallo dato nello stesso giorno.
     *
     * @param[in] altraData   giorno dell'intervallo da confrontare.
     * @param[in] altroInizio ora di inizio dell'intervallo.
     * @param[in] altraFine   ora di fine dell'intervallo.
     *
     * @pre  altraData != null && altroInizio != null && altraFine != null
     * @pre  altroInizio.isBefore(altraFine)
     *
     * @return true se data.equals(altraData) && oraInizio &lt; altraFine && altroInizio &lt; oraFine;
     *         false altrimenti (intervalli adiacenti NON si sovrappongono).
     *
     * @see confliggeCon(Prenotazione)
     */
    public boolean siSovrapponeA(LocalDate altraData, LocalTime altroInizio, LocalTime altraFine) {
        return data.equals(altraData) && oraInizio.isBefore(altraFine) && altroInizio.isBefore(oraFine);
    }

    /*!
     * @brief Verifica se questa prenotazione è in conflitto con un'altra (stessa aula o stesso docente).
     *
     * @param[in] altra prenotazione da confrontare.
     *
     * @pre  altra != null
     *
     * @post il metodo non modifica né this né altra.
     *
     * @return true se le due prenotazioni si sovrappongono temporalmente e condividono
     *         l'aula oppure il docente; false altrimenti.
     *
     * @see siSovrapponeA(LocalDate, LocalTime, LocalTime)
     * @see it.unisa.diem.oop.exception.ConflittoPrenotazioneException
     */
    public boolean confliggeCon(Prenotazione altra) {
         return siSovrapponeA(altra.data, altra.oraInizio, altra.oraFine) && (aula.equals(altra.aula) || docente.equals(altra.docente));
    }

     /*!
     * @brief Verifica se la prenotazione soddisfa un filtro per intervallo di date ed eventuale fascia oraria.
     *
     * La fascia oraria vale per ogni giorno dell'intervallo: la prenotazione è compresa
     * se la sua data è nell'intervallo e il suo orario è interamente dentro la fascia.
     *
     * @param[in] dataDa          primo giorno dell'intervallo (incluso), oppure null per nessun limite inferiore.
     * @param[in] dataA           ultimo giorno dell'intervallo (incluso), oppure null per nessun limite superiore.
     * @param[in] oraInizioFiltro inizio della fascia oraria, oppure null.
     * @param[in] oraFineFiltro   fine della fascia oraria, oppure null.
     *
     * @pre  se entrambe valorizzate, !dataDa.isAfter(dataA)
     * @pre  oraInizioFiltro e oraFineFiltro sono entrambi null o entrambi non null
     * @pre  se valorizzati, oraInizioFiltro.isBefore(oraFineFiltro)
     *
     * @post il metodo non modifica lo stato della prenotazione.
     *
     * @return true se (dataDa == null || !data.isBefore(dataDa)), (dataA == null || !data.isAfter(dataA))   *         e, se la fascia oraria è indicata, oraInizio &ge; oraInizioFiltro && oraFine &le; oraFineFiltro
     *         (la prenotazione è interamente contenuta nella fascia); false altrimenti.
     *
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#elencaFiltrate(String, String, LocalDate, LocalDate, LocalTime, LocalTime)
     */
    public boolean eCompresaIn(LocalDate dataDa, LocalDate dataA, LocalTime oraInizioFiltro, LocalTime oraFineFiltro) {
        if (dataDa != null && data.isBefore(dataDa))
            return false;
        if (dataA != null && data.isAfter(dataA))
            return false;
        if (oraInizioFiltro == null)
            return true;   // per precondizione anche oraFineFiltro è null
        return !oraInizio.isBefore(oraInizioFiltro) && !oraFine.isAfter(oraFineFiltro); //usiamo ! per rendere la condizione >= o <= a ora di inizio e a ora di fine
    }

    /*!
     * @brief Confronta due prenotazioni per data, ora di inizio e, a parità, per id.
     *
     * @param[in] altra prenotazione con cui confrontarsi.
     *
     * @pre  altra != null
     *
     * @return valore negativo, zero o positivo se this precede, è pari o segue altra.
     */
    @Override
    public int compareTo(Prenotazione altra) {
        int c = data.compareTo(altra.data);
        
        if (c == 0) c = oraInizio.compareTo(altra.oraInizio);
        return c != 0 ? c : id.compareTo(altra.id);
    }

    /*!
     * @brief Restituisce una copia della prenotazione con l'aula sostituita.
     *
     * Usato per propagare la modifica di un'aula a tutte le prenotazioni associate,
     * comprese quelle passate. L'istanza corrente non viene modificata.
     *
     * @param[in] nuovaAula aula aggiornata da associare.
     *
     * @pre  nessuna: la validità di nuovaAula è verificata dal costruttore.
     *
     * @post il risultato ha gli stessi campi di this tranne getAula() == nuovaAula
     *
     * @return nuova istanza di Prenotazione.
     *
     * @throws ValidazioneException se nuovaAula è null.
     *
     * @see it.unisa.diem.oop.service.GestioneAule#modifica(String, Aula)
     */
    public Prenotazione conAula(Aula nuovaAula) throws ValidazioneException {
        return new Prenotazione(id, serieId, nuovaAula, docente, tipoAttivita, denominazione, data, oraInizio, oraFine, dataTermineSerie);
    }

    /*!
     * @brief Restituisce una copia della prenotazione con il docente sostituito.
     *
     * @param[in] nuovoDocente docente aggiornato da associare.
     * 
     * @pre  nessuna: la validità di nuovoDocente è verificata dal costruttore.* @pre  nuovoDocente != null
     * 
     * @post il risultato ha gli stessi campi di this tranne getDocente() == nuovoDocente
     *
     * @return nuova istanza di Prenotazione.
     *
     * @throws ValidazioneException se nuovoDocente è null.
     *
     * @see it.unisa.diem.oop.service.GestioneDocenti#modifica(String, Docente)
     */
    public Prenotazione conDocente(Docente nuovoDocente) throws ValidazioneException {
        return new Prenotazione(id, serieId, aula, nuovoDocente, tipoAttivita, denominazione, data, oraInizio, oraFine, dataTermineSerie);
    }

    /*!
     * @brief Verifica i vincoli sui dati della prenotazione (RFD05).
     *
     * @param[in] id            identificativo da validare.
     * @param[in] aula          aula da validare.
     * @param[in] docente       docente da validare.
     * @param[in] tipoAttivita  tipo di attività da validare.
     * @param[in] denominazione denominazione da validare.
     * @param[in] data          data da validare.
     * @param[in] oraInizio     ora di inizio da validare.
     * @param[in] oraFine       ora di fine da validare.
     *
     * @pre nessuna.
     *
     * @post se il metodo termina normalmente, tutti i parametri sono non null,
     *       id e denominazione non sono vuoti e oraInizio.isBefore(oraFine).
     *
     * @throws ValidazioneException se almeno un vincolo è violato.
     */
    private void validaDati(String id, Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione, LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        
        if (id == null || id.trim().isEmpty())
            throw new ValidazioneException("L'identificativo della prenotazione non può essere vuoto.");
        
        if (aula == null)
            throw new ValidazioneException("L'aula della prenotazione è obbligatoria.");
        
        if (docente == null)
            throw new ValidazioneException("Il docente della prenotazione è obbligatorio.");
        
        if (tipoAttivita == null)
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        
        if (denominazione == null || denominazione.trim().isEmpty())
            throw new ValidazioneException("La denominazione dell'attività non può essere vuota.");
        
        if (data == null)
            throw new ValidazioneException("La data della prenotazione è obbligatoria.");
        
        if (oraInizio == null || oraFine == null)
            throw new ValidazioneException("Ora di inizio e ora di fine sono obbligatorie.");
        
        if (!oraInizio.isBefore(oraFine))
            throw new ValidazioneException("L'ora di fine deve essere successiva all'ora di inizio.");
    }
    
}
