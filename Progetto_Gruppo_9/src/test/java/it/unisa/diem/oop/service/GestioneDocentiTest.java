
package it.unisa.diem.oop.service;

import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneDocenti;

import it.unisa.diem.oop.exception.DuplicatoException;
import it.unisa.diem.oop.exception.ElementoNonTrovatoException;
import it.unisa.diem.oop.exception.OperazioneNonConsentitaException;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneDocenti;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di GestioneDocenti (UC06–UC10).
 */
public class GestioneDocentiTest {

    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 3, 12, 0);
    private static final LocalDate IERI = LocalDate.of(2026, 12, 2);
    private static final LocalDate DOMANI = LocalDate.of(2026, 12, 4);

    private RepositoryInMemoria repository;
    private ArchivioService archivio;
    private GestioneDocenti gestione;
    private Aula p3;
    private Docente rossi;
    private Docente bianchi;
    private Docente deLuca;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        p3 = new Aula("P3", "Aula P3", "E", 0, 40);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        deLuca = new Docente("a.deluca@unisa.it", "Anna", "de Luca");
        repository.aule.add(p3);
        repository.docenti.addAll(Arrays.asList(rossi, bianchi, deLuca));
        archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(ADESSO));
        archivio.caricaDatiIniziali();
        gestione = new GestioneDocenti(archivio);
    }

    private Prenotazione prenotazione(String id, Docente docente, LocalDate data) throws ValidazioneException {
        return new Prenotazione(id, null, p3, docente, TipoAttivita.LEZIONE, "Analisi I",
                                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null);
    }

    private void conPrenotazioni(Prenotazione... prenotazioni) throws PersistenzaException {
        repository.prenotazioni.addAll(Arrays.asList(prenotazioni));
        archivio.caricaDatiIniziali();
    }

    @Test
    public void elencaOrdinatiPerCognomeENome() {
        assertEquals(Arrays.asList(bianchi, deLuca, rossi), gestione.elencaOrdinati());
    }

    @Test
    public void inserisciAggiungeIlDocenteESalva() throws Exception {
        Docente nuovo = new Docente("g.verdi@unisa.it", "Giulia", "Verdi");

        gestione.inserisci(nuovo);

        assertTrue(gestione.elencaOrdinati().contains(nuovo));
        assertTrue(repository.docenti.contains(nuovo));
    }

    @Test
    public void inserisciRifiutaEmailGiaPresenteIgnorandoMaiuscole() throws Exception {
        Docente duplicato = new Docente("M.ROSSI@unisa.it", "Marco", "Rossetti");

        assertThrows(DuplicatoException.class, () -> gestione.inserisci(duplicato));
        assertEquals(0, repository.salvataggi);
    }

    @Test
    public void inserisciRifiutaEmailPresenteNelloStoricoDiUnDocenteCancellato() throws Exception {
        Docente cancellato = new Docente("x.neri@unisa.it", "Xeno", "Neri");
        conPrenotazioni(prenotazione("1", cancellato, IERI));

        assertThrows(DuplicatoException.class,
                     () -> gestione.inserisci(new Docente("X.Neri@unisa.it", "Altro", "Neri")));
    }

    @Test
    public void modificaAggiornaIlDocenteInTutteLePrenotazioni() throws Exception {
        conPrenotazioni(prenotazione("1", rossi, IERI), prenotazione("2", rossi, DOMANI));
        Docente rossiNuovaEmail = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");

        gestione.modifica("M.Rossi@unisa.it", rossiNuovaEmail);

        assertFalse(archivio.getDocentiInterni().containsKey("m.rossi@unisa.it"));
        assertSame(rossiNuovaEmail, archivio.getDocentiInterni().get("mario.rossi@unisa.it"));
        for (Prenotazione p : archivio.getPrenotazioniInterne()) {
            assertSame(rossiNuovaEmail, p.getDocente());
        }
    }

    @Test
    public void modificaRifiutaEmailDiUnAltroDocente() throws Exception {
        assertThrows(DuplicatoException.class, () -> gestione.modifica("m.rossi@unisa.it", new Docente("l.bianchi@unisa.it", "M", "R")));
    }

    @Test
    public void modificaDiDocenteInesistenteSollevaEccezione() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.modifica("nessuno@unisa.it", new Docente("nessuno@unisa.it", "N", "N")));
    }

    @Test
    public void cancellaBloccataSeCiSonoPrenotazioniFuture() throws Exception {
        conPrenotazioni(prenotazione("1", rossi, DOMANI));

        assertTrue(gestione.hasPrenotazioniAttive("M.ROSSI@unisa.it"));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestione.cancella("m.rossi@unisa.it"));
        assertTrue(archivio.getDocentiInterni().containsKey("m.rossi@unisa.it"));
    }

    @Test
    public void cancellaConservaLeprenotazioniPassate() throws Exception {
        conPrenotazioni(prenotazione("1", rossi, IERI));

        gestione.cancella("m.rossi@unisa.it");

        assertFalse(gestione.elencaOrdinati().contains(rossi));
        assertEquals(1, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void cancellaDocenteInesistenteSollevaEccezione() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.cancella("nessuno@unisa.it"));
    }

    @Test
    public void cercaPerCognomeIgnorandoMaiuscoleMantieneLOrdine() throws Exception {
        gestione.inserisci(new Docente("p.rossini@unisa.it", "Paolo", "Rossini"));

        assertEquals(Arrays.asList("Rossi", "Rossini"),
                     Arrays.asList(gestione.cerca("ROSS", null).get(0).getCognome(),
                                   gestione.cerca("ROSS", null).get(1).getCognome()));
    }

    @Test
    public void cercaPerEmailECombinazioneInAnd() {
        assertEquals(Arrays.asList(bianchi), gestione.cerca(null, "BIANCHI"));
        assertTrue(gestione.cerca("Rossi", "bianchi").isEmpty());
        assertEquals(3, gestione.cerca("", null).size());
    }
}

