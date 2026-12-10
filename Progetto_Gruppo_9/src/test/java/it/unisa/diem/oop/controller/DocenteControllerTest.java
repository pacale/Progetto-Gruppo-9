package it.unisa.diem.oop.controller;




import it.unisa.diem.oop.controller.DocenteController;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneDocenti;
import it.unisa.diem.oop.service.RepositoryInMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di DocenteController con viste fittizie.
 */
public class DocenteControllerTest {

    private GestioneDocenti gestione;
    private VisteFinte viste;
    private DocenteController controller;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws Exception {
        RepositoryInMemoria repository = new RepositoryInMemoria();
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        repository.docenti.addAll(Arrays.asList(rossi, bianchi));
        
        ArchivioService archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(LocalDateTime.of(2026, 12, 3, 12, 0)));
        archivio.caricaDatiIniziali();
        
        gestione = new GestioneDocenti(archivio);
        viste = new VisteFinte();
        controller = new DocenteController(gestione, viste, viste);
    }

    @Test
    public void caricaDocentiMostraLElencoOrdinato() {
        controller.caricaDocenti();

        assertEquals(Arrays.asList(bianchi, rossi), viste.docentiMostrati);
    }

    @Test
    public void cercaDocentiMostraIRisultati() {
        controller.cercaDocenti("ross", "");

        assertEquals(Arrays.asList(rossi), viste.docentiMostrati);
    }

    @Test
    public void ripristinaFiltriPulisceEMostraTutti() {
        controller.ripristinaFiltri();

        assertEquals(1, viste.filtriPuliti);
        assertEquals(2, viste.docentiMostrati.size());
    }

    @Test
    public void salvaNuovoDocenteRiuscito() {
        assertTrue(controller.salvaDocente(null, "Giulia", "Verdi", "G.Verdi@unisa.it"));

        assertEquals(3, gestione.elencaOrdinati().size());
        assertEquals(3, viste.docentiMostrati.size());
        assertEquals(1, viste.info.size());
    }

    @Test
    public void salvaConEmailNonValidaTieneApertoIlForm() {
        assertFalse(controller.salvaDocente(null, "Giulia", "Verdi", "g.verdi@gmail.com"));

        assertEquals(1, viste.erroriForm.size());
        assertEquals(2, gestione.elencaOrdinati().size());
    }

    @Test
    public void salvaConEmailDuplicataTieneApertoIlForm() {
        assertFalse(controller.salvaDocente(null, "Mario", "Rossetti", "M.ROSSI@unisa.it"));
        assertEquals(1, viste.erroriForm.size());
    }

    @Test
    public void salvaModificaUsaLEmailOriginale() {
        assertTrue(controller.salvaDocente("m.rossi@unisa.it", "Mario", "Rossi", "mario.rossi@unisa.it"));

        assertEquals("mario.rossi@unisa.it", gestione.cerca("Rossi", null).get(0).getEmail());
    }

    @Test
    public void apriFormModificaSenzaSelezioneMostraErrore() {
        controller.apriFormModifica(null);

        assertEquals(1, viste.errori.size());
        assertFalse(viste.formAperto);
    }

    @Test
    public void apriFormPassaIlDocenteAllaVista() {
        controller.apriFormModifica(rossi);
        assertSame(rossi, viste.elementoNelForm);

        controller.apriFormInserimento();
        assertNull(viste.elementoNelForm);
    }

    @Test
    public void cancellaRispettaLaConfermaDellUtente() {
        viste.rispostaConferma = false;
        controller.cancellaDocente(rossi);
        assertEquals(2, gestione.elencaOrdinati().size());

        viste.rispostaConferma = true;
        controller.cancellaDocente(rossi);
        assertEquals(Arrays.asList(bianchi), gestione.elencaOrdinati());
    }

    @Test
    public void cancellaSenzaSelezioneMostraErrore() {
        controller.cancellaDocente(null);

        assertEquals(1, viste.errori.size());
        assertEquals(0, viste.conferme);
    }
    
    private DocenteController creaControllerCon(RepositoryInMemoria repository) throws Exception {
        ArchivioService archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(LocalDateTime.of(2026, 12, 3, 12, 0)));
        archivio.caricaDatiIniziali();
        gestione = new GestioneDocenti(archivio);
        viste = new VisteFinte();
        return new DocenteController(gestione, viste, viste);
    }
    
    @Test
    public void cancellaConPrenotazioniFutureMostraErroreSenzaChiedereConferma() throws Exception {
        RepositoryInMemoria repository = new RepositoryInMemoria();
        Aula p3 = new Aula("P3", "Aula P3", "E", 0, 40);
        repository.aule.add(p3);
        repository.docenti.addAll(Arrays.asList(rossi, bianchi));
        repository.prenotazioni.add(new Prenotazione("1", null, p3, rossi, TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), null));
        controller = creaControllerCon(repository);

        controller.cancellaDocente(rossi);

        assertEquals(1, viste.errori.size());
        assertEquals(0, viste.conferme);
        assertEquals(2, gestione.elencaOrdinati().size());
    }
    
    @Test
    public void cancellaConSalvataggioFallitoMostraErroreEMantieneIlDocente() throws Exception {
        RepositoryInMemoria repository = new RepositoryInMemoria();
        repository.docenti.addAll(Arrays.asList(rossi, bianchi));
        controller = creaControllerCon(repository);
        repository.fallisciSalvataggio = true;

        controller.cancellaDocente(bianchi);

        assertEquals(Arrays.asList("Errore di scrittura simulato."), viste.errori);
        assertTrue(viste.info.isEmpty());
        assertEquals(2, gestione.elencaOrdinati().size());
    }
}

