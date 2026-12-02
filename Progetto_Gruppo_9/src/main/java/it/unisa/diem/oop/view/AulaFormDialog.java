/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.view;

import it.unisa.diem.oop.model.Aula;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
/**
 *
 * @author francesco cioffi 
 */


/**
 * @brief Finestra modale per l'inserimento e la modifica dei dati di un'aula.
 *
 * Il layout è definito in AulaFormDialog.fxml e viene caricato nel costruttore
 * tramite FXMLLoader, con questa classe come controller FXML. Il form non valida
 * né salva i dati: li restituisce come testo tramite i getter e indica, con
 * isConfermato(), se l'utente ha premuto Salva. Validazione e salvataggio sono
 * responsabilità di AulaController; gli eventuali errori di validazione vengono
 * mostrati in labelErrore tramite mostraErroreValidazione(String), mantenendo
 * i dati già digitati.
 *
 * @see AulaPanel#apriFormAula(Aula)
 * @see AulaPanel#mostraErroreForm(String)
 * @see it.unisa.diem.oop.controller.AulaController#salvaAula
 */
public class AulaFormDialog extends Stage {

    /// @brief Campo per il codice identificativo dell'aula.
    @FXML private TextField campoCodice;
    /// @brief Campo per il nome dell'aula.
    @FXML private TextField campoNome;
    /// @brief Campo per l'edificio di appartenenza.
    @FXML private TextField campoEdificio;
    /// @brief Campo per il piano (testo, convertito dal controller).
    @FXML private TextField campoPiano;
    /// @brief Campo per la capienza (testo, convertito dal controller).
    @FXML private TextField campoCapienza;
    /// @brief Etichetta in cui viene mostrato l'ultimo errore di validazione.
    @FXML private Label labelErrore;

    /// @brief true se l'ultima chiusura del form è avvenuta tramite il pulsante Salva.
    private boolean confermato = false;

    /**
     * @brief Crea il form caricando il layout da AulaFormDialog.fxml.
     *
     * @param[in] o
     * @param[in] titolo titolo della finestra.
     *
     * @pre  owner != null
     * @post il form è pronto ma non ancora visibile; campi ed etichetta di errore sono vuoti.
     */
    public AulaFormDialog(Window owner, String titolo) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AulaFormDialog.fxml"));
        loader.setController(this);
        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare AulaFormDialog.fxml", e);
        }
        setScene(new Scene(radice));
        setTitle(titolo);
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setResizable(false);
        // Solo il flag: l'etichetta NON va azzerata qui, altrimenti cancellerebbe
        // l'errore scritto dal controller mentre il form era nascosto.
        setOnShowing(evento -> confermato = false);
    }

    /**
     * @brief Compila i campi con i dati attuali di un'aula (modalità modifica).
     *
     * @param[in] aula aula da cui prendere i valori.
     *
     * @pre  aula != null
     * @post ogni campo contiene il valore corrispondente di aula.
     */
    public void precompila(Aula aula) {
        campoCodice.setText(aula.getCodice());
        campoNome.setText(aula.getNome());
        campoEdificio.setText(aula.getEdificio());
        campoPiano.setText(String.valueOf(aula.getPiano()));
        campoCapienza.setText(String.valueOf(aula.getCapienza()));
    }

    /**
     * @brief Mostra un messaggio di errore di validazione nel form.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @post labelErrore contiene messaggio; i campi restano invariati.
     */
    public void mostraErroreValidazione(String messaggio) {
        labelErrore.setText(messaggio);
    }

    /**
     * @brief Indica se l'utente ha chiuso il form premendo Salva.
     *
     * @return true se è stato premuto Salva; false per Annulla o chiusura della finestra.
     */
    public boolean isConfermato() {
        return confermato;
    }

    /**
     * @brief Restituisce il codice digitato.
     * @return testo del campo codice.
     */
    public String getCodiceInserito() {
        return campoCodice.getText();
    }

    /**
     * @brief Restituisce il nome digitato.
     * @return testo del campo nome.
     */
    public String getNomeInserito() {
        return campoNome.getText();
    }

    /**
     * @brief Restituisce l'edificio digitato.
     * @return testo del campo edificio.
     */
    public String getEdificioInserito() {
        return campoEdificio.getText();
    }

    /**
     * @brief Restituisce il piano digitato, non ancora convertito in intero.
     * @return testo del campo piano.
     */
    public String getPianoInserito() {
        return campoPiano.getText();
    }

    /**
     * @brief Restituisce la capienza digitata, non ancora convertita in intero.
     * @return testo del campo capienza.
     */
    public String getCapienzaInserita() {
        return campoCapienza.getText();
    }

    /**
     * @brief Gestore del pulsante Salva.
     *
     * Cancella l'eventuale errore precedente, registra la conferma e chiude il form.
     * Se il nuovo tentativo fallisce, il controller scriverà il nuovo errore prima
     * che il form venga riaperto.
     */
    @FXML
    private void onSalva() {
        labelErrore.setText("");
        confermato = true;
        close();
    }

    /**
     * @brief Gestore del pulsante Annulla: chiude il form senza conferma.
     */
    @FXML
    private void onAnnulla() {
        confermato = false;
        close();
    }
}
