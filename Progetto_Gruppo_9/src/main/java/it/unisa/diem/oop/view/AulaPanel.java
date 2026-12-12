package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.AulaController;
import it.unisa.diem.oop.controller.VistaAule;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.view.AulaFormDialog;
import java.io.IOException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/*!
 * @brief Pannello JavaFX della sezione Aule.
 *
 * Mostra la TableView delle aule, i campi di ricerca per nome, codice e
 * capienza minima, e i comandi di inserimento, modifica e cancellazione.
 * Il layout è definito in AulaPanel.fxml
 *
 * Il pannello non contiene logica applicativa: ogni azione dell'utente viene
 * inoltrata ad AulaController, che a sua volta aggiorna il pannello tramite
 * i metodi dell'interfaccia VistaAule.
 *
 * @see AulaController
 * @see VistaAule
 * @see AulaFormDialog
 */
public class AulaPanel extends VBox implements VistaAule {

    /// @brief Filtro di ricerca sul nome.
    @FXML private TextField campoNome;
    /// @brief Filtro di ricerca sul codice.
    @FXML private TextField campoCodice;
    /// @brief Filtro di ricerca sulla capienza minima (testo, convertito dal controller).
    @FXML private TextField campoCapienzaMin;

    /// @brief Tabella che elenca le aule.
    @FXML private TableView<Aula> tabellaAule;
    /// @brief Colonna del codice dell'aula.
    @FXML private TableColumn<Aula, String>  colCodice;
    /// @brief Colonna del nome dell'aula.
    @FXML private TableColumn<Aula, String>  colNome;
    /// @brief Colonna dell'edificio dell'aula.
    @FXML private TableColumn<Aula, String>  colEdificio;
    /// @brief Colonna del piano dell'aula.
    @FXML private TableColumn<Aula, Integer> colPiano;
    /// @brief Colonna della capienza dell'aula.
    @FXML private TableColumn<Aula, Integer> colCapienza;

    /// @brief Pulsante Modifica: abilitato solo se c'è un'aula selezionata.
    @FXML private Button btnModifica;
    /// @brief Pulsante Cancella: abilitato solo se c'è un'aula selezionata.
    @FXML private Button btnCancella;

    /// @brief Lista osservabile collegata una sola volta alla tabella.
    private final ObservableList<Aula> datiAule = FXCollections.observableArrayList();

    /// @brief Controller a cui vengono inoltrate le azioni dell'utente.
    private AulaController controller;

    /// @brief Form attualmente aperto, oppure null se nessun form è aperto.
    private AulaFormDialog formAperto;

    /*!
     * @brief Crea il pannello caricando il layout da AulaPanel.fxml.
     *
     * @post il pannello è pronto ma senza controller: va chiamato setController prima dell'uso.
     */
    public AulaPanel() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AulaPanel.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare AulaPanel.fxml", e);
        }
    }
    
    ///@brief Chiamato automaticamente da FXMLLoader dopo l'iniezione dei campi \@FXML.
    @FXML
    private void initialize() {
        configuraColonneTabella();
        tabellaAule.setItems(datiAule);
        tabellaAule.getSelectionModel().selectedItemProperty().addListener((osservabile, vecchiaSelezione, nuovaSelezione) -> aggiornaStatoPulsanti());
        aggiornaStatoPulsanti();
    }

    /*!
     * @brief Associa ogni colonna al getter corrispondente di Aula.
     *
     * PropertyValueFactory("codice") cerca il metodo getCodice() in Aula, e così via.
     */
    private void configuraColonneTabella() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
    }

   
    /// @brief Abilita Modifica e Cancella solo quando in tabella è selezionata un'aula.
    private void aggiornaStatoPulsanti() {
        boolean nessunaSelezione = getAulaSelezionata() == null;
        btnModifica.setDisable(nessunaSelezione);
        btnCancella.setDisable(nessunaSelezione);
    }

    /*!
     * @brief Collega il pannello al suo controller.
     *
     * @param[in] controller controller della sezione Aule.
     *
     * @pre controller != null
     */
    public void setController(AulaController controller) {
        this.controller = controller;
    }

    /*!
     * @brief Restituisce l'aula selezionata in tabella.
     *
     * @return l'aula selezionata, oppure null se nessuna riga è selezionata.
     */
    public Aula getAulaSelezionata() {
        return tabellaAule.getSelectionModel().getSelectedItem();
    }

    //gestori degli eventi (agganciati dall'FXML)

    /// @brief Gestore del pulsante Cerca: inoltra i filtri digitati al controller.
    @FXML
    private void onCerca() {
        controller.cercaAule(campoNome.getText(), campoCodice.getText(), campoCapienzaMin.getText());
    }

    /// @brief Gestore del pulsante Ripristina Filtri.
    @FXML
    private void onRipristina() {
        controller.ripristinaFiltri();
    }

    /// @brief Gestore del pulsante Nuova Aula.
    @FXML
    private void onInserisci() {
        controller.apriFormInserimento();
    }

    /// @brief Gestore del pulsante Modifica: passa al controller l'aula selezionata.
    @FXML
    private void onModifica() {
        controller.apriFormModifica(getAulaSelezionata());
    }

    /// @brief Gestore del pulsante Cancella: passa al controller l'aula selezionata.
    @FXML
    private void onCancella() {
        controller.cancellaAula(getAulaSelezionata());
    }

    //VistaAule: metodi chiamati dal controller

    /*!
     * @brief Sostituisce il contenuto della tabella con l'elenco fornito.
     *
     * @param[in] aule aule da visualizzare.
     *
     * @pre  aule != null
     * @post la tabella mostra esattamente gli elementi di aule.
     */
    @Override
    public void mostraAule(List<Aula> aule) {
        datiAule.setAll(aule);
    }

    /*!
     * @brief Svuota i campi di ricerca.
     *
     * @post i campi nome, codice e capienza minima sono vuoti.
     */
    @Override
    public void pulisciFiltri() {
        campoNome.clear();
        campoCodice.clear();
        campoCapienzaMin.clear();
    }

    /*!
     * @brief Apre il form aula e lo ripropone finché il salvataggio non riesce
     *        o l'utente annulla.
     *
     * Il form viene mostrato in modo bloccante (showAndWait). Se l'utente annulla
     * si esce. Se preme Salva, i dati vengono passati ad AulaController#salvaAula:
     * se restituisce true si esce; se restituisce false il controller ha già scritto
     * l'errore tramite mostraErroreForm e il form viene riaperto con i dati digitati
     * ancora presenti.
     *
     * @param[in] aulaDaModificare aula da precompilare, oppure null per un nuovo inserimento.
     *
     * @pre setController è stato chiamato; il pannello è già inserito in una Scene.
     * @post il form è chiuso; formAperto == null.
     *
     * @see AulaController#salvaAula
     */
    @Override
    public void apriFormAula(Aula aulaDaModificare) {
        String titolo = (aulaDaModificare == null) ? "Nuova aula" : "Modifica aula";
        formAperto= new AulaFormDialog(getScene().getWindow(), titolo);

        String codiceOriginale = null;
        if (aulaDaModificare != null) {
            formAperto.precompila(aulaDaModificare);
            codiceOriginale = aulaDaModificare.getCodice();
        }

        try {
            boolean salvata = false;
            while (!salvata) {
                formAperto.showAndWait();
                if (!formAperto.isConfermato()) {
                    return;
                }
                salvata = controller.salvaAula(codiceOriginale,formAperto.getCodiceInserito(),formAperto.getNomeInserito(),formAperto.getEdificioInserito(),formAperto.getPianoInserito(),formAperto.getCapienzaInserita());
            }
        } finally {
            formAperto = null;
        }
    }

    /*!
     * @brief Inoltra un messaggio di errore al form aula aperto.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @pre il form è stato aperto tramite apriFormAula.
     * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati digitati.
     */
    @Override
    public void mostraErroreForm(String messaggio) {
        if (formAperto != null) {
            formAperto.mostraErroreValidazione(messaggio);
        }
    }
}