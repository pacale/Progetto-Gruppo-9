package it.unisa.diem.oop.service;

import it.unisa.diem.oop.exception.PersistenzaException;
import it.unisa.diem.oop.model.Aula;
import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.model.Prenotazione;
import it.unisa.diem.oop.persistence.ArchivioRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Repository fittizio in memoria per i test dei servizi e dei controller.
 *
 * Gli elenchi pubblici rappresentano il "file": vanno popolati prima di
 * ArchivioService::caricaDatiIniziali e vengono sostituiti da ogni salvataggio.
 * Con fallisciSalvataggio = true simula un errore di scrittura su disco.
 */
public class RepositoryInMemoria implements ArchivioRepository {

    public List<Aula> aule = new ArrayList<>();
    public List<Docente> docenti = new ArrayList<>();
    public List<Prenotazione> prenotazioni = new ArrayList<>();
    public boolean fallisciSalvataggio = false;
    public int salvataggi = 0;

    @Override
    public List<Aula> caricaAule() {
        return new ArrayList<>(aule);
    }

    @Override
    public List<Docente> caricaDocenti() {
        return new ArrayList<>(docenti);
    }

    @Override
    public List<Prenotazione> caricaPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    @Override
    public void salvaTutto(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni)
            throws PersistenzaException {
        if (fallisciSalvataggio) throw new PersistenzaException("Errore di scrittura simulato.");
        salvataggi++;
        this.aule = new ArrayList<>(aule);
        this.docenti = new ArrayList<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }

    /**
     * @brief Orologio fermo all'istante indicato, per rendere deterministici i test su passato/futuro.
     */
    public static Clock orologioAlle(LocalDateTime istante) {
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(istante.atZone(zona).toInstant(), zona);
    }
}
