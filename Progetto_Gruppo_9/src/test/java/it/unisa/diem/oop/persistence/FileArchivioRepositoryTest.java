package it.unisa.diem.oop.persistence;

import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.persistence.FileArchivioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di FileArchivioRepository su file temporanei.
 */
public class FileArchivioRepositoryTest {

    private Path cartella;
    private Path file;
    private FileArchivioRepository repository;
    private Aula aula;
    private Docente docente;
    private Prenotazione prenotazione;

    @BeforeEach
    public void setUp() throws IOException, ValidazioneException {
        cartella = Files.createTempDirectory("archivio-test");
        file = cartella.resolve("archivio.dat");
        repository = new FileArchivioRepository(file);
        aula = new Aula("P3", "Aula P3", "E", 0, 100);
        docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        prenotazione = new Prenotazione("1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                                        LocalDate.of(2026, 12, 3), LocalTime.of(9, 0), LocalTime.of(11, 0), null);
    }

    @Test
    public void getPercorsoFileRestituisceIlPercorsoDelCostruttore() {
        assertEquals(file, repository.getPercorsoFile());
    }

    @Test
    public void fileInesistenteDaArchiviVuoti() throws PersistenzaException {
        assertTrue(repository.caricaAule().isEmpty());
        assertTrue(repository.caricaDocenti().isEmpty());
        assertTrue(repository.caricaPrenotazioni().isEmpty());
        assertFalse(Files.exists(file));   // la lettura non crea il file
    }

    @Test
    public void salvaTuttoPoiCaricaRestituisceGliStessiElementi() throws PersistenzaException {
        repository.salvaTutto(Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(prenotazione));

        assertEquals(Arrays.asList(aula), repository.caricaAule());
        assertEquals(Arrays.asList(docente), repository.caricaDocenti());
        List<Prenotazione> lette = repository.caricaPrenotazioni();
        assertEquals(1, lette.size());
        assertEquals("1", lette.get(0).getId());
        assertEquals(aula, lette.get(0).getAula());
        assertEquals(LocalTime.of(11, 0), lette.get(0).getOraFine());
    }

    @Test
    public void unNuovoSalvataggioSostituisceIlPrecedente() throws PersistenzaException {
        repository.salvaTutto(Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(prenotazione));
        repository.salvaTutto(Collections.<Aula>emptyList(), Arrays.asList(docente), Collections.<Prenotazione>emptyList());

        assertTrue(repository.caricaAule().isEmpty());
        assertTrue(repository.caricaPrenotazioni().isEmpty());
        assertEquals(1, repository.caricaDocenti().size());
    }

    @Test
    public void fileMalformatoSollevaEccezioneSenzaModificarlo() throws IOException {
        byte[] spazzatura = "non è un archivio".getBytes("UTF-8");
        Files.write(file, spazzatura);

        assertThrows(PersistenzaException.class, () -> repository.caricaAule());
        assertThrows(PersistenzaException.class, () -> repository.caricaDocenti());
        assertThrows(PersistenzaException.class, () -> repository.caricaPrenotazioni());
        assertTrue(Arrays.equals(spazzatura, Files.readAllBytes(file)));
    }

    @Test
    public void percorsoCheNonEUnFileRegolareSollevaEccezione() throws IOException {
        Files.createDirectory(file);

        assertThrows(PersistenzaException.class, () -> repository.caricaAule());
    }

    @Test
    public void salvataggioInCartellaInesistenteSollevaEccezione() {
        FileArchivioRepository repositoryInCartellaInesistente =
                new FileArchivioRepository(cartella.resolve("non-esiste").resolve("archivio.dat"));

        assertThrows(PersistenzaException.class, () -> repositoryInCartellaInesistente.salvaTutto(
                Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(prenotazione)));
    }

    @Test
    public void salvataggioNonLasciaFileTemporaneiNellaCartella() throws PersistenzaException, IOException {
        repository.salvaTutto(Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(prenotazione));
        repository.salvaTutto(Arrays.asList(aula), Arrays.asList(docente), Arrays.asList(prenotazione));

        try (java.util.stream.Stream<Path> contenuto = Files.list(cartella)) {
            assertEquals(1L, contenuto.count());
        }
    }
}
