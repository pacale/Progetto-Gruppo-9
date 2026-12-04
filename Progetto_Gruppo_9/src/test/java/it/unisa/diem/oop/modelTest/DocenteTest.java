package it.unisa.diem.oop.modelTest;

import it.unisa.diem.oop.model.Docente;
import it.unisa.diem.oop.exception.ValidazioneException;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari della classe Docente.
 */
public class DocenteTest {

    @Test
    public void costruttoreMemorizzaICampiENormalizzaLEmailInMinuscolo() throws ValidazioneException {
        Docente d = new Docente("  M.Rossi@UNISA.it ", "Mario", "Rossi");

        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }

    @Test
    public void nomeOCognomeVuotiNonValidi() {
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it", null, "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it", " ", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it", "Nicola", null));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it", "Nicola", ""));
    }

    @Test
    public void emailNonUnisaONonFormataNonValida() {
        assertThrows(ValidazioneException.class, () -> new Docente(null, "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("", "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@gmail.com", "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it.com", "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("@unisa.it", "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n.capuano@unisa.it", "Nicola", "Capuano"));
        assertThrows(ValidazioneException.class, () -> new Docente("n. capuanounisa.it", "Nicola", "Capuano"));
    }

    @Test
    public void docentiConStessaEmailIgnorandoMaiuscoleSonoUguali() throws ValidazioneException {
        Docente a = new Docente("n.capuano@unisa.it", "Nicola", "Capuano");
        Docente b = new Docente("N.CAPUANO@unisa.it", "Nicola", "Capuano");

        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void docentiConEmailDiversaNonSonoUguali() throws ValidazioneException {
        assertNotEquals(new Docente("n.capuano@unisa.it", "Nicola", "Capuano"), new Docente("l.rossi@unisa.it", "Nicola", "Capuano"));
    }

    @Test
    public void equalsGestisceNullEOggettiDiAltraClasse() throws ValidazioneException {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        assertEquals(d, d);
        assertNotEquals(d, null);
        assertNotEquals(d, "m.rossi@unisa.it");
    }

    @Test
    public void compareToOrdinaPerCognomePoiPerNome() throws ValidazioneException {
        Docente bianchi = new Docente("a@unisa.it", "Zeno", "Bianchi");
        Docente rossiLuca = new Docente("b@unisa.it", "Luca", "Rossi");
        Docente rossiMario = new Docente("c@unisa.it", "Mario", "Rossi");

        assertTrue(bianchi.compareTo(rossiLuca) < 0);
        assertTrue(rossiLuca.compareTo(rossiMario) < 0);
        assertTrue(rossiMario.compareTo(bianchi) > 0);
    }

    @Test
    public void compareToIgnoraMaiuscoleNelCognome() throws ValidazioneException {
        Docente deLuca = new Docente("a@unisa.it", "Anna", "de Luca");
        Docente esposito = new Docente("b@unisa.it", "Anna", "Esposito");

        assertTrue(deLuca.compareTo(esposito) < 0);
    }

    @Test
    public void compareToZeroSoloSeAncheLEmailCoincide() throws ValidazioneException {
        Docente a = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente omonimo = new Docente("m.rossi2@unisa.it", "Mario", "Rossi");

        assertNotEquals(0, a.compareTo(omonimo));
        assertEquals(0, a.compareTo(new Docente("M.Rossi@unisa.it", "Mario", "Rossi")));
    }

    @Test
    public void toStringContieneCognomeNomeEdEmail() throws ValidazioneException {
        String s = new Docente("m.rossi@unisa.it", "Mario", "Rossi").toString();

        assertTrue(s.contains("Rossi"));
        assertTrue(s.contains("Mario"));
        assertTrue(s.contains("m.rossi@unisa.it"));
    }
}
