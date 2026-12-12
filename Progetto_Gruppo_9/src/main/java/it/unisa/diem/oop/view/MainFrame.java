package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.VistaMessaggi;
import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;


/**
 * @brief Contenitore principale dell'applicazione, associato allo Stage primario.
 *
 * Il layout è definito in MainFrame.fxml (fx:root di tipo BorderPane) e contiene
 * un TabPane con le quattro sezioni: Aule, Docenti, Prenotazioni, Ricerca
 * disponibilità. MainFrame crea i quattro pannelli e li monta nelle schede.
 *
 * Implementa VistaMessaggi: tutti i controller la usano per mostrare errori,
 * informazioni e richieste di conferma tramite Alert JavaFX.
 *
 * @see VistaMessaggi
 * @see it.unisa.diem.oop.app.Main
 */
public class MainFrame extends BorderPane implements VistaMessaggi {

    /// @brief Titolo mostrato nella barra della finestra principale.
    private static final String TITOLO_APPLICAZIONE = "Gestione Prenotazione Aule";

    /// @brief Stage primario fornito da JavaFX, owner di tutti gli Alert.
    private final Stage primaryStage;

        /// @brief Contenitore a schede per la navigazione tra le sezioni.
    @FXML private TabPane tabPane;
    /// @brief Scheda della sezione Aule.
    @FXML private Tab tabAule;
    /// @brief Scheda della sezione Docenti.
    @FXML private Tab tabDocenti;
    /// @brief Scheda della sezione Prenotazioni.
    @FXML private Tab tabPrenotazioni;
    /// @brief Scheda della sezione Ricerca disponibilità.
    @FXML private Tab tabDisponibilita;

    /// @brief Pannello della sezione Aule.
    private final AulaPanel aulaPanel;
    /// @brief Pannello della sezione Docenti.
    private final DocentiPanel docentiPanel;
    /// @brief Pannello della sezione Prenotazioni.
    private final PrenotazioniPanel prenotazioniPanel;
    /// @brief Pannello della sezione Ricerca disponibilità.
    private final DisponibilitaPanel disponibilitaPanel;

    /*!
     * @brief Crea la finestra principale: carica il layout, crea i pannelli e li monta nelle schede.
     *
     * @param[in] primaryStage stage primario JavaFX.
     *
     * @pre primaryStage != null
     * @post i quattro pannelli esistono e sono montati nelle schede; la finestra non è ancora visibile.
     */
    public MainFrame(Stage primaryStage) {
        this.primaryStage = primaryStage;
        inizializzaComponenti();

        aulaPanel = new AulaPanel();
        docentiPanel = new DocentiPanel();
        prenotazioniPanel = new PrenotazioniPanel();
        disponibilitaPanel = new DisponibilitaPanel();

        configuraSchedeNavigazione();
    }

    /**
     * @brief Carica MainFrame.fxml usando questo oggetto come radice e come controller.
     */
    private void inizializzaComponenti() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("MainFrame.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare MainFrame.fxml", e);
        }
    }

    /**
     * @brief Inserisce ogni pannello nella scheda corrispondente.
     */
    private void configuraSchedeNavigazione() {
        tabAule.setContent(aulaPanel);
        tabDocenti.setContent(docentiPanel);
        tabPrenotazioni.setContent(prenotazioniPanel);
        tabDisponibilita.setContent(disponibilitaPanel);
    }

    /**
     * @brief Imposta la scena sullo Stage primario e mostra la finestra.
     *
     * @post la finestra principale è visibile.
     */
    public void mostra() {
        primaryStage.setScene(new Scene(this));
        primaryStage.setTitle(TITOLO_APPLICAZIONE);
        primaryStage.show();
    }
    
    /*!
     * @brief Registra l'azione da eseguire ogni volta che l'utente apre la scheda Prenotazioni.
     *
     * @param[in] azione azione da eseguire (di norma il ricaricamento di elenco e selettori di filtro).
     *
     * @pre azione != null
     */
    public void setAzioneAllaSelezionePrenotazioni(Runnable azione) {
        tabPrenotazioni.setOnSelectionChanged(evento -> { if (tabPrenotazioni.isSelected()) azione.run();});
    }
    
    /*!
     * @brief Registra l'azione da eseguire ogni volta che l'utente apre la scheda Aule.
     * @param[in] azione azione da eseguire.
     * @pre azione != null
     */
    public void setAzioneAllaSelezioneAule(Runnable azione) {
        tabAule.setOnSelectionChanged(evento -> { if (tabAule.isSelected()) azione.run();});
    }
    /*!
     * @brief Registra l'azione da eseguire ogni volta che l'utente apre la scheda Docenti.
     * @param[in] azione azione da eseguire.
     * @pre azione != null
     */
    public void setAzioneAllaSelezioneDocenti(Runnable azione) {
        tabDocenti.setOnSelectionChanged(evento -> { if (tabDocenti.isSelected()) azione.run();});
    }
    /*!
     * @brief Registra l'azione da eseguire ogni volta che l'utente apre la scheda Ricerca disponibilità.
     * @param[in] azione azione da eseguire.
     * @pre azione != null
     */
    public void setAzioneAllaSelezioneDisponibilita(Runnable azione) {
        tabDisponibilita.setOnSelectionChanged(evento -> { if (tabDisponibilita.isSelected()) azione.run();});
    }
    
    
    /// @brief Restituisce lo Stage primario. @return stage primario, mai null.
    public Stage getPrimaryStage(){ 
        return primaryStage; 
    }
    ///@brief Restituisce il pannello della sezione Aule. @return pannello Aule, mai null. 
    public AulaPanel getAulaPanel(){ 
        return aulaPanel; 
    }
    /// @brief Restituisce il pannello della sezione Docenti. @return pannello Docenti, mai null.
    public DocentiPanel getDocentiPanel(){ 
        return docentiPanel; 
    }
    /// @brief Restituisce il pannello della sezione Prenotazioni. @return pannello Prenotazioni, mai null. 
    public PrenotazioniPanel getPrenotazioniPanel(){ 
        return prenotazioniPanel; 
    }
    /// @brief Restituisce il pannello della sezione Ricerca disponibilità. @return pannello Disponibilità, mai null.
    public DisponibilitaPanel getDisponibilitaPanel(){ 
        return disponibilitaPanel; 
    }
    
    /*!
     * @brief Mostra un Alert di errore e attende che l'utente lo chiuda.
     *
     * @param[in] messaggio testo dell'errore.
     *
     * @pre messaggio != null
     */
    @Override
    public void mostraErrore(String messaggio) {
        creaAlert(Alert.AlertType.ERROR, "Errore", messaggio).showAndWait();
    }

    /*!
     * @brief Mostra un Alert informativo e attende che l'utente lo chiuda.
     *
     * @param[in] messaggio testo informativo.
     *
     * @pre messaggio != null
     */
    @Override
    public void mostraInfo(String messaggio) {
        creaAlert(Alert.AlertType.INFORMATION, "Informazione", messaggio).showAndWait();
    }

    /*!
     * @brief Chiede conferma all'utente con un Alert di tipo CONFIRMATION (OK / Annulla).
     *
     * @param[in] titolo  titolo della finestra.
     * @param[in] messaggio  domanda da porre.
     *
     * @return true solo se l'utente preme OK; false per Annulla o chiusura della finestra.
     */
    @Override
    public boolean chiediConferma(String titolo, String messaggio) {
        Optional<ButtonType> risposta = creaAlert(Alert.AlertType.CONFIRMATION, titolo, messaggio).showAndWait();
        return risposta.isPresent() && risposta.get() == ButtonType.OK;
    }

    /*!
     * @brief Crea una finestra di dialogo (Alert) modale rispetto alla finestra principale.
     *
     * @param[in] tipo      tipo di Alert.
     * @param[in] titolo    titolo della finestra.
     * @param[in] messaggio testo del corpo.
     *
     * @return l'Alert configurato, non ancora mostrato.
     */
    private Alert creaAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.initOwner(primaryStage);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        return alert;
    }
}