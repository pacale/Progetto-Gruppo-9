package it.unisa.diem.oop.service;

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
import it.unisa.diem.oop.service.GestioneAule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari di GestioneAule (UC01–UC05).
 */
public class GestioneAuleTest {

    /// Giovedì 3 dicembre 2026, ore 12:00: tutto ciò che finisce prima è passato.
    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 3, 12, 0);
    private static final LocalDate IERI = LocalDate.of(2026, 12, 2);
    private static final LocalDate DOMANI = LocalDate.of(2026, 12, 4);

    private RepositoryInMemoria repository;
    private ArchivioService archivio;
    private GestioneAule gestione;
    private Aula p3;
    private Aula magna;
    private Docente rossi;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        p3 = new Aula("P3", "Aula P3", "Edificio E", 0, 40);
        magna = new Aula("MAGNA", "Aula Magna", "Edificio A", 1, 300);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        repository.aule.addAll(Arrays.asList(p3, magna));
        repository.docenti.add(rossi);
        archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(ADESSO));
        archivio.caricaDatiIniziali();
        gestione = new GestioneAule(archivio);
    }

    private Prenotazione prenotazione(String id, Aula aula, LocalDate data) throws ValidazioneException {
        return new Prenotazione(id, null, aula, rossi, TipoAttivita.LEZIONE, "Analisi I",
                                data, LocalTime.of(9, 0), LocalTime.of(11, 0), null);
    }

    /// Ricarica l'archivio dopo aver aggiunto prenotazioni direttamente al repository.
    private void conPrenotazioni(Prenotazione... prenotazioni) throws PersistenzaException {
        repository.prenotazioni.addAll(Arrays.asList(prenotazioni));
        archivio.caricaDatiIniziali();
    }


    @Test
    public void inserisciAggiungeLAulaESalva() throws Exception {
        Aula nuova = new Aula("P4", "Aula P4", "Edificio E", 0, 50);

        gestione.inserisci(nuova);

        assertTrue(gestione.elencaTutte().contains(nuova));
        assertTrue(repository.aule.contains(nuova));
    }

    @Test
    public void inserisciRifiutaCodiceGiaPresenteIgnorandoMaiuscole() throws Exception {
        Aula duplicata = new Aula("p3", "Altra", "Edificio B", 2, 10);

        assertThrows(DuplicatoException.class, () -> gestione.inserisci(duplicata));
        assertEquals(0, repository.salvataggi);
    }

    @Test
    public void inserisciRifiutaCodicePresenteNelloStoricoDiUnAulaCancellata() throws Exception {
        Aula vecchia = new Aula("P9", "Aula P9", "Edificio C", 0, 30);
        conPrenotazioni(prenotazione("1", vecchia, IERI));   // P9 non è tra le aule in archivio

        assertThrows(DuplicatoException.class, () -> gestione.inserisci(new Aula("p9", "Nuova", "X", 0, 10)));
    }

    @Test
    public void salvataggioFallitoLasciaLArchivioInvariato() throws Exception {
        repository.fallisciSalvataggio = true;

        assertThrows(PersistenzaException.class, () -> gestione.inserisci(new Aula("P4", "Aula P4", "E", 0, 50)));
        assertEquals(2, gestione.elencaTutte().size());
    }

    @Test
    public void elencaTutteOrdinaPerNome() throws Exception {
        Aula laboratorio = new Aula("LAB1", "aula Informatica", "Edificio F", 1, 25);
        gestione.inserisci(laboratorio);

        assertEquals(Arrays.asList(laboratorio, magna, p3), gestione.elencaTutte());
    }

    @Test
    public void modificaSostituisceLAulaInTutteLePrenotazioniAnchePassate() throws Exception {
    conPrenotazioni(prenotazione("1", p3, IERI), prenotazione("2", p3, DOMANI), prenotazione("3", magna, DOMANI));
    Aula p3Rinominata = new Aula("P3B", "Aula P3 rinnovata", "Edificio E", 0, 45);

    gestione.modifica("p3", p3Rinominata);

    assertFalse(archivio.getAuleInterne().containsKey("P3"));
    assertSame(p3Rinominata, archivio.getAuleInterne().get("P3B"));

    int conteggioAggiornate = 0;
    for (Prenotazione p : archivio.getPrenotazioniInterne()) {
        assertNotEquals("P3", p.getAula().getCodice());
        if (p.getAula() == p3Rinominata) {
            conteggioAggiornate++;
        }
    }
    assertEquals(2, conteggioAggiornate);
    assertSame(magna, archivio.getPrenotazioniInterne().get(2).getAula());
    }

    @Test
    public void modificaConStessoCodiceEConsentita() throws Exception {
        gestione.modifica("P3", new Aula("P3", "Nuovo nome", "Edificio E", 0, 80));

        assertEquals("Nuovo nome", archivio.getAuleInterne().get("P3").getNome());
        assertEquals(2, gestione.elencaTutte().size());
    }

    @Test
    public void modificaRifiutaUnCodiceGiaUsatoDaUnAltraAula() throws Exception {
        assertThrows(DuplicatoException.class,
                     () -> gestione.modifica("P3", new Aula("magna", "X", "Y", 0, 10)));
        assertSame(p3, archivio.getAuleInterne().get("P3"));
    }

    @Test
    public void modificaDiAulaInesistenteSollevaEccezione() {
        assertThrows(ElementoNonTrovatoException.class,
                     () -> gestione.modifica("ZZ", new Aula("ZZ", "X", "Y", 0, 10)));
    }


    @Test
    public void cancellaBloccataSeCiSonoPrenotazioniFuture() throws Exception {
        conPrenotazioni(prenotazione("1", p3, DOMANI));

        assertTrue(gestione.hasPrenotazioniAttive("p3"));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestione.cancella("P3"));
        assertTrue(archivio.getAuleInterne().containsKey("P3"));
    }

    @Test
    public void cancellaBloccataSeCeUnaPrenotazioneInCorso() throws Exception {
        Prenotazione inCorso = new Prenotazione("1", null, p3, rossi, TipoAttivita.ESAME, "Esame",
                ADESSO.toLocalDate(), LocalTime.of(11, 0), LocalTime.of(13, 0), null);
        conPrenotazioni(inCorso);

        assertThrows(OperazioneNonConsentitaException.class, () -> gestione.cancella("P3"));
    }

    @Test
    public void cancellaConservaLePrenotazioniPassateComeStorico() throws Exception {
        Prenotazione passata = prenotazione("1", p3, IERI);
        conPrenotazioni(passata);

        assertFalse(gestione.hasPrenotazioniAttive("P3"));
        gestione.cancella("p3");

        assertFalse(archivio.getAuleInterne().containsKey("P3"));
        assertEquals(1, archivio.getPrenotazioniInterne().size());
        assertSame(p3, archivio.getPrenotazioniInterne().get(0).getAula());
    }

    @Test
    public void cancellaAulaInesistenteSollevaEccezione() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestione.cancella("ZZ"));
    }


    @Test
    public void elencaTutteRestituisceUnaCopia() {
        List<Aula> elenco = gestione.elencaTutte();
        elenco.clear();

        assertEquals(2, gestione.elencaTutte().size());
    }

    @Test
    public void cercaSenzaFiltriRestituisceTutte() throws ValidazioneException {
        assertEquals(2, gestione.cerca(null, "  ", null).size());
    }

    @Test
    public void cercaPerSottostringaDelNomeIgnorandoMaiuscole() throws ValidazioneException {
        assertEquals(Arrays.asList(magna), gestione.cerca("MAG", null, null));
    }

    @Test
    public void cercaPerSottostringaDelCodice() throws ValidazioneException {
        assertEquals(Arrays.asList(p3), gestione.cerca(null, "p", null));
    }

    @Test
    public void cercaPerCapienzaMinimaInclusiva() throws ValidazioneException {
        assertEquals(Arrays.asList(magna), gestione.cerca(null, null, 41));
        assertEquals(2, gestione.cerca(null, null, 40).size());
    }

    @Test
    public void cercaCombinaIFiltriInAnd() throws ValidazioneException {
        assertTrue(gestione.cerca("magna", null, 400).isEmpty());
    }

    @Test
    public void cercaRifiutaCapienzaNonPositiva() {
        assertThrows(ValidazioneException.class, () -> gestione.cerca(null, null, 0));
    }
}
