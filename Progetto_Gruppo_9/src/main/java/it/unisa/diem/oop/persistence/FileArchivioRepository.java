package it.unisa.diem.oop.persistence;

import java.nio.file.Path;
import java.util.List;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * @brief Legge e scrive aule, docenti e prenotazioni su un file locale.
 *
 * Restituisce archivi vuoti se il file non esiste e solleva
 * PersistenzaException, senza sovrascriverlo, se il file è illeggibile o
 * malformato.
 *
 * @invariant percorsoFile != null
 *
 * @see ArchivioRepository
 * @see it.unisa.diem.oop.app.Main
 */
public class FileArchivioRepository implements ArchivioRepository {

    /** @brief Percorso del file di archivio sul disco locale. */
    private final Path percorsoFile;
    
     /**
     * @brief Contenuto serializzato del file: i tre elenchi salvati insieme in un'unica scrittura.
     */
    private static final class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        private final ArrayList<Aula> aule;
        private final ArrayList<Docente> docenti;
        private final ArrayList<Prenotazione> prenotazioni;

        private Snapshot(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
            this.aule = new ArrayList<>(aule);
            this.docenti = new ArrayList<>(docenti);
            this.prenotazioni = new ArrayList<>(prenotazioni);
        }
    }
    
    /*!
     * @brief Crea un repository associato al file indicato.
     *
     * Il costruttore non accede al disco: il file viene letto solo dai metodi carica*.
     *
     * @param[in] percorsoFile percorso del file di archivio.
     *
     * @pre  percorsoFile != null
     * @post getPercorsoFile().equals(percorsoFile)
     */
    public FileArchivioRepository(Path percorsoFile) {
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Restituisce il percorso del file di archivio.
     * @return percorso del file, mai null.
     */
    public Path getPercorsoFile() {
        return percorsoFile;
    }

    /**
     * @brief Carica dal file tutte le aule.
     *
     * @pre  nessuna.
     * @post il file su disco non viene modificato.
     *
     * @return lista (eventualmente vuota) delle aule; vuota se il file non esiste; mai null.
     *
     * @throws PersistenzaException se il file esiste ma è illeggibile o malformato.
     *
     * @see ArchivioRepository#caricaAule()
     * @see it.unisa.diem.oop.service.ArchivioService
     * @see #leggiSnapshotDaFile()
     */
    @Override
    public List<Aula> caricaAule() throws PersistenzaException {
        Snapshot snapshot = (Snapshot) leggiSnapshotDaFile();
        return snapshot == null ? new ArrayList<>() : new ArrayList<>(snapshot.aule);
    }

    /**
     * @brief Carica dal file tutti i docenti.
     *
     * @pre  nessuna.
     * @post il file su disco non viene modificato.
     *
     * @return lista (eventualmente vuota) dei docenti; vuota se il file non esiste; mai null.
     *
     * @throws PersistenzaException se il file esiste ma è illeggibile o malformato.
     *
     * @see ArchivioRepository#caricaDocenti()
     * @see it.unisa.diem.oop.service.ArchivioService
     * @see #leggiSnapshotDaFile()
     */
    @Override
    public List<Docente> caricaDocenti() throws PersistenzaException {
        Snapshot snapshot = (Snapshot) leggiSnapshotDaFile();
        return snapshot == null ? new ArrayList<>() : new ArrayList<>(snapshot.docenti);
    }

    /**
     * @brief Carica dal file tutte le prenotazioni, comprese le passate.
     *
     * @pre  nessuna.
     * @post il file su disco non viene modificato.
     *
     * @return lista (eventualmente vuota) delle prenotazioni; vuota se il file non esiste; mai null.
     *
     * @throws PersistenzaException se il file esiste ma è illeggibile o malformato.
     *
     * @see ArchivioRepository#caricaPrenotazioni()
     * @see it.unisa.diem.oop.service.ArchivioService
     * @see #leggiSnapshotDaFile()
     */
    @Override
    public List<Prenotazione> caricaPrenotazioni() throws PersistenzaException {
        Snapshot snapshot = (Snapshot) leggiSnapshotDaFile();
        return snapshot == null ? new ArrayList<>() : new ArrayList<>(snapshot.prenotazioni);
    }

    /*!
     * @brief Salva sul file, in modo atomico, lo stato completo dell'archivio.
     *
     * @param[in] aule         elenco completo delle aule da salvare.
     * @param[in] docenti      elenco completo dei docenti da salvare.
     * @param[in] prenotazioni elenco completo delle prenotazioni da salvare.
     *
     * @pre  aule != null && docenti != null && prenotazioni != null
     *
     * @post se il metodo termina normalmente, il file contiene i tre elenchi, con gli stessi elementi
     *       e nello stesso ordine; se il file non esisteva, viene creato.
     * @post se viene sollevata l'eccezione, il file è nello stato precedente la chiamata
     *       (se non esisteva, continua a non esistere).
     * @post le liste passate non vengono modificate.
     *
     * @throws PersistenzaException se la scrittura non va a buon fine.
     *
     * @see it.unisa.diem.oop.persistence.ArchivioRepository#salvaTutto(java.util.List, java.util.List, java.util.List) 
     * @see scriviAtomicamente(Path, Object)
     */
    @Override
    public void salvaTutto(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws PersistenzaException {
        scriviAtomicamente(percorsoFile, new Snapshot(aule, docenti, prenotazioni));
    }

    /**
     * @brief Legge e deserializza l'intero contenuto del file di archivio.
     *
     * @pre  nessuna.
     * @post il file su disco non viene modificato.
     *
     * @return lo Snapshot letto dal file, oppure null se il file non esiste.
     *
     * @throws PersistenzaException se il file esiste ma non è leggibile, è malformato
     *         o non contiene uno Snapshot.
     *
     * @see verificaLeggibilitaFile(Path)
     */
    private Object leggiSnapshotDaFile() throws PersistenzaException {
        if (!Files.exists(percorsoFile)) return null;
        verificaLeggibilitaFile(percorsoFile);

        Object letto;
        try (ObjectInputStream ois= new ObjectInputStream(new BufferedInputStream(new FileInputStream(percorsoFile.toFile())))) {
            letto = ois.readObject();
        }catch (IOException | ClassNotFoundException e) {
            throw new PersistenzaException("Il file di archivio " + percorsoFile + " è danneggiato o non è un archivio valido.", e);
        }
        
        if (!(letto instanceof Snapshot))
            throw new PersistenzaException("Il file di archivio " + percorsoFile + " non contiene un archivio valido.");
        return letto;
    }

    /*!
     * @brief Scrive il contenuto su un file temporaneo e lo rinomina atomicamente sulla destinazione.
     *
     * @param[in] destinazione percorso del file finale da sostituire.
     * @param[in] contenuto    oggetto serializzabile da scrivere.
     *
     * @pre  destinazione != null && contenuto è Serializable
     * @pre  la cartella che contiene destinazione esiste ed è scrivibile
     *
     * @post se il metodo termina normalmente, il file destinazione contiene contenuto.
     * @post se viene sollevata l'eccezione, il file destinazione è invariato e il file temporaneo è stato eliminato (se possibile).
     *
     * @throws PersistenzaException se la scrittura o la rinomina falliscono.
     */
    private void scriviAtomicamente(Path destinazione, Object contenuto) throws PersistenzaException {
        Path cartella = destinazione.toAbsolutePath().getParent(); //percorso assoluto dalla radice del disco locale
        Path temporaneo = null;
        try {
            // il temporaneo sta nella stessa cartella: la rinomina resta sullo stesso file system
            temporaneo = Files.createTempFile(cartella, destinazione.getFileName().toString(), ".tmp");
            try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temporaneo)))) {
                oos.writeObject(contenuto);
            }
            try {
                Files.move(temporaneo, destinazione, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); //Atomic_Move permette di spostare il file tmp sul file dat in un unica operazione  
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaneo, destinazione, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            eliminaSilenziosamente(temporaneo);
            throw new PersistenzaException("Impossibile salvare l'archivio su " + destinazione + ".", e);
        }
    }

    /*!
     * @brief Controlla che un file esistente sia un file regolare leggibile.
     *
     * @param[in] percorso percorso del file da controllare.
     *
     * @pre  percorso != null
     * @post se il metodo termina normalmente, il file non esiste oppure è un file regolare leggibile.
     *
     * @throws PersistenzaException se il file esiste ma non è leggibile o non è un file regolare.
     */
    private void verificaLeggibilitaFile(Path percorso) throws PersistenzaException {
        if (Files.exists(percorso) && (!Files.isRegularFile(percorso) || !Files.isReadable(percorso)))
            throw new PersistenzaException("Il file di archivio " + percorso + " non è un file leggibile.");
    }
    
    /*!
     * @brief Elimina il file temporaneo rimasto dopo una scrittura fallita, ignorando ulteriori errori.
     *
     * @param[in] file file da eliminare, oppure null.
     */
    private void eliminaSilenziosamente(Path file) {
        if (file == null) return;
        try {
            Files.deleteIfExists(file);
        } catch (IOException ex) {
           
        }
    }
}
