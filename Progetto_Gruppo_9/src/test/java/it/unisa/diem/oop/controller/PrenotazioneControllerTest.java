package it.unisa.diem.oop.controller;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import it.unisa.diem.oop.controller.PrenotazioneController;
import it.unisa.diem.oop.controller.PrenotazioneController;
import it.unisa.diem.oop.controller.SceltaCancellazioneSerie;
import it.unisa.diem.oop.controller.SceltaCancellazioneSerie;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestioneAule;
import it.unisa.diem.oop.service.GestioneDocenti;
import it.unisa.diem.oop.service.GestionePrenotazioni;
import it.unisa.diem.oop.service.RepositoryInMemoria;
import java.util.*;
import java.time.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class PrenotazioneControllerTest {
    
    private static final LocalDate GIOVEDI = LocalDate.of(2026, 12, 3);

    private RepositoryInMemoria repository;
    private GestionePrenotazioni gestione;
    private VisteFinte viste;
    private PrenotazioneController controller;
    private Aula p3;
    private Docente rossi;
    
    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        p3 = new Aula("P3", "Aula P3", "E", 0, 40);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        repository.aule.add(p3);
        repository.docenti.add(rossi);
        controller = creaController();
    }
    
    private PrenotazioneController creaController() throws Exception {
        
        ArchivioService archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(LocalDateTime.of(2026, 12, 1, 8, 0)));
        archivio.caricaDatiIniziali();
        gestione = new GestionePrenotazioni(archivio);
        viste = new VisteFinte();
        return new PrenotazioneController(gestione, new GestioneAule(archivio), new GestioneDocenti(archivio), viste, viste, viste);
    }

    private boolean salvaLezione(String inizio, String fine) {
        return controller.salvaPrenotazione(p3, rossi, TipoAttivita.LEZIONE, "Analisi I", GIOVEDI, inizio, fine, false, null);
    }

    @Test
    public void caricaPrenotazioniAggiornaSelettoriETabella() {
        controller.caricaPrenotazioni();

        assertEquals(Arrays.asList(p3), viste.auleSelettori);
        assertEquals(Arrays.asList(rossi), viste.docentiSelettori);
        assertTrue(viste.prenotazioniMostrate.isEmpty());
    }

    @Test
    public void salvaPrenotazioneSingolaRiuscita() {
        assertTrue(salvaLezione("09:00", "11:00"));

        assertEquals(1, viste.prenotazioniMostrate.size());
        assertEquals(1, viste.info.size());
        assertTrue(viste.erroriForm.isEmpty());
    }

    @Test
    public void salvaPrenotazioneRicorrenteRiuscita() throws Exception {
        assertTrue(controller.salvaPrenotazione(p3, rossi, TipoAttivita.LEZIONE, "Analisi I", GIOVEDI, "09:00", "11:00", true, GIOVEDI.plusWeeks(2)));

        assertEquals(3, gestione.elencaFiltrate(null, null, null, null, null,null).size());
    }

    @Test
    public void oraNonNelFormatoHHmmTieneApertoIlForm() throws Exception {
        assertFalse(salvaLezione("9:00", "11:00"));
        assertFalse(salvaLezione("24:00", "01:00"));   // senza parsing STRICT diventerebbe 00:00-01:00, valida
        assertFalse(salvaLezione("09:00", ""));
        assertFalse(salvaLezione("09.00", "11:00"));

        assertEquals(4, viste.erroriForm.size());
        assertTrue(gestione.elencaFiltrate(null, null, null, null, null, null).isEmpty());
    }

    @Test
    public void aulaODocenteNonSelezionatiTengonoApertoIlForm() {
        assertFalse(controller.salvaPrenotazione(null, rossi, TipoAttivita.LEZIONE, "X", GIOVEDI, "09:00", "11:00", false, null));
        assertFalse(controller.salvaPrenotazione(p3, null, TipoAttivita.LEZIONE, "X", GIOVEDI, "09:00", "11:00", false, null));
        assertEquals(2, viste.erroriForm.size());
    }

    @Test
    public void conflittoTieneApertoIlFormConIlMotivo() {
        salvaLezione("09:00", "11:00");

        assertFalse(salvaLezione("10:00", "12:00"));
        assertEquals(1, viste.erroriForm.size());
    }

    @Test
    public void filtraConFasciaIncompletaMostraErroreELasciaLaTabella() {
        controller.filtraPrenotazioni(null, null, GIOVEDI,GIOVEDI, "09:00", "");

        assertEquals(1, viste.errori.size());
        assertNull(viste.prenotazioniMostrate);
    }

    @Test
    public void filtraConFasciaValida() {
        salvaLezione("09:00", "11:00");

        controller.filtraPrenotazioni("P3", null, GIOVEDI, GIOVEDI, "08:00", "12:00");

        assertTrue(viste.errori.isEmpty());
        assertEquals(1, viste.prenotazioniMostrate.size());
    }
    
    @Test
    public void filtraConIntervalloDiDateInvertitoMostraErrore() {
        controller.filtraPrenotazioni(null, null, GIOVEDI.plusDays(1), GIOVEDI, "", "");

        assertEquals(1, viste.errori.size());
        assertNull(viste.prenotazioniMostrate);
    }

    @Test
    public void ripristinaFiltriPulisceEMostraTutto() {
        salvaLezione("09:00", "11:00");
        viste.filtriPuliti = 0;

        controller.ripristinaFiltri();

        assertEquals(1, viste.filtriPuliti);
        assertEquals(1, viste.prenotazioniMostrate.size());
    }

    @Test
    public void cercaAuleDisponibiliMostraLeAuleLibere() {
        controller.cercaAuleDisponibili(GIOVEDI, "09:00", "11:00", "");
        assertEquals(Arrays.asList(p3), viste.auleDisponibiliMostrate);

        salvaLezione("09:00", "11:00");
        controller.cercaAuleDisponibili(GIOVEDI, "10:00", "12:00", null);
        assertTrue(viste.auleDisponibiliMostrate.isEmpty());
    }

    @Test
    public void cercaAuleDisponibiliConParametriNonValidiMostraErrore() {
        controller.cercaAuleDisponibili(GIOVEDI, "09:00", "11:00", "zero");
        controller.cercaAuleDisponibili(GIOVEDI, "09:00", "11:00", "0");
        controller.cercaAuleDisponibili(null, "09:00", "11:00", "");

        assertEquals(3, viste.errori.size());
        assertNull(viste.auleDisponibiliMostrate);
    }

    @Test
    public void apriFormSenzaAuleODocentiMostraErrore() throws Exception {
        repository.aule.clear();
        controller = creaController();

        controller.apriFormInserimento();

        assertEquals(1, viste.errori.size());
        assertFalse(viste.formAperto);
    }

    @Test
    public void apriFormConAuleEDocenti() {
        controller.apriFormInserimento();

        assertTrue(viste.formAperto);
    }

    @Test
    public void cancellaPrenotazioneSingolaDopoConferma() throws Exception {
        salvaLezione("09:00", "11:00");
        Prenotazione p = gestione.elencaFiltrate(null,null, null, null, null, null).get(0);

        viste.rispostaConferma = false;
        controller.cancellaPrenotazione(p);
        assertEquals(1, gestione.elencaFiltrate(null, null, null, null, null, null).size());

        viste.rispostaConferma = true;
        controller.cancellaPrenotazione(p);
        assertTrue(gestione.elencaFiltrate(null,null, null, null, null, null).isEmpty());
    }

    private List<Prenotazione> serieDiQuattro() throws Exception {
        controller.salvaPrenotazione(p3, rossi, TipoAttivita.LEZIONE, "Analisi I", GIOVEDI,
                                     "09:00", "11:00", true, GIOVEDI.plusWeeks(3));
        return gestione.elencaFiltrate(null, null, null, null, null, null);
    }

    @Test
    public void cancellaOccorrenzaDiSerieRispettaLaSceltaDellUtente() throws Exception {
        List<Prenotazione> serie = serieDiQuattro();

        viste.rispostaSerie = SceltaCancellazioneSerie.ANNULLA;
        controller.cancellaPrenotazione(serie.get(1));
        assertEquals(4, gestione.elencaFiltrate(null, null, null, null, null, null).size());

        viste.rispostaSerie = SceltaCancellazioneSerie.SOLO_OCCORRENZA;
        controller.cancellaPrenotazione(serie.get(1));
        assertEquals(3, gestione.elencaFiltrate(null, null, null, null, null, null).size());

        viste.rispostaSerie = SceltaCancellazioneSerie.OCCORRENZE_SUCCESSIVE;
        controller.cancellaPrenotazione(serie.get(2));
        assertEquals(Arrays.asList(serie.get(0)), gestione.elencaFiltrate(null, null, null, null, null, null));
        assertEquals(0, viste.conferme);   // per le serie la scelta sostituisce la conferma
    }

    @Test
    public void cancellaSenzaSelezioneMostraErrore() {
        controller.cancellaPrenotazione(null);

        assertEquals(1, viste.errori.size());
    }
    
    @Test
    public void salvataggioSuFileFallitoTieneApertoIlFormConIlMessaggio() throws Exception {
        repository.fallisciSalvataggio = true;

        assertFalse(salvaLezione("09:00", "11:00"));

        assertEquals(Arrays.asList("Errore di scrittura simulato."), viste.erroriForm);
        assertTrue(gestione.elencaFiltrate(null, null, null, null, null, null).isEmpty());
        assertTrue(repository.prenotazioni.isEmpty());
    }
}
