
package it.unisa.diem.oop.model;

import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {
    
    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 3);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_13 = LocalTime.of(13, 0);
    
    private Aula aulaP3;
    private Aula aulaP4;
    private Docente rossi;
    private Docente bianchi;
    private Prenotazione lezione;

    @BeforeEach
    public void setUp() throws ValidazioneException {
        aulaP3 = new Aula("P3", "Aula P3", "E", 0, 100);
        aulaP4 = new Aula("P4", "Aula P4", "E", 0, 100);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        lezione = singola("1", aulaP3, rossi, GIORNO, ORE_9, ORE_11);
    }
    
     private static Prenotazione singola(String id, Aula aula, Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) throws ValidazioneException {
        
         return new Prenotazione(id, null, aula, docente, TipoAttivita.LEZIONE, "Analisi I", data, inizio, fine, null);
    }
     
    @Test
    public void ultimaOccorrenzaPuoCoincidereConLaDataDiTermine() {
        assertDoesNotThrow(() -> new Prenotazione("2", "S1", aulaP3, rossi, TipoAttivita.LEZIONE, "Analisi I", GIORNO, ORE_9, ORE_11, GIORNO));
    }

    @Test
    public void campiObbligatoriNulliOVuotiNonValidi() {
        assertThrows(ValidazioneException.class, () -> new Prenotazione(null, null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione(" ", null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, null, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, null, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, null, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, TipoAttivita.LEZIONE, "  ", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", null, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, null, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, null, null));
    }

    @Test
    public void oraFineNonSuccessivaAllInizioNonValida() {
        assertThrows(ValidazioneException.class, () -> singola("1", aulaP3, rossi, GIORNO, ORE_11, ORE_9));
        assertThrows(ValidazioneException.class, () -> singola("1", aulaP3, rossi, GIORNO, ORE_9, ORE_9));
    }

    @Test
    public void serieIdEDataTermineDevonoEssereEntrambiPresentiOAssenti() {
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", "S1", aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, null));
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", null, aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, GIORNO.plusWeeks(1)));
    }

    @Test
    public void occorrenzaSuccessivaAllaDataDiTermineNonValida() {
        assertThrows(ValidazioneException.class, () -> new Prenotazione("1", "S1", aulaP3, rossi, TipoAttivita.LEZIONE, "X", GIORNO, ORE_9, ORE_11, GIORNO.minusDays(1)));
    }

    //istanti

    @Test
    public void getFineDateTimeCombinaDataEOraFine() {
        assertEquals(LocalDateTime.of(GIORNO, ORE_11), lezione.getFineDateTime());
    }

    @Test
    public void isAttivaOFuturaConfrontaLaFineConIlRiferimento() {
        assertTrue(lezione.isAttivaOFutura(LocalDateTime.of(GIORNO, ORE_9)));                // futura
        assertTrue(lezione.isAttivaOFutura(LocalDateTime.of(GIORNO, LocalTime.of(10, 59)))); // in corso
        assertFalse(lezione.isAttivaOFutura(LocalDateTime.of(GIORNO, ORE_11)));              // fine == riferimento -> passata
        assertFalse(lezione.isAttivaOFutura(LocalDateTime.of(GIORNO, ORE_13)));              // passata
    }

    //sovrapposizione e conflitti

    @Test
    public void siSovrapponeAIntervalloConParteInComune() {
        assertTrue(lezione.siSovrapponeA(GIORNO, LocalTime.of(10, 0), ORE_13));
        assertTrue(lezione.siSovrapponeA(GIORNO, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertTrue(lezione.siSovrapponeA(GIORNO, LocalTime.of(9, 30), LocalTime.of(10, 30))); // contenuto
        assertTrue(lezione.siSovrapponeA(GIORNO, LocalTime.of(8, 0), ORE_13));                // contenente
    }

    @Test
    public void intervalliAdiacentiNonSiSovrappongono() {
        assertFalse(lezione.siSovrapponeA(GIORNO, ORE_11, ORE_13));
        assertFalse(lezione.siSovrapponeA(GIORNO, LocalTime.of(7, 0), ORE_9));
    }

    @Test
    public void stessoOrarioInGiornoDiversoNonSiSovrappone() {
        assertFalse(lezione.siSovrapponeA(GIORNO.plusDays(1), ORE_9, ORE_11));
    }

    @Test
    public void confliggeConStessaAulaInOrarioSovrapposto() throws ValidazioneException {
        Prenotazione altra = singola("2", aulaP3, bianchi, GIORNO, LocalTime.of(10, 0), ORE_13);

        assertTrue(lezione.confliggeCon(altra));
        assertTrue(altra.confliggeCon(lezione));
    }

    @Test
    public void confliggeConStessoDocenteInOrarioSovrapposto() throws ValidazioneException {
        assertTrue(lezione.confliggeCon(singola("2", aulaP4, rossi, GIORNO, LocalTime.of(10, 0), ORE_13)));
    }

    @Test
    public void nessunConflittoSeAulaEDocenteSonoDiversi() throws ValidazioneException {
        assertFalse(lezione.confliggeCon(singola("2", aulaP4, bianchi, GIORNO, ORE_9, ORE_11)));
    }

    @Test
    public void nessunConflittoSeGliIntervalliSonoAdiacenti() throws ValidazioneException {
        assertFalse(lezione.confliggeCon(singola("2", aulaP3, rossi, GIORNO, ORE_11, ORE_13)));
    }

    @Test
    public void conflittoRilevatoAncheConAulaEquivalenteMaIstanzaDiversa() throws ValidazioneException {
        Aula p3Minuscolo = new Aula("p3", "Altro nome", "F", 1, 10);

        assertTrue(lezione.confliggeCon(singola("2", p3Minuscolo, bianchi, GIORNO, ORE_9, ORE_11)));
    }

    //filtro 

    @Test
    public void senzaFiltriLaPrenotazioneECompresa() {
        assertTrue(lezione.eCompresaIn(null, null, null,null));
    }

    @Test
    public void filtroPerData() {
        assertTrue(lezione.eCompresaIn(GIORNO,GIORNO, null, null));
        assertFalse(lezione.eCompresaIn(GIORNO.plusDays(1),GIORNO.plusDays(1), null, null));
    }

    @Test
    public void filtroPerFasciaRichiedeIntervalloInteramenteContenuto() {
        assertTrue(lezione.eCompresaIn(GIORNO,GIORNO, ORE_9, ORE_11));                     // estremi coincidenti
        assertTrue(lezione.eCompresaIn(GIORNO,GIORNO, LocalTime.of(8, 0), ORE_13));
        assertFalse(lezione.eCompresaIn(GIORNO,GIORNO, LocalTime.of(10, 0), ORE_13));      // solo sovrapposta
        assertFalse(lezione.eCompresaIn(GIORNO,GIORNO, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertFalse(lezione.eCompresaIn(GIORNO.plusDays(1),GIORNO.plusDays(1), ORE_9, ORE_11));        // fascia ok ma data no
    }
    
    @Test
    public void filtroPerIntervalloDiDateConEstremiInclusi() {
        assertTrue(lezione.eCompresaIn(GIORNO.minusDays(2), GIORNO.plusDays(2), null, null));
        assertTrue(lezione.eCompresaIn(GIORNO, GIORNO.plusDays(2), null, null));            // primo giorno incluso
        assertTrue(lezione.eCompresaIn(GIORNO.minusDays(2), GIORNO, null, null));           // ultimo giorno incluso
        assertFalse(lezione.eCompresaIn(GIORNO.plusDays(1), GIORNO.plusDays(5), null, null));
        assertFalse(lezione.eCompresaIn(GIORNO.minusDays(5), GIORNO.minusDays(1), null, null));
    }

    @Test
    public void filtroPerIntervalloConUnSoloEstremo() {
        assertTrue(lezione.eCompresaIn(GIORNO, null, null, null));                // dal giorno in poi
        assertFalse(lezione.eCompresaIn(GIORNO.plusDays(1), null, null, null));
        assertTrue(lezione.eCompresaIn(null, GIORNO, null, null));                // fino al giorno
        assertFalse(lezione.eCompresaIn(null, GIORNO.minusDays(1), null, null));
    }

    @Test
    public void filtroPerIntervalloEFasciaOraria() {
        assertTrue(lezione.eCompresaIn(GIORNO.minusDays(1), GIORNO.plusDays(1), LocalTime.of(8, 0), ORE_13));
        assertFalse(lezione.eCompresaIn(GIORNO.minusDays(1), GIORNO.plusDays(1), LocalTime.of(10, 0), ORE_13));
    }

    //ordinamento

    @Test
    public void compareToOrdinaPerDataPoiOraInizioPoiId() throws ValidazioneException {
        Prenotazione giornoDopo = singola("0", aulaP4, bianchi, GIORNO.plusDays(1), LocalTime.of(8, 0), ORE_9);
        Prenotazione stessoGiornoPiuTardi = singola("0", aulaP4, bianchi, GIORNO, ORE_11, ORE_13);
        Prenotazione stessoOrarioIdMaggiore = singola("2", aulaP4, bianchi, GIORNO, ORE_9, ORE_11);

        assertTrue(lezione.compareTo(giornoDopo) < 0);
        assertTrue(lezione.compareTo(stessoGiornoPiuTardi) < 0);
        assertTrue(lezione.compareTo(stessoOrarioIdMaggiore) < 0);
        assertTrue(stessoOrarioIdMaggiore.compareTo(lezione) > 0);
        assertEquals(0, lezione.compareTo(lezione));
    }

    //copie con aula/docente sostituiti 

    @Test
    public void conAulaRestituisceCopiaConAulaSostituita() throws ValidazioneException {
        Prenotazione copia = lezione.conAula(aulaP4);

        assertNotSame(lezione, copia);
        assertSame(aulaP4, copia.getAula());
        assertSame(aulaP3, lezione.getAula());   // originale immutato
        assertEquals(lezione.getId(), copia.getId());
        assertSame(lezione.getDocente(), copia.getDocente());
        assertEquals(lezione.getData(), copia.getData());
        assertEquals(lezione.getOraInizio(), copia.getOraInizio());
        assertEquals(lezione.getOraFine(), copia.getOraFine());
    }

    @Test
    public void conAulaMantieneIDatiDellaSerie() throws ValidazioneException {
        LocalDate termine = GIORNO.plusWeeks(2);
        Prenotazione occorrenza = new Prenotazione("2", "S1", aulaP3, rossi, TipoAttivita.ESAME, "X", GIORNO, ORE_9, ORE_11, termine);
        Prenotazione copia = occorrenza.conAula(aulaP4);

        assertEquals("S1", copia.getSerieId());
        assertEquals(termine, copia.getDataTermineSerie());
        assertEquals(TipoAttivita.ESAME, copia.getTipoAttivita());
    }

    @Test
    public void conDocenteRestituisceCopiaConDocenteSostituito() throws ValidazioneException {
        Prenotazione copia = lezione.conDocente(bianchi);

        assertSame(bianchi, copia.getDocente());
        assertSame(rossi, lezione.getDocente());
        assertSame(lezione.getAula(), copia.getAula());
        assertEquals(lezione.getId(), copia.getId());
    }

    @Test
    public void conAulaOConDocenteNulliNonValidi() {
        assertThrows(ValidazioneException.class, () -> lezione.conAula(null));
        assertThrows(ValidazioneException.class, () -> lezione.conDocente(null));
    }
}
