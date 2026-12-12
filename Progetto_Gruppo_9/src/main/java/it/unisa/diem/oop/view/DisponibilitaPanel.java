package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.PrenotazioneController;
import it.unisa.diem.oop.controller.VistaDisponibilita;
import it.unisa.diem.oop.model.Aula;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

/*!
 * @brief Pannello JavaFX della sezione Ricerca disponibilità.
 *
 * Permette di cercare le aule libere in una data (DatePicker), in una fascia
 * oraria e con un'eventuale capienza minima, e mostra i risultati in una
 * TableView. Il layout è definito in DisponibilitaPanel.fxml (radice fx:root
 * di tipo VBox) e questa classe ne è il controller FXML.
 *
 * Il pannello non contiene logica applicativa: la ricerca viene inoltrata a
 * PrenotazioneController, che restituisce i risultati tramite VistaDisponibilita.
 *
 * @see PrenotazioneController#cercaAuleDisponibili
 * @see VistaDisponibilita
 */

public class DisponibilitaPanel extends VBox implements VistaDisponibilita {

    /// @brief Data della ricerca.
    @FXML private DatePicker pickerData;
    /// @brief Inizio della fascia oraria come testo HH:mm (convertito dal controller).
    @FXML private TextField campoOraInizio;
    /// @brief Fine della fascia oraria come testo HH:mm (convertito dal controller).
    @FXML private TextField campoOraFine;
    /// @brief Capienza minima facoltativa (testo, convertito dal controller).
    @FXML private TextField campoCapienzaMin;

        /// @brief Tabella delle aule libere trovate.
    @FXML private TableView<Aula> tabellaRisultati;
    /// @brief Colonna del codice dell'aula.
    @FXML private TableColumn<Aula, String>  colCodice;
    /// @brief Colonna del nome dell'aula.
    @FXML private TableColumn<Aula, String>  colNome;
    /// @brief Colonna dell'edificio dell'aula.
    @FXML private TableColumn<Aula, String>  colEdificio;
    /// @brief Colonna del piano dell'aula.
    @FXML private TableColumn<Aula, Integer> colPiano;
    /// @brief Colonna della capienza dell'aula.
    @FXML private TableColumn<Aula, Integer> colCapienza;;

    /// @brief Lista osservabile collegata una sola volta alla tabella.
    private final ObservableList<Aula> datiRisultati = FXCollections.observableArrayList();

    /// @brief Controller a cui viene inoltrata la ricerca.
    private PrenotazioneController controller;

    /*!
     * @brief Crea il pannello caricando il layout da DisponibilitaPanel.fxml.
     *
     * @post il pannello è pronto ma senza controller: va chiamato setController prima dell'uso.
     */
    public DisponibilitaPanel() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("DisponibilitaPanel.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare DisponibilitaPanel.fxml", e);
        }
    }

    
    ///@brief Chiamato automaticamente da FXMLLoader dopo l'iniezione dei campi \@FXML.
    @FXML
    private void initialize() {
        configuraColonneTabella();
        tabellaRisultati.setItems(datiRisultati);
        pickerData.setEditable(false);
        pickerData.setValue(LocalDate.now());
    }

  
    ///@brief Associa ogni colonna al getter corrispondente di Aula.
    private void configuraColonneTabella() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
    }

    /*!
     * @brief Collega il pannello al controller delle prenotazioni.
     *
     * @param[in] controller controller che esegue la ricerca di disponibilità.
     *
     * @pre controller != null
     */
    public void setController(PrenotazioneController controller) {
        this.controller = controller;
    }

    /*!
     * @brief Gestore del pulsante Cerca: inoltra data, fascia oraria e capienza al controller.
     */
    @FXML
    private void onCerca() {
        controller.cercaAuleDisponibili(pickerData.getValue(), campoOraInizio.getText(), campoOraFine.getText(), campoCapienzaMin.getText());
    }

    //VistaDisponibilita: metodo chiamato dal controller

    /*!
     * @brief Aggiorna la tabella dei risultati con le aule libere trovate.
     *
     * @param[in] auleDisponibili aule libere nella data e fascia oraria cercate.
     *
     * @pre  auleDisponibili != null
     * @post la tabella mostra esattamente gli elementi di auleDisponibili.
     */
    @Override
    public void mostraAuleDisponibili(List<Aula> auleDisponibili) {
        datiRisultati.setAll(auleDisponibili);
    }
    
    /*!
     * @brief Ripristina i campi di ricerca della sezione e svuota la tabella dei risultati.
     *
     * @post pickerData è impostato alla data odierna; ora inizio, ora fine, capienza minima
     *       e tabella dei risultati sono vuoti.
     */
    @Override
    public void pulisciFiltri() {
        
        pickerData.setValue(LocalDate.now());
        campoOraInizio.clear();
        campoOraFine.clear();
        campoCapienzaMin.clear();
        datiRisultati.clear();
    }
} 
   
