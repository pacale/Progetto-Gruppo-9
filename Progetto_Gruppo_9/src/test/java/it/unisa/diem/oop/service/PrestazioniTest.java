package it.unisa.diem.oop.service;

import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.model.TipoAttivita;
import it.unisa.diem.oop.persistence.FileArchivioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di prestazione per i requisiti RNFP01 e RNFP02.
 *
 * L'archivio contiene 1.000 prenotazioni, cioè la dimensione massima indicata dai requisiti.
 * Ogni operazione di ricerca, filtraggio o elenco deve terminare entro 1 secondo.
 * Le prenotazioni sono costruite in modo da non sovrapporsi: 20 al giorno per 50 giorni,
 * una per aula, e nello stesso giorno ogni prenotazione ha un docente diverso.
 */
public class PrestazioniTest {

    /** Limite fissato da RNFP01 e RNFP02. */
    private static final Duration LIMITE = Duration.ofSeconds(1);

    private static final int NUMERO_AULE = 20;
    private static final int NUMERO_DOCENTI = 50;
    private static final int NUMERO_PRENOTAZIONI = 1000;

    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 1, 8, 0);
    private static final LocalDate PRIMO_GIORNO = LocalDate.of(2026, 12, 2);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);

    private RepositoryInMemoria repository;
    private ArchivioService archivio;
    private GestioneAule gestioneAule;
    private GestioneDocenti gestioneDocenti;
    private GestionePrenotazioni gestionePrenotazioni;

    @BeforeEach
    public void setUp() throws Exception {
        repository = new RepositoryInMemoria();
        for (int i = 0; i < NUMERO_AULE; i++)
            repository.aule.add(new Aula("A" + i, "Aula " + i, "Edificio " + (i % 4), i % 3, 30 + 10 * i));
        for (int i = 0; i < NUMERO_DOCENTI; i++)
            repository.docenti.add(new Docente("docente" + i + "@unisa.it", "Nome" + i, "Cognome" + i));
        repository.prenotazioni.addAll(creaPrenotazioni());

        archivio = new ArchivioService(repository, RepositoryInMemoria.orologioAlle(ADESSO));
        archivio.caricaDatiIniziali();
        gestioneAule = new GestioneAule(archivio);
        gestioneDocenti = new GestioneDocenti(archivio);
        gestionePrenotazioni = new GestionePrenotazioni(archivio);
    }

    /**
     * @brief Crea 1.000 prenotazioni senza sovrapposizioni.
     *
     * La prenotazione i si svolge il giorno i / 20, nell'aula i % 20, con il docente i % 50.
     * Nello stesso giorno ci sono 20 indici consecutivi, quindi 20 docenti diversi.
     */
    private List<Prenotazione> creaPrenotazioni() throws Exception {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        for (int i = 0; i < NUMERO_PRENOTAZIONI; i++) {
            Aula aula = repository.aule.get(i % NUMERO_AULE);
            Docente docente = repository.docenti.get(i % NUMERO_DOCENTI);
            LocalDate data = PRIMO_GIORNO.plusDays(i / NUMERO_AULE);
            prenotazioni.add(new Prenotazione("P" + i, null, aula, docente, TipoAttivita.LEZIONE,
                    "Corso " + i, data, ORE_9, ORE_11, null));
        }
        return prenotazioni;
    }

    // ===================== RNFP01: tempi di risposta delle ricerche =====================

    @Test
    public void ricercaAuleDisponibiliEntroUnSecondo() {
        List<Aula> libere = assertTimeout(LIMITE,
                () -> gestionePrenotazioni.cercaAuleDisponibili(PRIMO_GIORNO, ORE_9, ORE_11, null));

        // In quel giorno e in quella fascia tutte le 20 aule sono occupate.
        assertTrue(libere.isEmpty());
    }

    @Test
    public void filtroPrenotazioniPerAulaDocenteDateEFasciaEntroUnSecondo() {
        List<Prenotazione> filtrate = assertTimeout(LIMITE,
                () -> gestionePrenotazioni.elencaFiltrate("A0", "docente0@unisa.it",
                        PRIMO_GIORNO, PRIMO_GIORNO.plusDays(49), ORE_9, ORE_11));

        // Aula A0 e docente0 coincidono quando i è multiplo di 100: 10 prenotazioni.
        assertEquals(10, filtrate.size());
    }

    @Test
    public void ricercaAuleEntroUnSecondo() {
        List<Aula> trovate = assertTimeout(LIMITE, () -> gestioneAule.cerca("aula 1", null, 100));

        assertFalse(trovate.isEmpty());
    }

    @Test
    public void ricercaDocentiEntroUnSecondo() {
        List<Docente> trovati = assertTimeout(LIMITE, () -> gestioneDocenti.cerca("cognome4", null));

        assertFalse(trovati.isEmpty());
    }

    // ===================== RNFP02: reattività degli elenchi =====================

    @Test
    public void elencoCompletoPrenotazioniOrdinatoEntroUnSecondo() {
        List<Prenotazione> tutte = assertTimeout(LIMITE,
                () -> gestionePrenotazioni.elencaFiltrate(null, null, null, null, null, null));

        assertEquals(NUMERO_PRENOTAZIONI, tutte.size());
        for (int i = 1; i < tutte.size(); i++)
            assertTrue(tutte.get(i - 1).compareTo(tutte.get(i)) <= 0, "Elenco non in ordine cronologico");
    }

    @Test
    public void elencoAuleEDocentiOrdinatiEntroUnSecondo() {
        assertTimeout(LIMITE, () -> {
            assertEquals(NUMERO_AULE, gestioneAule.elencaTutte().size());
            assertEquals(NUMERO_DOCENTI, gestioneDocenti.elencaOrdinati().size());
        });
    }

    @Test
    public void salvataggioECaricamentoDaFileEntroUnSecondo(@TempDir Path cartella) throws Exception {
        FileArchivioRepository file = new FileArchivioRepository(cartella.resolve("archivio.dat"));

        assertTimeout(LIMITE, () -> {
            file.salvaTutto(repository.aule, repository.docenti, repository.prenotazioni);
            assertEquals(NUMERO_PRENOTAZIONI, file.caricaPrenotazioni().size());
        });
    }
}
