package it.unisa.diem.oop.controller;

import java.time.*;
import it.unisa.diem.oop.exception.*;
import it.unisa.diem.oop.model.*;
import it.unisa.diem.oop.service.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

/*!
 * @brief Gestisce ricerca disponibilità, inserimento, filtro e cancellazione delle prenotazioni.
 *
 * Usa GestioneAule e GestioneDocenti per popolare form e filtri e per
 * verificare che esista almeno un'aula e un docente prima di aprire il form
 * di inserimento. Per l'interfaccia utente dipende solo dalle interfacce VistaPrenotazioni,
 * VistaDisponibilita e VistaMessaggi, non da JavaFX.
 *
 * @invariant tutti gli attributi sono != null
 *
 * @see it.unisa.diem.oop.service.GestionePrenotazioni
 * @see it.unisa.diem.oop.controller.VistaPrenotazioni
 * @see it.unisa.diem.oop.controller.VistaDisponibilita
 */
public class PrenotazioneController {

    /// @brief Formato HH:mm a 24 ore; STRICT rifiuta valori come "24:00" o "9:5".
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    /// @brief Formato delle date nei messaggi per l'utente.
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /// @brief Servizio con la logica applicativa sulle prenotazioni. 
    private final GestionePrenotazioni gestionePrenotazioni;
    /// @brief Servizio aule, usato per popolare selettori e form. 
    private final GestioneAule gestioneAule;
    /// @brief Servizio docenti, usato per popolare selettori e form. 
    private final GestioneDocenti gestioneDocenti;
    /// @brief Canale per errori, informazioni e conferme verso l'utente. 
    private final VistaMessaggi vistaMessaggi;
    /// @brief Vista della sezione Prenotazioni. 
    private final VistaPrenotazioni vistaPrenotazioni;
    /// @brief Vista della sezione Ricerca disponibilità. 
    private final VistaDisponibilita vistaDisponibilita;

    /*!
     * @brief Crea il controller collegandolo a servizi e viste.
     *
     * @param[in] gestionePrenotazioni servizio prenotazioni.
     * @param[in] gestioneAule         servizio aule.
     * @param[in] gestioneDocenti      servizio docenti.
     * @param[in] vistaMessaggi        vista per i messaggi all'utente.
     * @param[in] vistaPrenotazioni    vista della sezione Prenotazioni.
     * @param[in] vistaDisponibilita   vista della sezione Ricerca disponibilità.
     *
     * @pre  tutti i parametri != null
     */
    public PrenotazioneController(GestionePrenotazioni gestionePrenotazioni, GestioneAule gestioneAule, GestioneDocenti gestioneDocenti, VistaMessaggi vistaMessaggi, VistaPrenotazioni vistaPrenotazioni, VistaDisponibilita vistaDisponibilita) {
        this.gestionePrenotazioni = gestionePrenotazioni;
        this.gestioneAule = gestioneAule;
        this.gestioneDocenti = gestioneDocenti;
        this.vistaMessaggi = vistaMessaggi;
        this.vistaPrenotazioni = vistaPrenotazioni;
        this.vistaDisponibilita = vistaDisponibilita;
    }

    /*!
     * @brief Mostra tutte le prenotazioni in ordine cronologico e aggiorna i selettori di filtro.
     * 
     * @post la vista mostra tutte le prenotazioni e i selettori di filtro sono aggiornati.
     *
     * @see it.unisa.diem.oop.controller.PrenotazioneController#aggiornaSelettoriEFiltri()
     */
    public void caricaPrenotazioni() {
        aggiornaSelettoriEFiltri();
    }

    /*!
     * @brief Applica i filtri scelti dall'utente all'elenco delle prenotazioni.
     *
     * @param[in] codiceAula     codice dell'aula, oppure null per tutte.
     * @param[in] emailDocente   e-mail del docente, oppure null per tutti.
     * @param[in] dataDa         primo giorno dell'intervallo, oppure null per nessun limite.
     * @param[in] dataA          ultimo giorno dell'intervallo, oppure null per nessun limite.
     * @param[in] oraInizioTesto inizio fascia come testo HH:mm, eventualmente vuoto.
     * @param[in] oraFineTesto   fine fascia come testo HH:mm, eventualmente vuoto.
     *
     * @post se i filtri sono validi la vista mostra le prenotazioni filtrate; altrimenti viene mostrato
     *       un errore e la tabella resta invariata.
     *
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#elencaFiltrate
     */
   public void filtraPrenotazioni(String codiceAula, String emailDocente, LocalDate dataDa, LocalDate dataA, String oraInizioTesto, String oraFineTesto) {
         try {

            LocalTime inizio = parseOraOpzionale(oraInizioTesto, "Ora inizio fascia");
            LocalTime fine = parseOraOpzionale(oraFineTesto, "Ora fine fascia");

            vistaPrenotazioni.mostraPrenotazioni(gestionePrenotazioni.elencaFiltrate(codiceAula, emailDocente, dataDa, dataA, inizio, fine));

        } catch (ValidazioneException e) {

            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }

    /*!
     * @brief Azzera i filtri e mostra di nuovo tutte le prenotazioni.
     *
     * @post i filtri della vista sono vuoti, i selettori sono aggiornati e la tabella contiene tutte le prenotazioni.
     * 
     * @see it.unisa.diem.oop.controller.VistaPrenotazioni#pulisciFiltri()
     */
    public void ripristinaFiltri() {
        
        vistaPrenotazioni.pulisciFiltri();
        aggiornaSelettoriEFiltri();
    }
    
    /*!
     * @brief Azzera i filtri della sezione Ricerca disponibilità e aggiorna selettori e tabella prenotazioni.
     *
     * @post i filtri della vista disponibilità sono ripristinati ai valori iniziali,
     *       i selettori di filtro sono aggiornati e la tabella prenotazioni mostra tutte le prenotazioni.
     *
     * @see VistaDisponibilita#pulisciFiltri()
     * @see aggiornaSelettoriEFiltri()
     */
    public void ripristinaFiltriDisponibilita() {
        
        vistaDisponibilita.pulisciFiltri();
        aggiornaSelettoriEFiltri();
    }

    /*!
     * @brief Cerca le aule libere nella data e fascia oraria indicate.
     *
     * @param[in] data                data della ricerca.
     * @param[in] oraInizioTesto      ora di inizio come testo HH:mm.
     * @param[in] oraFineTesto        ora di fine come testo HH:mm.
     * @param[in] capienzaMinimaTesto capienza minima come testo, eventualmente vuoto.
     *
     * @post se i parametri sono validi la vista disponibilità mostra le aule libere;
     *       altrimenti viene mostrato un errore.
     *
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#cercaAuleDisponibili
     */
    public void cercaAuleDisponibili(LocalDate data, String oraInizioTesto, String oraFineTesto, String capienzaMinimaTesto) {
        try {
            vistaDisponibilita.mostraAuleDisponibili(gestionePrenotazioni.cercaAuleDisponibili(data, parseOra(oraInizioTesto, "Ora di inizio"), parseOra(oraFineTesto, "Ora di fine"), parseCapienzaOpzionale(capienzaMinimaTesto)));
            
        } catch (ValidazioneException e) {
            
            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }

    /*!
     * @brief Apre il form di nuova prenotazione se esistono almeno un'aula e un docente.
     *
     * @post se aule o docenti sono assenti viene mostrato un errore; altrimenti il form è aperto.
     *
     * @see it.unisa.diem.oop.controller.VistaPrenotazioni#apriFormPrenotazione
     */
    public void apriFormInserimento() {
        
        List<Aula> aule = gestioneAule.elencaTutte();
        List<Docente> docenti = gestioneDocenti.elencaOrdinati();
        
        if (aule.isEmpty() || docenti.isEmpty()) {
            vistaMessaggi.mostraErrore("Per inserire una prenotazione serve almeno un'aula e almeno un docente in archivio.");
            return;
        }
        vistaPrenotazioni.apriFormPrenotazione(aule, docenti);
    }

    /*!
     * @brief Cancella la prenotazione selezionata, chiedendo la modalità se appartiene a una serie.
     *
     * @param[in] prenotazioneSelezionata prenotazione selezionata, oppure null se nessuna.
     *
     * @post se prenotazioneSelezionata è null viene mostrato un errore e l'archivio resta invariato;
     *       prenotazione singola: se l'utente conferma viene cancellata, altrimenti non accade nulla;
     *       occorrenza di serie: viene cancellata solo lei o lei e le successive, in base alla scelta
     *       (SOLO_OCCORRENZA oppure OCCORRENZE_SUCCESSIVE); con ANNULLA non accade nulla;
     *       in caso di successo i filtri sono azzerati, la tabella ricaricata e viene mostrato un messaggio;
     *       se il servizio rifiuta l'operazione (DominioException) viene mostrato il motivo.
     *
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#cancellaSingola
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#cancellaSerieDaData
     * @see it.unisa.diem.oop.controller.VistaPrenotazioni#chiediModalitaCancellazioneSerie
     */
    public void cancellaPrenotazione(Prenotazione prenotazioneSelezionata) {
        
        if (prenotazioneSelezionata == null) {
            vistaMessaggi.mostraErrore("Selezionare una prenotazione dalla tabella.");
            return;
        }
        
        Prenotazione p = prenotazioneSelezionata;
        
        try {
            String esito;
            
            if (!p.isRicorrente()) {
                
                if (!vistaMessaggi.chiediConferma("Cancellazione prenotazione", "Confermi la cancellazione di \"" + p.getDenominazione() + "\" del " + p.getData().format(FORMATO_DATA) + "?")){
                    return;
                }
                
                gestionePrenotazioni.cancellaSingola(p.getId());
                esito = "Prenotazione cancellata.";
                
            } else {
                
                switch (vistaPrenotazioni.chiediModalitaCancellazioneSerie(p)) {
                    case SOLO_OCCORRENZA:
                        gestionePrenotazioni.cancellaSingola(p.getId());
                        esito = "Occorrenza del " + p.getData().format(FORMATO_DATA) + " cancellata.";
                        break;
                        
                    case OCCORRENZE_SUCCESSIVE:
                        
                        int numero = gestionePrenotazioni.cancellaSerieDaData(p.getSerieId(), p.getData());
                        esito = "Cancellate " + numero + " occorrenze della serie.";
                        break;
                        
                    default:
                        return;   // ANNULLA
                        
                }
            }
            
            ripristinaFiltri();
            vistaMessaggi.mostraInfo(esito);
        } catch (DominioException e) {
            
            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }

    /*!
     * @brief Converte i dati del form e registra una prenotazione singola o ricorrente.
     *
     * @param[in] aula           aula selezionata, oppure null se nessuna.
     * @param[in] docente        docente selezionato, oppure null se nessuno.
     * @param[in] tipoAttivita   tipo di attività selezionato.
     * @param[in] denominazione  denominazione digitata.
     * @param[in] data           data (o prima occorrenza).
     * @param[in] oraInizioTesto ora di inizio come testo HH:mm.
     * @param[in] oraFineTesto   ora di fine come testo HH:mm.
     * @param[in] ricorrente     true se è richiesta la ricorrenza settimanale.
     * @param[in] dataTermine    data di termine della serie; ignorata se ricorrente è false.
     *
     * @post se restituisce true l'archivio contiene la/le nuove prenotazioni, i filtri sono azzerati,
     *       la tabella è ricaricata e viene mostrato un messaggio di conferma;
     *       se restituisce false l'archivio è invariato e il motivo è mostrato nel form tramite
     *       VistaPrenotazioni#mostraErroreForm(String).
     *
     * @return true se l'inserimento è riuscito (il form può chiudersi), false altrimenti
     *         (il form resta aperto con i campi compilati).
     *
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#inserisciSingola
     * @see it.unisa.diem.oop.service.GestionePrenotazioni#inserisciRicorrente
     */
    public boolean salvaPrenotazione(Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione, LocalDate data, String oraInizioTesto, String oraFineTesto, boolean ricorrente, LocalDate dataTermine) {
        
        try {
            
            if (aula == null || docente == null){
                throw new ValidazioneException("Selezionare un'aula e un docente.");
            
            }
            LocalTime inizio = parseOra(oraInizioTesto, "Ora di inizio");
            LocalTime fine = parseOra(oraFineTesto, "Ora di fine");
            
            String esito;
            if (ricorrente) {
                
                int numero = gestionePrenotazioni.inserisciRicorrente(aula.getCodice(), docente.getEmail(), tipoAttivita, denominazione, data, dataTermine, inizio, fine).size();
                esito = "Serie settimanale registrata: " + numero + " occorrenze.";
            } else {
                gestionePrenotazioni.inserisciSingola(aula.getCodice(), docente.getEmail(),
                        tipoAttivita, denominazione, data, inizio, fine);
                esito = "Prenotazione registrata.";
            }
            ripristinaFiltri();
            vistaMessaggi.mostraInfo(esito);
            return true;
        } catch (DominioException e) {
            vistaPrenotazioni.mostraErroreForm(e.getMessage());
            return false;
        }
    }

    /*!
     * @brief Converte un testo obbligatorio nel formato HH:mm in LocalTime, passaggio da string a LocalTime.
     *
     * @param[in] testo     testo da convertire.
     * @param[in] nomeCampo nome del campo, usato nel messaggio di errore.
     *
     * @return l'ora convertita, mai null.
     *
     * @throws ValidazioneException se il testo è null, vuoto o non rispetta il formato HH:mm (24 ore).
     */
    private LocalTime parseOra(String testo, String nomeCampo) throws ValidazioneException {
        
        if (testo == null || testo.trim().isEmpty())
            throw new ValidazioneException("Il campo " + nomeCampo + " è obbligatorio.");
        
        try {
            
            return LocalTime.parse(testo.trim(), FORMATO_ORA); //Toglie gli spazi all'inizio e alla fine e chiede a Java di leggere il testo secondo FORMATO_ORA
        } catch (DateTimeParseException e) {
            throw new ValidazioneException("Il campo " + nomeCampo + " deve essere nel formato HH:mm (24 ore), ad esempio 09:30.");
        }
    }

    /*!
     * @brief Converte un testo facoltativo nel formato HH:mm in LocalTime.
     *
     * @param[in] testo     testo da convertire, eventualmente null o vuoto.
     * @param[in] nomeCampo nome del campo, usato nel messaggio di errore.
     *
     * @return l'ora convertita, oppure null se testo è vuoto.
     *
     * @throws ValidazioneException se il testo non è vuoto e non rispetta il formato HH:mm.
     *
     * @see it.unisa.diem.oop.controller.PrenotazioneController#parseOra
     */
    private LocalTime parseOraOpzionale(String testo, String nomeCampo) throws ValidazioneException {
        return (testo == null || testo.trim().isEmpty()) ? null : parseOra(testo, nomeCampo);
    }

    /*!
     * @brief Converte la capienza minima facoltativa in intero.
     *
     * @param[in] testo testo da convertire, eventualmente null o vuoto.
     *
     * @return la capienza, oppure null se testo è vuoto.
     *
     * @throws ValidazioneException se il testo non è vuoto e non è un intero positivo.
     */
    private Integer parseCapienzaOpzionale(String testo) throws ValidazioneException {
         if (testo == null || testo.trim().isEmpty()) return null;
        try {
            int capienza = Integer.parseInt(testo.trim());
            if (capienza > 0) 
                return capienza;
        } catch (NumberFormatException e) {
            // stesso messaggio del caso non positivo, sotto
        }
        throw new ValidazioneException("La capienza minima deve essere un numero intero maggiore di zero.");
    }

    /*!
     * @brief Aggiorna i selettori di filtro con aule e docenti correnti e ricarica la tabella.
     * 
     * @see it.unisa.diem.oop.controller.VistaPrenotazioni#aggiornaSelettoriFiltro
     */
    private void aggiornaSelettoriEFiltri() {
        
        vistaPrenotazioni.aggiornaSelettoriFiltro(gestioneAule.elencaTutte(), gestioneDocenti.elencaOrdinati());
        
        filtraPrenotazioni(null, null, null, null, null, null);
    }
}

