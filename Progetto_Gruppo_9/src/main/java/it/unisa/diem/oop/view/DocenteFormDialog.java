/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.view;

import it.unisa.diem.oop.model.Docente;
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
 * @brief Finestra per l'inserimento e la modifica dei dati di un docente.
 *
 * Il layout è definito in DocenteFormDialog.fxml e viene caricato nel costruttore
 * tramite FXMLLoader, con questa classe come controller FXML. Il form non valida
 * né salva i dati: li restituisce come testo tramite i getter e indica, con
 * isConfermato(), se l'utente ha premuto Salva. Validazione e salvataggio sono
 * responsabilità di DocenteController; gli eventuali errori vengono mostrati in
 * labelErrore tramite mostraErroreValidazione(String), mantenendo i dati digitati.
 *
 * @see DocentiPanel#apriFormDocente
 * @see it.unisa.diem.oop.controller.DocenteController#salvaDocente
 */
public class DocenteFormDialog extends Stage {

    /// @brief Campo per il nome del docente.
    @FXML private TextField campoNome;
    /// @brief Campo per il cognome del docente.
    @FXML private TextField campoCognome;
    /// @brief Campo per l'indirizzo e-mail (identificativo del docente).
    @FXML private TextField campoEmail;
    /// @brief Etichetta in cui viene mostrato l'ultimo errore di validazione.
    @FXML private Label labelErrore;

    /// @brief true se l'ultima chiusura del form è avvenuta tramite il pulsante Salva.
    private boolean confermato = false;

    /**
     * @brief Crea il form caricando il layout da DocenteFormDialog.fxml.
     *
     * @param[in] owner finestra che apre il form.
     * @param[in] titolo, titolo della finestra.
     *
     * @pre  owner != null
     * @post il form è pronto ma non ancora visibile; campi ed etichetta di errore sono vuoti.
     */
    public DocenteFormDialog(Window owner, String titolo) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("DocenteFormDialog.fxml"));
        loader.setController(this);
        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare DocenteFormDialog.fxml", e);
        }
        setScene(new Scene(radice));
        setTitle(titolo);
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setResizable(false);
        setOnShowing(evento -> confermato = false);
    }

    /*!
     * @brief Compila i campi con i dati attuali di un docente (modalità modifica).
     *
     * @param[in] docente docente da cui prendere i valori.
     *
     * @pre  docente != null
     * @post ogni campo contiene il valore corrispondente di docente.
     */
    public void precompila(Docente docente) {
        campoNome.setText(docente.getNome());
        campoCognome.setText(docente.getCognome());
        campoEmail.setText(docente.getEmail());
    }

    /*!
     * @brief Mostra un messaggio di errore di validazione nel form.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @post labelErrore contiene messaggio; i campi restano invariati.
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
     * @brief Restituisce il nome digitato.
     * 
     * @return testo del campo nome.
     */
    public String getNomeInserito() {
        return campoNome.getText();
    }

    /*!
     * @brief Restituisce il cognome digitato.
     * 
     * @return testo del campo cognome.
     */
    public String getCognomeInserito() {
        return campoCognome.getText();
    }

    /*!
     * @brief Restituisce l'e-mail digitata.
     * 
     * @return testo del campo e-mail.
     */
    public String getEmailInserita() {
        return campoEmail.getText();
    }

    /*!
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

    /*!
     * @brief Gestore del pulsante Annulla: chiude il form senza conferma.
     */
    @FXML
    private void onAnnulla() {
        confermato = false;
        close();
    }
}
