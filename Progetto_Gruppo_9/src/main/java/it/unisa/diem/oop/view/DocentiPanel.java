/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.view;

import it.unisa.diem.oop.controller.DocenteController;
import it.unisa.diem.oop.controller.VistaDocenti;
import it.unisa.diem.oop.model.Docente;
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

/**
 * @brief Pannello JavaFX della sezione Docenti.
 *
 * Mostra la TableView dei docenti, i campi di ricerca per cognome ed e-mail e
 * i comandi di inserimento, modifica e cancellazione. Il layout è definito in
 * DocentiPanel.fxml e questa classe ne è il controller FXML.
 *
 * Il pannello non contiene logica applicativa: ogni azione dell'utente viene
 * inoltrata a DocenteController, che aggiorna il pannello tramite i metodi
 * dell'interfaccia VistaDocenti. L'ordinamento per cognome e nome è
 * responsabilità del controller: il pannello mostra i docenti nell'ordine ricevuto.
 *
 * @see DocenteController
 * @see VistaDocenti
 * @see DocenteFormDialog
 */
public class DocentiPanel extends VBox implements VistaDocenti {

    /// @brief Filtro di ricerca sul cognome.
    @FXML private TextField campoCognome;
    /// @brief Filtro di ricerca sull'e-mail.
    @FXML private TextField campoEmail;

    /// @brief Tabella che elenca i docenti.
    @FXML private TableView<Docente> tabellaDocenti;
    @FXML private TableColumn<Docente, String> colCognome;
    @FXML private TableColumn<Docente, String> colNome;
    @FXML private TableColumn<Docente, String> colEmail;

    /// @brief Pulsante Modifica: abilitato solo se c'è un docente selezionato.
    @FXML private Button btnModifica;
    /// @brief Pulsante Cancella: abilitato solo se c'è un docente selezionato.
    @FXML private Button btnCancella;

    /// @brief Lista osservabile collegata una sola volta alla tabella.
    private final ObservableList<Docente> datiDocenti = FXCollections.observableArrayList();

    /// @brief Controller a cui vengono inoltrate le azioni dell'utente.
    private DocenteController controller;

    /// @brief Form attualmente aperto, oppure null se nessun form è aperto.
    private DocenteFormDialog formAperto;

    /**
     * @brief Crea il pannello caricando il layout da DocentiPanel.fxml.
     *
     * @post il pannello è pronto ma senza controller: va chiamato setController prima dell'uso.
     */
    public DocentiPanel() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("DocentiPanel.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare DocentiPanel.fxml", e);
        }
    }

    
     /// @brief Chiamato automaticamente da FXMLLoader dopo l'iniezione dei campi @FXML.
    @FXML
    private void initialize() {
        configuraColonneTabella();
        tabellaDocenti.setItems(datiDocenti);
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener(
                (osservabile, vecchiaSelezione, nuovaSelezione) -> aggiornaStatoPulsanti());
        aggiornaStatoPulsanti();
    }
    
    /// @brief Associa ogni colonna al getter corrispondente di Docente.
    private void configuraColonneTabella() {
        colCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    
    /// @brief Abilita Modifica e Cancella solo quando in tabella è selezionato un docente.
    private void aggiornaStatoPulsanti() {
        boolean nessunaSelezione = getDocenteSelezionato() == null;
        btnModifica.setDisable(nessunaSelezione);
        btnCancella.setDisable(nessunaSelezione);
    }

    /*!
     * @brief Collega il pannello al suo controller.
     *
     * @param[in] controller controller della sezione Docenti.
     *
     * @pre controller != null
     */
    public void setController(DocenteController controller) {
        this.controller = controller;
    }

    /**
     * @brief Restituisce il docente selezionato in tabella.
     *
     * @return il docente selezionato, oppure null se nessuna riga è selezionata.
     */
    public Docente getDocenteSelezionato() {
        return tabellaDocenti.getSelectionModel().getSelectedItem();
    }

    //gestori degli eventi (agganciati dall'FXML)
    
    /// @brief Gestore del pulsante Cerca: inoltra i filtri digitati al controller.
    @FXML
    private void onCerca() {
        controller.cercaDocenti(campoCognome.getText(), campoEmail.getText());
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
        controller.apriFormModifica(getDocenteSelezionato());
    }
    
    /// @brief Gestore del pulsante Cancella: passa al controller l'aula selezionata.
    @FXML
    private void onCancella() {
        controller.cancellaDocente(getDocenteSelezionato());
    }

    //VistaDocenti: metodi chiamati dal controller

    /*!
     * @brief Sostituisce il contenuto della tabella con l'elenco fornito, nell'ordine ricevuto.
     *
     * @param[in] docenti docenti da visualizzare.
     *
     * @pre  docenti != null
     * @post la tabella mostra esattamente gli elementi di docenti, nello stesso ordine.
     */
    @Override
    public void mostraDocenti(List<Docente> docenti) {
        datiDocenti.setAll(docenti);
    }

    /**
     * @brief Svuota i campi di ricerca.
     *
     * @post i campi cognome ed e-mail sono vuoti.
     */
    @Override
    public void pulisciFiltri() {
        campoCognome.clear();
        campoEmail.clear();
    }

    /*!
     * @brief Apre il form docente e lo ripropone finché il salvataggio non riesce
     *        o l'utente annulla.
     *
     * @param[in] docenteDaModificare docente da precompilare, oppure null per un nuovo inserimento.
     *
     * @pre setController è stato chiamato; il pannello è già inserito in una Scene.
     * @post il form è chiuso; formAperto == null.
     */
    @Override
    public void apriFormDocente(Docente docenteDaModificare) {
        String titolo = (docenteDaModificare == null) ? "Nuovo docente" : "Modifica docente";
        formAperto = new DocenteFormDialog(getScene().getWindow(), titolo);

        String emailOriginale = null;
        if (docenteDaModificare != null) {
            formAperto.precompila(docenteDaModificare);
            emailOriginale = docenteDaModificare.getEmail();
        }

        try {
            boolean salvato = false;
            while (!salvato) {
                formAperto.showAndWait();
                if (!formAperto.isConfermato()) {
                    return;
                }
                salvato = controller.salvaDocente(emailOriginale, formAperto.getNomeInserito(), formAperto.getCognomeInserito(), formAperto.getEmailInserita());
            }
        } finally {
            formAperto = null;
        }
    }

    /*!
     * @brief Inoltra un messaggio di errore al form docente aperto.
     *
     * @param[in] messaggio descrizione del campo o del vincolo violato.
     *
     * @pre il form è stato aperto tramite apriFormDocente.
     * @post alla successiva visualizzazione il form mostra messaggio e mantiene i dati digitati.
     */
    @Override
    public void mostraErroreForm(String messaggio) {
        if (formAperto != null) {
            formAperto.mostraErroreValidazione(messaggio);
        }
    }
}
