/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.view;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.TipoAttivita;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * @brief Finestra modale per l'inserimento di una nuova prenotazione, singola o ricorrente.
 *
 * Il layout è definito in PrenotazioneFormDialog.fxml e viene caricato nel
 * costruttore tramite FXMLLoader, con questa classe come controller FXML.
 * Il form non valida né salva i dati: li restituisce tramite i getter e indica,
 * con isConfermato(), se l'utente ha premuto Salva. Validazione e salvataggio
 * sono responsabilità di PrenotazioneController; gli eventuali errori vengono
 * mostrati in labelErrore tramite mostraErroreValidazione(String), mantenendo
 * i dati inseriti.
 *
 * @see PrenotazioniPanel#apriFormPrenotazione(List, List)
 * @see it.unisa.diem.oop.controller.PrenotazioneController#salvaPrenotazione
 */
public class PrenotazioneFormDialog extends Stage {

    /// @brief Selettori di aula, docente e tipo di attività.
    @FXML private ComboBox<Aula> comboAula;
    @FXML private ComboBox<Docente> comboDocente;
    @FXML private ComboBox<TipoAttivita> comboTipoAttivita;
    /// @brief Campo per la denominazione dell'attività.
    @FXML private TextField campoDenominazione;
    /// @brief Data della prenotazione (o della prima occorrenza, se ricorrente).
    @FXML private DatePicker pickerData;
    /// @brief Orari come testo HH:mm (convertiti dal controller).
    @FXML private TextField campoOraInizio;
    @FXML private TextField campoOraFine;
    /// @brief Selezione della ricorrenza settimanale.
    @FXML private CheckBox checkRicorrente;
    /// @brief Data di termine della serie: abilitata solo se checkRicorrente è selezionata.
    @FXML private DatePicker pickerDataTermine;
    /// @brief Etichetta in cui viene mostrato l'ultimo errore di validazione.
    @FXML private Label labelErrore;

    /// @brief true se l'ultima chiusura del form è avvenuta tramite il pulsante Salva.
    private boolean confermato = false;

    /*!
     * @brief Crea il form e popola i selettori con aule, docenti e tipi di attività.
     *
     * @param[in] owner   finestra che apre il form.
     * @param[in] aule    aule selezionabili.
     * @param[in] docenti docenti selezionabili.
     *
     * @pre  owner != null && !aule.isEmpty() && !docenti.isEmpty()
     * @post il form è pronto ma non ancora visibile; nessuna aula, docente o tipo selezionato;
     *       la data è impostata a oggi; la data di termine è disabilitata.
     */
    public PrenotazioneFormDialog(Window owner, List<Aula> aule, List<Docente> docenti) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("PrenotazioneFormDialog.fxml"));
        loader.setController(this);
        try {
            setScene(new Scene(loader.load()));
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare PrenotazioneFormDialog.fxml", e);
        }
        setTitle("Nuova prenotazione");
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setResizable(false);
        setOnShowing(evento -> confermato = false);

        configuraSelettori(aule, docenti);
    }

    /*!
     * @brief Popola le ComboBox, imposta come mostrare aule e docenti e configura i DatePicker.
     *
     * @param[in] aule selezionabili.
     * @param[in] docenti selezionabili.
     */
    private void configuraSelettori(List<Aula> aule, List<Docente> docenti) {
        
        comboAula.getItems().setAll(aule);
        comboDocente.getItems().setAll(docenti);
        comboTipoAttivita.getItems().setAll(TipoAttivita.values());

        comboAula.setConverter(new StringConverter<Aula>() {
            @Override
            public String toString(Aula aula) {
                return (aula == null) ? "" : aula.getCodice() + " - " + aula.getNome();
            }
            @Override
            public Aula fromString(String testo) {
                return null; // non usato: la ComboBox non è editabile, scritto solo perche java obbliga a scriverlo
            }
        });
        
        comboDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente docente) {
                return (docente == null) ? "" : docente.getCognome() + " " + docente.getNome();
            }
            @Override
            public Docente fromString(String testo) {
                return null; // non usato: la ComboBox non è editabile, acritto solo perche java obbliga a scriverlo
            }
        });

        pickerData.setEditable(false);
        pickerData.setValue(LocalDate.now());
        pickerDataTermine.setEditable(false);
        aggiornaStatoCampoDataTermine();
    }

    
    ///@brief Abilita la data di termine solo se è selezionata la ricorrenza settimanale.
    private void aggiornaStatoCampoDataTermine() {
        pickerDataTermine.setDisable(!checkRicorrente.isSelected());
    }

    /*!
     * @brief Mostra un messaggio di errore di validazione nel form.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @post labelErrore contiene messaggio; i dati inseriti restano invariati.
     */
    public void mostraErroreValidazione(String messaggio) {
        labelErrore.setText(messaggio);
    }

    /*!
     * @brief Indica se l'utente ha chiuso il form premendo Salva.
     *
     * @return true se è stato premuto Salva; false per Annulla, Esc o chiusura della finestra.
     */
    public boolean isConfermato() {
        return confermato;
    }

    /*!
     * @brief Restituisce l'aula scelta.
     * @return l'aula selezionata, oppure null se nessuna.
     */
    public Aula getAulaSelezionata() {
        return comboAula.getValue();
    }

    /*!
     * @brief Restituisce il docente scelto.
     *
     * @return il docente selezionato, oppure null se nessuno.
     */
    public Docente getDocenteSelezionato() {
        return comboDocente.getValue();
    }

    /*!
     * @brief Restituisce il tipo di attività scelto.
     * @return il tipo selezionato, oppure null se nessuno.
     */
    public TipoAttivita getTipoAttivitaSelezionato() {
        return comboTipoAttivita.getValue();
    }

    /*!
     * @brief Restituisce la denominazione digitata.
     * @return testo del campo denominazione.
     */
    public String getDenominazioneInserita() {
        return campoDenominazione.getText();
    }

    /*!
     * @brief Restituisce la data scelta.
     *
     * @return la data selezionata, oppure null se nessuna.
     */
    public LocalDate getDataSelezionata() {
        return pickerData.getValue();
    }

    /*!
     * @brief Restituisce l'ora di inizio digitata, non ancora convertita.
     *
     * @return testo del campo ora inizio.
     */
    public String getOraInizioInserita() {
        return campoOraInizio.getText();
    }

    /*!
     * @brief Restituisce l'ora di fine digitata, non ancora convertita.
     *
     * @return testo del campo ora fine.
     */
    public String getOraFineInserita() {
        return campoOraFine.getText();
    }

    /*!
     * @brief Indica se è stata richiesta la ricorrenza settimanale.
     * @return true se la casella Ricorrente è selezionata.
     */
    public boolean isRicorrenteSelezionata() {
        return checkRicorrente.isSelected();
    }

    /*!
     * @brief Restituisce la data di termine della serie.
     * @return la data scelta se la ricorrenza è selezionata; null altrimenti.
     */
    public LocalDate getDataTermineSelezionata() {
        return checkRicorrente.isSelected() ? pickerDataTermine.getValue() : null;
    }

    
    ///@brief Gestore della CheckBox Ricorrente (agganciato dall'FXML).
    @FXML
    private void onToggleRicorrente() {
        aggiornaStatoCampoDataTermine();
    }

    
    /// @brief Gestore del pulsante Salva: cancella l'errore precedente, registra la conferma e chiude.
    @FXML
    private void onSalva() {
        labelErrore.setText("");
        confermato = true;
        close();
    }

    ///@brief Gestore del pulsante Annulla: chiude il form senza conferma.
    @FXML
    private void onAnnulla() {
        confermato = false;
        close();
    }
}
