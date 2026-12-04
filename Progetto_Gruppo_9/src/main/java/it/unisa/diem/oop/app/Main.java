package it.unisa.diem.oop.app;

import it.unisa.diem.oop.service.ArchivioService;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.stage.Stage;


/**
 * @brief Punto di avvio dell'applicazione JavaFX di gestione prenotazione aule.
 *
 * inizializza ArchivioService e collega i servizi,
 * i controller e la finestra principale.
 */
public class Main extends Application{
    /// La scelta di usare le classi Path e Paths serve per rendere il percorso indipendente dalla macchina sulla quale si fa girare
    private static final Path PERCORSO_ARCHIVIO_DEFAULT = Paths.get("archivio_prenotazioni.dat");
 
     /**
     * @brief Entry point standard Java; avvia il runtime JavaFX.
     * @param args argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * @brief Entry point JavaFX: carica l'archivio e mostra la finestra principale.
     *
     * In caso di errore di caricamento segnala il problema tramite Alert JavaFX
     * e termina l'applicazione senza sovrascrivere il file.
     *
     * @param primaryStage stage primario fornito da JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        throw new UnsupportedOperationException("TODO");
    }
    
    /**
     * @brief Crea il repository locale, istanzia ArchivioService e carica i dati iniziali.
     * @return istanza inizializzata di ArchivioService.
     * @throws PersistenzaException se il file è illeggibile o malformato.
     */
    private ArchivioService inizializzaArchivio() {
        throw new UnsupportedOperationException("TODO");
    }
    
    /**
     * @brief Istanzia servizi, controller e MainFrame, collegandoli sullo Stage primario.
     * @param archivioService servizio di archivio già caricato.
     * @param primaryStage stage primario JavaFX.
     */
    private void costruisciECollegaApplicazione(ArchivioService archivioService, Stage primaryStage) {
        throw new UnsupportedOperationException("TODO");
    }
    
    /**
     * @brief Mostra un Alert JavaFX di tipo ERROR in caso di fallimento all'avvio.
     * @param messaggio descrizione dell'errore da visualizzare all'utente.
     */
    private void mostraErroreAvvio(String messaggio) {
        throw new UnsupportedOperationException("TODO");
    }
}
