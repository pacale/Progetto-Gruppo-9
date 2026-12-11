package it.unisa.diem.oop.app;

import java.nio.file.Path;
import java.nio.file.Paths;
import it.unisa.diem.oop.controller.AulaController;
import it.unisa.diem.oop.controller.DocenteController;
import it.unisa.diem.oop.controller.PrenotazioneController;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.persistence.FileArchivioRepository;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneAule;
import it.unisa.diem.oop.service.GestioneDocenti;
import it.unisa.diem.oop.service.GestionePrenotazioni;
import it.unisa.diem.oop.view.MainFrame;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;


/**
 * @brief Punto di avvio dell'applicazione JavaFX di gestione prenotazione aule.
 *
 * Inizializza ArchivioService e collega i servizi,
 * i controller e la finestra principale.
 */
public class Main extends Application{
    /// La scelta di usare le classi Path e Paths serve per rendere il percorso indipendente dalla macchina sulla quale si fa girare
    /// @brief Percorso predefinito del file di archivio (indipendente dal sistema operativo).
    private static final Path PERCORSO_ARCHIVIO_DEFAULT = Paths.get(System.getProperty("user.home"), "archivio_prenotazioni.dat");
 
     /*!
     * @brief Entry point standard Java; avvia il runtime JavaFX.
     *
     * @param[in] args argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    /*!
     * @brief Entry point JavaFX: carica l'archivio e mostra la finestra principale.
     *
     * In caso di errore di caricamento segnala il problema tramite Alert JavaFX
     * e termina l'applicazione senza sovrascrivere il file.
     *
     * @param[in] primaryStage stage primario fornito da JavaFX.
     *
     * @pre primaryStage != null
     */
    @Override
    public void start(Stage primaryStage) {
        
        try {
            costruisciECollegaApplicazione(inizializzaArchivio(), primaryStage);
        } catch (PersistenzaException e) {
            mostraErroreAvvio(e.getMessage());
            Platform.exit(); //chiusura ordinata di javaFX e successivamente della JVM
        }
    }
    
    /**
     * @brief Crea il repository locale, istanzia ArchivioService e carica i dati iniziali.
     * @return istanza inizializzata di ArchivioService.
     * @throws PersistenzaException se il file è illeggibile o malformato.
     */
    private ArchivioService inizializzaArchivio() throws PersistenzaException {
        ArchivioService archivio = new ArchivioService(new FileArchivioRepository(PERCORSO_ARCHIVIO_DEFAULT));
        archivio.caricaDatiIniziali();
        return archivio;
    }
    
    /*!
     * @brief Istanzia servizi, controller e MainFrame, collegandoli sullo Stage primario.
     *
     * @param[in] archivioService servizio di archivio già caricato.
     * @param[in] primaryStage    stage primario JavaFX.
     *
     * @pre archivioService != null && primaryStage != null
     */
    private void costruisciECollegaApplicazione(ArchivioService archivioService, Stage primaryStage) {
        GestioneAule gestioneAule = new GestioneAule(archivioService);
        GestioneDocenti gestioneDocenti = new GestioneDocenti(archivioService);
        GestionePrenotazioni gestionePrenotazioni = new GestionePrenotazioni(archivioService);

        MainFrame finestra = new MainFrame(primaryStage);
        AulaController aulaController = new AulaController(gestioneAule, finestra, finestra.getAulaPanel());
        DocenteController docenteController = new DocenteController(gestioneDocenti, finestra, finestra.getDocentiPanel());
        //PrenotazioneController gestisce sia prenotazioniPanel sia disponibilitaPanel
        PrenotazioneController prenotazioneController = new PrenotazioneController(gestionePrenotazioni, gestioneAule, gestioneDocenti, finestra, finestra.getPrenotazioniPanel(), finestra.getDisponibilitaPanel());

        finestra.getAulaPanel().setController(aulaController);
        finestra.getDocentiPanel().setController(docenteController);
        finestra.getPrenotazioniPanel().setController(prenotazioneController); 
        finestra.getDisponibilitaPanel().setController(prenotazioneController);
        
        finestra.setAzioneAllaSelezionePrenotazioni(() -> prenotazioneController.ripristinaFiltri());
        finestra.setAzioneAllaSelezioneAule(() -> aulaController.ripristinaFiltri());
        finestra.setAzioneAllaSelezioneDocenti(() -> docenteController.ripristinaFiltri());
        finestra.setAzioneAllaSelezioneDisponibilita(() -> prenotazioneController.ripristinaFiltriDisponibilita());

        aulaController.caricaAule();
        docenteController.caricaDocenti();
        prenotazioneController.caricaPrenotazioni();
        finestra.mostra();
    }
    
    /*!
     * @brief Mostra un Alert JavaFX di tipo ERROR in caso di fallimento all'avvio.
     *
     * @param[in] messaggio descrizione dell'errore da visualizzare all'utente.
     *
     * @pre messaggio != null
     */
    private void mostraErroreAvvio(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore di avvio");
        alert.setHeaderText("Impossibile caricare l'archivio");
        alert.setContentText(messaggio);
        alert.showAndWait(); //show and wait, perchè aspetta il press del tasto ok, il platform nello start non parte finche non premi ok
    }
}
