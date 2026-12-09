package it.unisa.diem.oop.controller;

import it.unisa.diem.oop.exception.DominioException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.service.GestioneAule;


/**
 * @brief Gestisce le interazioni della sezione Aule delegando la logica a GestioneAule.
 *
 * Responsabilità: caricamento elenco, ricerca, ripristino filtri, apertura del
 * form di inserimento/modifica tramite VistaAule, salvataggio dei dati
 * inseriti, conferma ed esecuzione della cancellazione. Converte il testo
 * digitato in valori tipizzati e trasforma ogni DominioException in un
 * messaggio per l'utente. Per l'interfaccia utente dipende solo dalle interfacce VistaAule e
 * VistaMessaggi, non da JavaFX.
 *
 * @invariant gestioneAule != null && vistaMessaggi != null && vista != null
 *
 * @see GestioneAule
 * @see VistaAule
 * @see VistaMessaggi
 */

public class AulaController {
    
    /// @brief Servizio con la logica applicativa sulle aule. 
    private final GestioneAule gestioneAule;
    /// @brief Canale per errori, informazioni e conferme verso l'utente. 
    private final VistaMessaggi vistaMessaggi;
    /// @brief Vista della sezione Aule.
    private final VistaAule vista;
    
    /*!
     * @brief Crea il controller collegandolo al servizio e alle viste.
     * 
     * @param[in] gestioneAule  servizio aule.
     * @param[in] vistaMessaggi vista per i messaggi all'utente.
     * @param[in] vista         vista della sezione Aule.
     * 
     * @pre  tutti i parametri != null
     *
     * @post il controller è collegato al servizio e alle viste fornite
     */
    public AulaController(GestioneAule gestioneAule, VistaMessaggi vistaMessaggi, VistaAule vista) {
        this.gestioneAule = gestioneAule;
        this.vistaMessaggi = vistaMessaggi;
        this.vista = vista;
    }
    
    /*!
     * @brief Mostra nella vista l'elenco completo delle aule.
     * 
     * @post la vista mostra la lista restituita da
     *       it.unisa.diem.oop.service.GestioneAule#elencaTutte()
     * 
     * @see it.unisa.diem.oop.service.GestioneAule#elencaTutte()
     * 
     */
    public void caricaAule() {
        vista.mostraAule(gestioneAule.elencaTutte());
    }
    
    /*!
     * @brief Esegue la ricerca con i filtri digitati dall'utente.
     * 
     * @param[in] nome                filtro sul nome, eventualmente vuoto.
     * @param[in] codice              filtro sul codice, eventualmente vuoto.
     * @param[in] capienzaMinimaTesto capienza minima come testo, eventualmente vuoto.
     * 
     * @post se i filtri sono validi la vista mostra i risultati; altrimenti viene mostrato un errore
     *       e la tabella resta invariata.
     * 
     * @see it.unisa.diem.oop.service.GestioneAule#cerca
     * @see it.unisa.diem.oop.controller.AulaController#parseInteroOpzionale
     */
    public void cercaAule(String nome, String codice, String capienzaMinimaTesto) {
        try {
            Integer capienzaMinima = parseInteroOpzionale(capienzaMinimaTesto, "Capienza minima");
            vista.mostraAule(gestioneAule.cerca(nome, codice, capienzaMinima));
        } catch (ValidazioneException e) {
            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }
    
    /*!
     * @brief Azzera i filtri e mostra di nuovo l'elenco completo.
     * 
     * @post i filtri della vista sono vuoti e la tabella contiene tutte le aule.
     * 
     * @see it.unisa.diem.oop.controller.VistaAule#pulisciFiltri()
     */
    public void ripristinaFiltri() {
        vista.pulisciFiltri();
        caricaAule();
    }
    
    /*!
     * @brief Apre il form vuoto per l'inserimento di una nuova aula.
     *
     * @post il form di inserimento è aperto con campi vuoti.
     * 
     * @see it.unisa.diem.oop.controller.VistaAule#apriFormAula
     */
    public void apriFormInserimento() {
        vista.apriFormAula(null);
    }
    
    /*!
     * @brief Apre il form precompilato per la modifica dell'aula selezionata.
     * 
     * @param[in] aulaSelezionata aula selezionata in tabella, oppure null se nessuna.
     * 
     * @post se aulaSelezionata è null viene mostrato un errore e il form non viene aperto;
     *       altrimenti il form è aperto e precompilato con i dati di aulaSelezionata.
     */
    public void apriFormModifica(Aula aulaSelezionata) {
        if (aulaSelezionata == null) {
            vistaMessaggi.mostraErrore("Selezionare un'aula dalla tabella.");
            return;
        }
        vista.apriFormAula(aulaSelezionata);
    }
    
    /*!
     * @brief Chiede conferma e cancella l'aula selezionata.
     * 
     * @param[in] aulaSelezionata aula da cancellare, oppure null se nessuna.
     * 
     * @post se aulaSelezionata è null, o l'aula ha prenotazioni in corso o future, viene mostrato un errore
     *       e l'archivio resta invariato;
     *       se l'utente non conferma, non accade nulla;
     *       se l'utente conferma e la cancellazione riesce, l'aula è rimossa, la tabella ricaricata
     *       e viene mostrato un messaggio di conferma;
     *       se il servizio rifiuta l'operazione (DominioException), viene mostrato il motivo.
     * 
     * @see it.unisa.diem.oop.service.GestioneAule#cancella
     * @see it.unisa.diem.oop.controller.VistaMessaggi#chiediConferma
     * @see GestioneAule#hasPrenotazioniAttive(String)
     */
    public void cancellaAula(Aula aulaSelezionata) {
        if (aulaSelezionata == null) {
            vistaMessaggi.mostraErrore("Selezionare un'aula dalla tabella.");
            return;
        }
        String codice = aulaSelezionata.getCodice();
        // controllo anticipato: inutile chiedere conferma per un'operazione che verrebbe rifiutata
        if (gestioneAule.hasPrenotazioniAttive(codice)) {
            vistaMessaggi.mostraErrore("Impossibile cancellare l'aula " + codice + ": ha prenotazioni in corso o future.");
            return;
        }
        if (!vistaMessaggi.chiediConferma("Cancellazione aula", "Confermi la cancellazione dell'aula " + codice + "?"))
            return;
        try {
            gestioneAule.cancella(codice);
            notificaAggiornamentoVista();
            vistaMessaggi.mostraInfo("Aula " + codice + " cancellata.");
        } catch (DominioException e) {
            vistaMessaggi.mostraErrore(e.getMessage());
        }
    }
    
    /*!
     * @brief Converte i dati del form e inserisce o modifica l'aula.
     * 
     * @param[in] codiceOriginale codice dell'aula in modifica, oppure null per un inserimento.
     * @param[in] codice          codice digitato.
     * @param[in] nome            nome digitato.
     * @param[in] edificio        edificio digitato.
     * @param[in] pianoTesto      piano come testo (intero obbligatorio).
     * @param[in] capienzaTesto   capienza come testo (intero obbligatorio &gt; 0).
     * 
     * @post in caso di successo l'archivio è aggiornato, la tabella ricaricata (con filtri azzerati) e
     *       viene mostrato un messaggio di conferma;
     *       in caso di errore l'archivio è invariato e il motivo è mostrato nel form tramite
     *       VistaAule#mostraErroreForm(String).
     * 
     * @return true se l'operazione è riuscita (il form può chiudersi),
     *         false altrimenti (il form resta aperto con i campi compilati).
     *
     * @see it.unisa.diem.oop.service.GestioneAule#inserisci
     * @see it.unisa.diem.oop.service.GestioneAule#modifica
     * @see VistaAule#mostraErroreForm(String)
     */
    public boolean salvaAula(String codiceOriginale, String codice, String nome, String edificio, String pianoTesto, String capienzaTesto) {
        try {
            Aula aula = new Aula(codice, nome, edificio,parseInteroObbligatorio(pianoTesto, "Piano"),parseInteroObbligatorio(capienzaTesto, "Capienza"));
            if (codiceOriginale == null) gestioneAule.inserisci(aula);
            else gestioneAule.modifica(codiceOriginale, aula);
            notificaAggiornamentoVista();
            vistaMessaggi.mostraInfo(codiceOriginale == null ? "Aula " + aula.getCodice() + " inserita.": "Aula " + aula.getCodice() + " modificata.");
            return true;
        } catch (DominioException e) {
            vista.mostraErroreForm(e.getMessage());
            return false;
        }
    }
    
    /*!
     * @brief Converte un testo facoltativo in intero.
     * 
     * @param[in] testo     testo da convertire, eventualmente null o vuoto.
     * @param[in] nomeCampo nome del campo, usato nel messaggio di errore.
     * 
     * @return il valore intero, oppure null se testo è null o vuoto.
     * 
     * @throws ValidazioneException se il testo non è vuoto e non è un intero.
     */
    private Integer parseInteroOpzionale(String testo, String nomeCampo) throws ValidazioneException {
        return (testo == null || testo.trim().isEmpty()) ? null : parseInteroObbligatorio(testo, nomeCampo);
    }

    /*!
     * @brief Converte un testo obbligatorio in intero.
     * 
     * @param[in] testo     testo da convertire.
     * @param[in] nomeCampo nome del campo, usato nel messaggio di errore.
     * 
     * @return il valore intero.
     * 
     * @throws ValidazioneException se il testo è null, vuoto o non è un intero.
     */
    private int parseInteroObbligatorio(String testo, String nomeCampo) throws ValidazioneException {
        if (testo == null || testo.trim().isEmpty())
            throw new ValidazioneException("Il campo " + nomeCampo + " è obbligatorio.");
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException e) {
            throw new ValidazioneException("Il campo " + nomeCampo + " deve essere un numero intero.");
        }
    }

    /*!
     * @brief Azzera i filtri e ricarica la tabella dopo un'operazione andata a buon fine.
     *
     * @post i filtri della vista sono vuoti e la vista mostra lo stato aggiornato dell'archivio.
     */
    private void notificaAggiornamentoVista() {
        ripristinaFiltri();   // filtri vuoti e tabella completa: la vista resta coerente con l'archivio
    }
}
