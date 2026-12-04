package it.unisa.diem.oop.controller;

import it.unisa.diem.oop.controller.AulaController;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneAule;
import it.unisa.diem.oop.service.RepositoryInMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di AulaController con viste fittizie.
 */
public class AulaControllerTest {

    private RepositoryInMemoria repository;
    private GestioneAule gestione;
    private VisteFinte viste;
    private AulaController controller;
    private Aula p3;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        p3 = new Aula("P3", "Aula P3", "E", 0, 40);
        repository.aule.add(p3);
        ArchivioService archivio = new ArchivioService(repository,
                RepositoryInMemoria.orologioAlle(LocalDateTime.of(2026, 12, 3, 12, 0)));
        archivio.caricaDatiIniziali();
        gestione = new GestioneAule(archivio);
        viste = new VisteFinte();
        controller = new AulaController(gestione, viste, viste);
    }

    @Test
    public void caricaAuleMostraTutteLeAule() {
        controller.caricaAule();

        assertEquals(gestione.elencaTutte(), viste.auleMostrate);
    }

    @Test
    public void cercaConCapienzaNonNumericaMostraErroreELasciaLaTabella() {
        controller.cercaAule("", "", "tanti");

        assertEquals(1, viste.errori.size());
        assertNull(viste.auleMostrate);
    }

    @Test
    public void cercaConCapienzaValidaMostraIRisultati() {
        controller.cercaAule("", "", " 50 ");

        assertTrue(viste.errori.isEmpty());
        assertTrue(viste.auleMostrate.isEmpty());
    }

    @Test
    public void ripristinaFiltriPulisceEMostraTutto() {
        controller.ripristinaFiltri();

        assertEquals(1, viste.filtriPuliti);
        assertEquals(1, viste.auleMostrate.size());
    }

    @Test
    public void salvaNuovaAulaRiuscito() {
        boolean esito = controller.salvaAula(null, "p4", "Aula P4", "E", "-1", "60");

        assertTrue(esito);
        assertEquals(2, gestione.elencaTutte().size());
        assertEquals(2, viste.auleMostrate.size());
        assertEquals(1, viste.info.size());
        assertTrue(viste.erroriForm.isEmpty());
    }

    @Test
    public void salvaConPianoNonNumericoTieneApertoIlForm() {
        boolean esito = controller.salvaAula(null, "P4", "Aula P4", "E", "primo", "60");

        assertFalse(esito);
        assertEquals(1, viste.erroriForm.size());
        assertEquals(1, gestione.elencaTutte().size());
    }

    @Test
    public void salvaConCapienzaVuotaOCampoObbligatorioVuotoTieneApertoIlForm() {
        assertFalse(controller.salvaAula(null, "P4", "Aula P4", "E", "0", ""));
        assertFalse(controller.salvaAula(null, "", "Aula P4", "E", "0", "10"));
        assertEquals(2, viste.erroriForm.size());
    }

    @Test
    public void salvaConCodiceDuplicatoTieneApertoIlForm() {
        assertFalse(controller.salvaAula(null, "p3", "Altra", "E", "0", "10"));
        assertEquals(1, viste.erroriForm.size());
    }

    @Test
    public void salvaModificaUsaIlCodiceOriginale() {
        assertTrue(controller.salvaAula("P3", "P3", "Aula rinnovata", "E", "0", "45"));
        assertEquals("Aula rinnovata", gestione.elencaTutte().get(0).getNome());
    }

    @Test
    public void apriFormModificaSenzaSelezioneMostraErrore() {
        controller.apriFormModifica(null);

        assertEquals(1, viste.errori.size());
        assertFalse(viste.formAperto);
    }

    @Test
    public void apriFormPassaLAulaAllaVista() {
        controller.apriFormModifica(p3);
        assertSame(p3, viste.elementoNelForm);

        controller.apriFormInserimento();
        assertNull(viste.elementoNelForm);
    }

    @Test
    public void cancellaNonEseguitaSeLUtenteAnnulla() {
        viste.rispostaConferma = false;

        controller.cancellaAula(p3);

        assertEquals(1, viste.conferme);
        assertEquals(1, gestione.elencaTutte().size());
    }

    @Test
    public void cancellaConfermataRimuoveLAula() {
        controller.cancellaAula(p3);

        assertTrue(gestione.elencaTutte().isEmpty());
        assertTrue(viste.auleMostrate.isEmpty());
        assertEquals(1, viste.info.size());
    }

    @Test
    public void cancellaConPrenotazioniFutureMostraErroreSenzaChiedereConferma() throws Exception {
        Docente rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        repository.docenti.add(rossi);
        repository.prenotazioni.add(new Prenotazione("1", null, p3, rossi, TipoAttivita.LEZIONE, "X",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), null));
        ArchivioService archivio = new ArchivioService(repository,
                RepositoryInMemoria.orologioAlle(LocalDateTime.of(2026, 12, 3, 12, 0)));
        archivio.caricaDatiIniziali();
        controller = new AulaController(new GestioneAule(archivio), viste, viste);

        controller.cancellaAula(p3);

        assertEquals(0, viste.conferme);
        assertEquals(1, viste.errori.size());
    }

    @Test
    public void cancellaSenzaSelezioneMostraErrore() {
        controller.cancellaAula(null);

        assertEquals(1, viste.errori.size());
        assertEquals(0, viste.conferme);
    }
}
