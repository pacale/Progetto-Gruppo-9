package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.PrenotazioneController;
import it.unisa.diem.oop.controller.SceltaCancellazioneSerie;
import it.unisa.diem.oop.controller.VistaPrenotazioni;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;


/**
 * @brief Pannello JavaFX della sezione Prenotazioni.
 *
 * Mostra la TableView delle prenotazioni in ordine cronologico, i filtri per
 * aula, docente, intervallo di date e fascia oraria, i comandi di nuova prenotazione e
 * cancellazione. Il layout è definito in PrenotazioniPanel.fxml (fx:root di
 * tipo VBox) e questa classe ne è il controller FXML.
 *
 * Il pannello non contiene logica applicativa: ogni azione viene inoltrata a
 * PrenotazioneController, che aggiorna il pannello tramite VistaPrenotazioni.
 * L'ordine cronologico è garantito dal controller: per non alterarlo, le
 * colonne della tabella non sono ordinabili dall'utente.
 *
 * @see PrenotazioneController
 * @see VistaPrenotazioni
 * @see PrenotazioneFormDialog
 */
public class PrenotazioniPanel extends VBox implements VistaPrenotazioni {

    /// @brief Formato con cui le date vengono mostrate in tabella.
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        /// @brief Filtro per aula.
    @FXML private ComboBox<Aula> comboFiltroAula;
    /// @brief Filtro per docente.
    @FXML private ComboBox<Docente> comboFiltroDocente;
    /// @brief Filtro per data iniziale dell'intervallo.
    @FXML private DatePicker pickerDataDaFiltro;
    /// @brief Filtro per data finale dell'intervallo.
    @FXML private DatePicker pickerDataAFiltro;
    /// @brief Filtro per ora di inizio della fascia oraria (testo HH:mm).
    @FXML private TextField campoOraInizioFiltro;
    /// @brief Filtro per ora di fine della fascia oraria (testo HH:mm).
    @FXML private TextField campoOraFineFiltro;

    /// @brief Tabella delle prenotazioni: tutte le colonne mostrano testo già formattato.
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    /// @brief Colonna della data della prenotazione.
    @FXML private TableColumn<Prenotazione, String> colData;
    /// @brief Colonna dell'ora di inizio.
    @FXML private TableColumn<Prenotazione, String> colOraInizio;
    /// @brief Colonna dell'ora di fine.
    @FXML private TableColumn<Prenotazione, String> colOraFine;
    /// @brief Colonna del codice aula.
    @FXML private TableColumn<Prenotazione, String> colAula;
    /// @brief Colonna del docente responsabile.
    @FXML private TableColumn<Prenotazione, String> colDocente;
    /// @brief Colonna della tipologia di attività.
    @FXML private TableColumn<Prenotazione, String> colTipo;
    /// @brief Colonna della denominazione dell'attività.
    @FXML private TableColumn<Prenotazione, String> colDenominazione;
    /// @brief Colonna che indica se la prenotazione è ricorrente ("Sì"/"No").
    @FXML private TableColumn<Prenotazione, String> colRicorrente;

    /// @brief Pulsante Cancella: abilitato solo se c'è una prenotazione selezionata.
    @FXML private Button btnCancella;

    /// @brief Lista osservabile collegata una sola volta alla tabella.
    private final ObservableList<Prenotazione> datiPrenotazioni = FXCollections.observableArrayList();

    /// @brief Controller a cui vengono inoltrate le azioni dell'utente.
    private PrenotazioneController controller;

    /// @brief Form attualmente aperto, oppure null se nessun form è aperto.
    private PrenotazioneFormDialog formAperto;

    /**
     * @brief Crea il pannello caricando il layout da PrenotazioniPanel.fxml.
     *
     * @post il pannello è pronto ma senza controller: va chiamato setController prima dell'uso.
     */
    public PrenotazioniPanel() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("PrenotazioniPanel.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare PrenotazioniPanel.fxml", e);
        }
    }

    ///@brief Chiamato automaticamente da FXMLLoader dopo l'iniezione dei campi \@FXML.

    @FXML
    private void initialize() {
        configuraColonneTabella();
        configuraSelettoriFiltro();
        tabellaPrenotazioni.setItems(datiPrenotazioni);
        tabellaPrenotazioni.getSelectionModel().selectedItemProperty().addListener((osservabile, vecchiaSelezione, nuovaSelezione) -> aggiornaStatoPulsanti());
        aggiornaStatoPulsanti();
    }

    ///@brief Imposta il testo mostrato in ogni colonna a partire dalla prenotazione della riga.

    private void configuraColonneTabella() {
        impostaColonna(colData, p -> p.getData().format(FORMATO_DATA));
        impostaColonna(colOraInizio, p -> p.getOraInizio().toString());
        impostaColonna(colOraFine, p -> p.getOraFine().toString());
        impostaColonna(colAula, p -> p.getAula().getCodice() + " - " + p.getAula().getNome());
        impostaColonna(colDocente, p -> p.getDocente().getCognome() + " " + p.getDocente().getNome());
        impostaColonna(colTipo, p -> p.getTipoAttivita().getDescrizione());
        impostaColonna(colDenominazione, p -> p.getDenominazione());
        impostaColonna(colRicorrente, p -> p.isRicorrente() ? "Sì" : "No");
    }

    /*!
     * @brief Collega una colonna a una funzione che estrae il testo da una prenotazione.
     *
     * @param[in] colonna  colonna da configurare.
     * @param[in] estrattore funzione che, data la prenotazione della riga, restituisce il testo da mostrare.
     *
     * @post la colonna mostra il testo calcolato e non è ordinabile dall'utente.
     */
    private void impostaColonna(TableColumn<Prenotazione, String> colonna, Function<Prenotazione, String> estrattore) {
        colonna.setCellValueFactory(cella -> new SimpleStringProperty(estrattore.apply(cella.getValue())));
        colonna.setSortable(false);
    }

    ///@brief Imposta come aule e docenti vengono mostrati nei filtri e rende la data selezionabile solo dal calendario.
    private void configuraSelettoriFiltro() {
        comboFiltroAula.setConverter(new StringConverter<Aula>() {
            @Override
            public String toString(Aula aula) {
                return (aula == null) ? "" : aula.getCodice() + " - " + aula.getNome();
            }
            @Override
            public Aula fromString(String testo) {
                return null; // non usato: la ComboBox non è editabile
            }
        });
        comboFiltroDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente docente) {
                return (docente == null) ? "" : docente.getCognome() + " " + docente.getNome();
            }
            @Override
            public Docente fromString(String testo) {
                return null; // non usato: la ComboBox non è editabile
            }
        });
        
        pickerDataDaFiltro.setEditable(false);
        pickerDataAFiltro.setEditable(false);
    }

    ///@brief Abilita Cancella solo quando in tabella è selezionata una prenotazione.

    private void aggiornaStatoPulsanti() {
        btnCancella.setDisable(getPrenotazioneSelezionata() == null);
    }

    /*!
     * @brief Collega il pannello al suo controller.
     *
     * @param[in] controller controller della sezione Prenotazioni.
     *
     * @pre controller != null
     */
    public void setController(PrenotazioneController controller) {
        this.controller = controller;
    }

    /**
     * @brief Restituisce la prenotazione selezionata in tabella.
     *
     * @return la prenotazione selezionata, oppure null se nessuna riga è selezionata.
     */
    public Prenotazione getPrenotazioneSelezionata() {
        return tabellaPrenotazioni.getSelectionModel().getSelectedItem();
    }

    // gestori degli eventi (agganciati dall'FXML)

    // @brief Gestore del pulsante Filtra: inoltra al controller i filtri selezionati.
    @FXML
    private void onFiltra() {
        Aula aula = comboFiltroAula.getValue();
        Docente docente = comboFiltroDocente.getValue();
        controller.filtraPrenotazioni(
                (aula == null) ? null : aula.getCodice(),
                (docente == null) ? null : docente.getEmail(),
                pickerDataDaFiltro.getValue(),
                pickerDataAFiltro.getValue(),
                campoOraInizioFiltro.getText(),
                campoOraFineFiltro.getText());
    }

    /// @brief Gestore del pulsante Ripristina Filtri.
    @FXML
    private void onRipristina() {
        controller.ripristinaFiltri();
    }

    /// @brief Gestore del pulsante Nuova Prenotazione.
    @FXML
    private void onNuova() {
        controller.apriFormInserimento();
    }

    /// @brief Gestore del pulsante Cancella: passa al controller la prenotazione selezionata.
    @FXML
    private void onCancella() {
        controller.cancellaPrenotazione(getPrenotazioneSelezionata());
    }

    //VistaPrenotazioni: metodi chiamati dal controller

    /*!
     * @brief Sostituisce il contenuto della tabella con le prenotazioni fornite.
     *
     * @param[in] prenotazioni prenotazioni da visualizzare, già in ordine cronologico.
     *
     * @pre  prenotazioni != null
     */
    @Override
    public void mostraPrenotazioni(List<Prenotazione> prenotazioni) {
        datiPrenotazioni.setAll(prenotazioni);
    }

    /*!
     * @brief Aggiorna le voci dei filtri aula e docente, con gli elenchi forniti.
     *
     * @param[in] aule aule attualmente in archivio.
     * @param[in] docenti docenti attualmente in archivio.
     *
     * @pre  aule != null && docenti != null
     */
    @Override
    public void aggiornaSelettoriFiltro(List<Aula> aule, List<Docente> docenti) {
        comboFiltroAula.getItems().setAll(aule);
        comboFiltroDocente.getItems().setAll(docenti);
    }

    ///@brief Svuota tutti i filtri (aula, docente, data, fascia oraria).
    @Override
    public void pulisciFiltri() {
        comboFiltroAula.setValue(null);
        comboFiltroDocente.setValue(null);
        pickerDataDaFiltro.setValue(null);
        pickerDataAFiltro.setValue(null);
        campoOraInizioFiltro.clear();
        campoOraFineFiltro.clear();
    }

    /*!
     * @brief Chiede all'utente come cancellare un'occorrenza appartenente a una serie.
     *
     * @param[in] prenotazione occorrenza selezionata.
     *
     * @pre  prenotazione != null && prenotazione.isRicorrente()
     *
     * @return la scelta dell'utente; ANNULLA se chiude il dialogo.
     */
    @Override
    public SceltaCancellazioneSerie chiediModalitaCancellazioneSerie(Prenotazione prenotazione) {
        ButtonType bottoneSolo = new ButtonType(
                SceltaCancellazioneSerie.SOLO_OCCORRENZA.getDescrizione());
        ButtonType bottoneSuccessive = new ButtonType(
                SceltaCancellazioneSerie.OCCORRENZE_SUCCESSIVE.getDescrizione());
        ButtonType bottoneAnnulla = new ButtonType(
                SceltaCancellazioneSerie.ANNULLA.getDescrizione(), ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
        dialogo.initOwner(getScene().getWindow());
        dialogo.setTitle("Cancellazione prenotazione ricorrente");
        dialogo.setHeaderText(null);
        dialogo.setContentText("La prenotazione del " + prenotazione.getData().format(FORMATO_DATA)
                + " fa parte di una serie settimanale. Cosa vuoi cancellare?");
        dialogo.getButtonTypes().setAll(bottoneSolo, bottoneSuccessive, bottoneAnnulla);

        Optional<ButtonType> risposta = dialogo.showAndWait();
        if (risposta.isPresent() && risposta.get() == bottoneSolo) {
            return SceltaCancellazioneSerie.SOLO_OCCORRENZA;
        }
        if (risposta.isPresent() && risposta.get() == bottoneSuccessive) {
            return SceltaCancellazioneSerie.OCCORRENZE_SUCCESSIVE;
        }
        return SceltaCancellazioneSerie.ANNULLA;
    }

    /*!
     * @brief Apre il form di inserimento e lo ripropone finché il salvataggio non riesce
     *        o l'utente annulla.
     *
     * @param[in] aule    aule selezionabili nel form.
     * @param[in] docenti docenti selezionabili nel form.
     *
     * @pre  !aule.isEmpty() && !docenti.isEmpty(); setController è stato chiamato.
     * @post il form è chiuso; formAperto == null.
     */
    @Override
    public void apriFormPrenotazione(List<Aula> aule, List<Docente> docenti) {
        formAperto = new PrenotazioneFormDialog(getScene().getWindow(), aule, docenti);
        try {
            boolean salvata = false;
            while (!salvata) {
                formAperto.showAndWait();
                if (!formAperto.isConfermato()) {
                    return;
                }
                salvata = controller.salvaPrenotazione(formAperto.getAulaSelezionata(), formAperto.getDocenteSelezionato(), formAperto.getTipoAttivitaSelezionato(), formAperto.getDenominazioneInserita(), formAperto.getDataSelezionata(), formAperto.getOraInizioInserita(), formAperto.getOraFineInserita(), formAperto.isRicorrenteSelezionata(), formAperto.getDataTermineSelezionata());
            }
        } finally {
            formAperto = null;
        }
    }

    /*!
     * @brief Inoltra un messaggio di errore al form di prenotazione aperto.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @pre il form è stato aperto tramite apriFormPrenotazione.
     * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati inseriti.
     */
    @Override
    public void mostraErroreForm(String messaggio) {
        if (formAperto != null) {
            formAperto.mostraErroreValidazione(messaggio);
        }
    }
}