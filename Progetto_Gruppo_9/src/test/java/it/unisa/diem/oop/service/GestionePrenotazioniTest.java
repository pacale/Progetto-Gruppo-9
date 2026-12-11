package it.unisa.diem.oop.service;

import it.unisa.diem.oop.exception.ConflittoPrenotazioneException;
import it.unisa.diem.oop.exception.ElementoNonTrovatoException;
import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.service.ArchivioService;
import it.unisa.diem.oop.service.GestionePrenotazioni;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di GestionePrenotazioni .
 */
public class GestionePrenotazioniTest {

    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 1, 8, 0);
    private static final LocalDate GIOVEDI = LocalDate.of(2026, 12, 3);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_13 = LocalTime.of(13, 0);

    private RepositoryInMemoria repository;
    private ArchivioService archivio;
    private GestionePrenotazioni gestione;
    private Aula p3;
    private Aula magna;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        p3 = new Aula("P3", "Aula P3", "E", 0, 40);
        magna = new Aula("MAGNA", "Aula Magna", "A", 1, 300);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        repository.aule.addAll(Arrays.asList(p3, magna));
        repository.docenti.addAll(Arrays.asList(rossi, bianchi));
        archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(ADESSO));
        archivio.caricaDatiIniziali();
        gestione = new GestionePrenotazioni(archivio);
    }

    private Prenotazione lezioneP3RossiGiovedi9_11() throws Exception {
        return gestione.inserisciSingola("p3", "M.Rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi I",
                                         GIOVEDI, ORE_9, ORE_11);
    }

    @Test
    public void inserisciSingolaRegistraLaPrenotazione() throws Exception {
        Prenotazione p = lezioneP3RossiGiovedi9_11();

        assertNotNull(p.getId());
        assertFalse(p.isRicorrente());
        assertSame(p3, p.getAula());
        assertSame(rossi, p.getDocente());
        assertEquals(Arrays.asList(p), archivio.getPrenotazioniInterne());
        assertEquals(1, repository.prenotazioni.size());
    }

    @Test
    public void inserisciSingolaGeneraIdDistinti() throws Exception {
        Prenotazione a = lezioneP3RossiGiovedi9_11();
        Prenotazione b = gestione.inserisciSingola("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi I",
                                                   GIOVEDI, ORE_11, ORE_13);

        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    public void aulaODocenteInesistentiSonoRifiutati() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.inserisciSingola(
                "ZZ", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "X", GIOVEDI, ORE_9, ORE_11));
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.inserisciSingola(
                "P3", "nessuno@unisa.it", TipoAttivita.LEZIONE, "X", GIOVEDI, ORE_9, ORE_11));
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.inserisciSingola(
                null, "m.rossi@unisa.it", TipoAttivita.LEZIONE, "X", GIOVEDI, ORE_9, ORE_11));
    }

    @Test
    public void datiNonValidiSonoRifiutati() {
        assertThrows(ValidazioneException.class, () -> gestione.inserisciSingola(
                "P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "X", GIOVEDI, ORE_11, ORE_9));
        assertThrows(ValidazioneException.class, () -> gestione.inserisciSingola(
                "P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, " ", GIOVEDI, ORE_9, ORE_11));
        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
    }

    @Test
    public void conflittoSullaStessaAulaRiportaDataERisorsa() throws Exception {
        lezioneP3RossiGiovedi9_11();

        ConflittoPrenotazioneException e = assertThrows(ConflittoPrenotazioneException.class,
                () -> gestione.inserisciSingola("P3", "l.bianchi@unisa.it", TipoAttivita.ESAME, "Fisica",
                                                GIOVEDI, LocalTime.of(10, 0), ORE_13));

        assertEquals(GIOVEDI, e.getDataConflitto());
        assertEquals("Aula P3", e.getRisorsaInConflitto());
        assertEquals(1, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void conflittoSulloStessoDocente() throws Exception {
        lezioneP3RossiGiovedi9_11();

        ConflittoPrenotazioneException e = assertThrows(ConflittoPrenotazioneException.class,
                () -> gestione.inserisciSingola("MAGNA", "m.rossi@unisa.it", TipoAttivita.ESAME, "Fisica",
                                                GIOVEDI, LocalTime.of(10, 0), ORE_13));

        assertEquals("Docente m.rossi@unisa.it", e.getRisorsaInConflitto());
    }

    @Test
    public void prenotazioniAdiacentiSonoConsentite() throws Exception {
        lezioneP3RossiGiovedi9_11();

        gestione.inserisciSingola("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi II", GIOVEDI, ORE_11, ORE_13);

        assertEquals(2, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void inserisciRicorrenteCreaUnaOccorrenzaASettimanaFinoAlTermineIncluso() throws Exception {
        LocalDate termine = GIOVEDI.plusWeeks(3);

        List<Prenotazione> serie = gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi I", GIOVEDI, termine, ORE_9, ORE_11);

        assertEquals(4, serie.size());
        Set<String> id = new HashSet<>();
        for (int i = 0; i < serie.size(); i++) {
            Prenotazione p = serie.get(i);
            assertEquals(GIOVEDI.plusWeeks(i), p.getData());
            assertEquals(serie.get(0).getSerieId(), p.getSerieId());
            assertEquals(termine, p.getDataTermineSerie());
            id.add(p.getId());
        }
        assertNotNull(serie.get(0).getSerieId());
        assertEquals(4, id.size());
        assertEquals(4, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void terminePrimaDelGiornoSettimanaleNonGeneraUnaOccorrenzaInPiu() throws Exception {
        List<Prenotazione> serie = gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi I", GIOVEDI, GIOVEDI.plusWeeks(2).minusDays(1), ORE_9, ORE_11);

        assertEquals(2, serie.size());
    }

    @Test
    public void unaSolaOccorrenzaInConflittoRifiutaLIntereSerie() throws Exception {
        LocalDate terzaSettimana = GIOVEDI.plusWeeks(2);
        gestione.inserisciSingola("P3", "l.bianchi@unisa.it", TipoAttivita.ESAME, "Fisica", terzaSettimana, ORE_9, ORE_11);

        ConflittoPrenotazioneException e = assertThrows(ConflittoPrenotazioneException.class,
                () -> gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi I",
                                                   GIOVEDI, GIOVEDI.plusWeeks(4), ORE_9, ORE_11));

        assertEquals(terzaSettimana, e.getDataConflitto());
        assertEquals(1, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void termineNonSuccessivoAllInizioERifiutato() {
        assertThrows(ValidazioneException.class, () -> gestione.inserisciRicorrente("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "X", GIOVEDI, GIOVEDI, ORE_9, ORE_11));
        assertThrows(ValidazioneException.class, () -> gestione.inserisciRicorrente("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "X", GIOVEDI, null, ORE_9, ORE_11));
    }
    
    @Test
    public void serieOltreUnAnnoERifiutata() {
        assertThrows(ValidazioneException.class, () -> gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "X", GIOVEDI, GIOVEDI.plusYears(1).plusDays(1), ORE_9, ORE_11));
        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
    }
    
    @Test
    public void cercaAuleDisponibiliEscludeLeAuleOccupate() throws Exception {
        lezioneP3RossiGiovedi9_11();

        assertEquals(Arrays.asList(magna), gestione.cercaAuleDisponibili(GIOVEDI, LocalTime.of(10, 0), ORE_13, null));
    }

    @Test
    public void unaPrenotazioneCheFinisceAllInizioDellaFasciaNonOccupaLAula() throws Exception {
        lezioneP3RossiGiovedi9_11();

        assertEquals(2, gestione.cercaAuleDisponibili(GIOVEDI, ORE_11, ORE_13, null).size());
    }

    @Test
    public void cercaAuleDisponibiliFiltraPerCapienzaMinima() throws Exception {
        assertEquals(Arrays.asList(magna), gestione.cercaAuleDisponibili(GIOVEDI, ORE_9, ORE_11, 100));
    }

    @Test
    public void cercaAuleDisponibiliValidaIParametri() {
        assertThrows(ValidazioneException.class, () -> gestione.cercaAuleDisponibili(null, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> gestione.cercaAuleDisponibili(GIOVEDI, ORE_11, ORE_9, null));
        assertThrows(ValidazioneException.class, () -> gestione.cercaAuleDisponibili(GIOVEDI, ORE_9, null, null));
        assertThrows(ValidazioneException.class, () -> gestione.cercaAuleDisponibili(GIOVEDI, ORE_9, ORE_11, 0));
    }

    @Test
    public void elencaFiltrateRestituisceLOrdineCronologico() throws Exception {
        Prenotazione tardi = gestione.inserisciSingola("MAGNA", "l.bianchi@unisa.it", TipoAttivita.ESAME, "Fisica",
                                                       GIOVEDI.plusDays(1), ORE_9, ORE_11);
        Prenotazione presto = lezioneP3RossiGiovedi9_11();

        assertEquals(Arrays.asList(presto, tardi), gestione.elencaFiltrate(null, null, null, null, null, null));
    }

    @Test
    public void elencaFiltratePerAulaEDocenteIgnorandoMaiuscole() throws Exception {
        Prenotazione p3Rossi = lezioneP3RossiGiovedi9_11();
        Prenotazione magnaBianchi = gestione.inserisciSingola("MAGNA", "l.bianchi@unisa.it", TipoAttivita.ESAME,
                                                              "Fisica", GIOVEDI, ORE_9, ORE_11);

        assertEquals(Arrays.asList(p3Rossi), gestione.elencaFiltrate("p3", null, null, null, null, null));
        assertEquals(Arrays.asList(magnaBianchi), gestione.elencaFiltrate(null, "L.BIANCHI@unisa.it", null, null, null,null));
        assertTrue(gestione.elencaFiltrate("P3", "l.bianchi@unisa.it", null, null, null, null).isEmpty());
    }

    @Test
    public void elencaFiltratePerDataEFasciaInteramenteCompresa() throws Exception {
        Prenotazione p = lezioneP3RossiGiovedi9_11();

        assertEquals(Arrays.asList(p), gestione.elencaFiltrate(null, null, GIOVEDI,GIOVEDI, LocalTime.of(8, 0), ORE_11));
        assertTrue(gestione.elencaFiltrate(null, null, GIOVEDI,GIOVEDI, LocalTime.of(10, 0), ORE_13).isEmpty());
        assertTrue(gestione.elencaFiltrate(null, null, GIOVEDI.plusDays(1),GIOVEDI.plusDays(1), null, null).isEmpty());
    }
    
    @Test
    public void elencaFiltratePerIntervalloDiDate() throws Exception {
        Prenotazione giovedi = lezioneP3RossiGiovedi9_11();
        Prenotazione lunedi = gestione.inserisciSingola("MAGNA", "l.bianchi@unisa.it", TipoAttivita.ESAME, "Fisica",
                                                        GIOVEDI.plusDays(4), ORE_9, ORE_11);

        assertEquals(Arrays.asList(giovedi, lunedi), gestione.elencaFiltrate(null, null, GIOVEDI, GIOVEDI.plusDays(4), null, null));
        assertEquals(Arrays.asList(lunedi), gestione.elencaFiltrate(null, null, GIOVEDI.plusDays(1), null, null, null));
        assertEquals(Arrays.asList(giovedi), gestione.elencaFiltrate(null, null, null, GIOVEDI.plusDays(3), null, null));
        assertEquals(Arrays.asList(giovedi), gestione.elencaFiltrate(null, null, GIOVEDI.minusDays(1), GIOVEDI.plusDays(1), ORE_9, ORE_11));
    }

    @Test
    public void intervalloDiDateInvertitoERifiutato() {
        assertThrows(ValidazioneException.class, () -> gestione.elencaFiltrate(null, null, GIOVEDI.plusDays(1), GIOVEDI, null, null));
    }

    @Test
    public void fasciaOrariaIncompletaOIncoerenteERifiutata() {
        assertThrows(ValidazioneException.class, () -> gestione.elencaFiltrate(null, null, GIOVEDI, GIOVEDI, ORE_9, null));
        assertThrows(ValidazioneException.class, () -> gestione.elencaFiltrate(null, null, GIOVEDI, GIOVEDI, null, ORE_9));
        assertThrows(ValidazioneException.class, () -> gestione.elencaFiltrate(null, null, GIOVEDI, GIOVEDI, ORE_11, ORE_9));
    }

    @Test
    public void cancellaSingolaRimuoveSoloQuellaPrenotazione() throws Exception {
        Prenotazione a = lezioneP3RossiGiovedi9_11();
        Prenotazione b = gestione.inserisciSingola("MAGNA", "l.bianchi@unisa.it", TipoAttivita.ESAME, "Fisica",
                                                   GIOVEDI, ORE_9, ORE_11);

        gestione.cancellaSingola(a.getId());

        assertEquals(Arrays.asList(b), archivio.getPrenotazioniInterne());
    }

    @Test
    public void cancellaSingolaInesistenteSollevaEccezione() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.cancellaSingola("nessuno"));
    }

    @Test
    public void cancellaSerieDaDataRimuoveLOccorrenzaELeSuccessive() throws Exception {
        List<Prenotazione> serie = gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi I", GIOVEDI, GIOVEDI.plusWeeks(3), ORE_9, ORE_11);

        int cancellate = gestione.cancellaSerieDaData(serie.get(0).getSerieId(), serie.get(2).getData());

        assertEquals(2, cancellate);
        assertEquals(serie.subList(0, 2), archivio.getPrenotazioniInterne());
    }

    @Test
    public void cancellaSerieSenzaOccorrenzeDaQuellaDataSollevaEccezione() throws Exception {
        List<Prenotazione> serie = gestione.inserisciRicorrente("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi I", GIOVEDI, GIOVEDI.plusWeeks(1), ORE_9, ORE_11);

        assertThrows(ElementoNonTrovatoException.class,
                     () -> gestione.cancellaSerieDaData(serie.get(0).getSerieId(), GIOVEDI.plusWeeks(2)));
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.cancellaSerieDaData("nessuna", GIOVEDI));
        assertEquals(2, archivio.getPrenotazioniInterne().size());
    }

    @Test
    public void salvataggioFallitoNonRegistraNulla() {
        repository.fallisciSalvataggio = true;

        assertThrows(PersistenzaException.class, () -> gestione.inserisciRicorrente("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi I", GIOVEDI, GIOVEDI.plusWeeks(3), ORE_9, ORE_11));
        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
    }
    
    @Test
    public void cancellaSingolaRimuoveAncheUnaPrenotazionePassata() throws Exception {
        // Prenotazione di una settimana prima di ADESSO: è già finita.
        Prenotazione passata = new Prenotazione("PASSATA", null, p3, rossi, TipoAttivita.LEZIONE, "Analisi I", ADESSO.toLocalDate().minusWeeks(1), ORE_9, ORE_11, null);
        
        repository.prenotazioni.add(passata);
        archivio.caricaDatiIniziali();
        assertFalse(passata.isAttivaOFutura(ADESSO));

        gestione.cancellaSingola("PASSATA");

        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
        assertTrue(repository.prenotazioni.isEmpty());
    }

    @Test
    public void cancellaSingolaRimuoveAncheUnaPrenotazioneInCorso() throws Exception {
        // ADESSO sono le 8:00: la prenotazione 7:00-10:00 dello stesso giorno è in corso.
        Prenotazione inCorso = new Prenotazione("IN_CORSO", null, p3, rossi, TipoAttivita.LEZIONE, "Analisi I", ADESSO.toLocalDate(), LocalTime.of(7, 0), LocalTime.of(10, 0), null);
        repository.prenotazioni.add(inCorso);
        archivio.caricaDatiIniziali();
        assertTrue(inCorso.isAttivaOFutura(ADESSO));

        gestione.cancellaSingola("IN_CORSO");

        assertTrue(archivio.getPrenotazioniInterne().isEmpty());
        assertTrue(repository.prenotazioni.isEmpty());
    }
}
