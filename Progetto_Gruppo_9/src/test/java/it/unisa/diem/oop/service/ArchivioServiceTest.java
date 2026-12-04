package it.unisa.diem.oop.service;

import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.persistence.ArchivioRepository;


import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.ArchivioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di ArchivioService con repository in memoria e orologio fisso.
 */
public class ArchivioServiceTest {

    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 3, 12, 0);

    private RepositoryInMemoria repository;
    private ArchivioService archivio;
    private Aula aula;
    private Docente docente;
    private Prenotazione prenotazione;

    @BeforeEach
    public void setUp() throws ValidazioneException {
        repository = new RepositoryInMemoria();
        archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(ADESSO));
        aula = new Aula("p3", "Aula P3", "E", 0, 100);
        docente = new Docente("M.Rossi@unisa.it", "Mario", "Rossi");
        prenotazione = new Prenotazione("1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                                        LocalDate.of(2026, 12, 3), LocalTime.of(9, 0), LocalTime.of(11, 0), null);
    }

    @Test
    public void primaDelCaricamentoLArchivioEVuoto() {
        assertTrue(archivio.getAuleInterne().isEmpty());
        assertTrue(archivio.getDocentiInterni().isEmpty());
        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
    }

    @Test
    public void caricaDatiInizialiIndicizzaPerChiaveNormalizzata() throws PersistenzaException {
        repository.aule.add(aula);
        repository.docenti.add(docente);
        repository.prenotazioni.add(prenotazione);

        archivio.caricaDatiIniziali();

        assertSame(aula, archivio.getAuleInterne().get("P3"));
        assertSame(docente, archivio.getDocentiInterni().get("m.rossi@unisa.it"));
        assertEquals(1, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void getIstanteCorrenteUsaIlClock() {
        assertEquals(ADESSO, archivio.getIstanteCorrente());
    }

    @Test
    public void salvaORollbackApplicaESalva() throws PersistenzaException {
        archivio.salvaORollback(() -> archivio.getAuleInterne().put(aula.getCodice(), aula));

        assertSame(aula, archivio.getAuleInterne().get("P3"));
        assertEquals(1, repository.salvataggi);
        assertEquals(1, repository.aule.size());
    }

    @Test
    public void salvataggioFallitoRipristinaLoStatoPrecedente() throws PersistenzaException {
        repository.docenti.add(docente);
        archivio.caricaDatiIniziali();
        repository.fallisciSalvataggio = true;

        assertThrows(PersistenzaException.class, () -> archivio.salvaORollback(() -> {
            archivio.getAuleInterne().put(aula.getCodice(), aula);
            archivio.getDocentiInterni().clear();
            archivio.getPrenotazioniInterne().add(prenotazione);
        }));

        assertTrue(archivio.getAuleInterne().isEmpty());
        assertSame(docente, archivio.getDocentiInterni().get("m.rossi@unisa.it"));
        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
    }

    @Test
    public void ilRipristinoMantieneValidiIRiferimentiAlleCollezioni() throws PersistenzaException {
        java.util.Map<String, Aula> riferimento = archivio.getAuleInterne();
        repository.fallisciSalvataggio = true;

        assertThrows(PersistenzaException.class,
                     () -> archivio.salvaORollback(() -> riferimento.put(aula.getCodice(), aula)));

        assertSame(riferimento, archivio.getAuleInterne());
        assertTrue(riferimento.isEmpty());
    }
}
