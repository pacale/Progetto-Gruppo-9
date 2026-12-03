package it.unisa.diem.oop.modelTest;

import it.unisa.diem.oop.exception.ValidazioneException;
import it.unisa.diem.oop.model.Aula;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari della classe Aula.
 */
public class AulaTest {

    @Test
    public void costruttoreMemorizzaICampiENormalizzaIlCodiceInMaiuscolo() throws ValidazioneException {
        Aula a = new Aula("  p3 ", "Aula Magna", "E", -1, 120);

        assertEquals("P3", a.getCodice());
        assertEquals("Aula Magna", a.getNome());
        assertEquals("E", a.getEdificio());
        assertEquals(-1, a.getPiano());
        assertEquals(120, a.getCapienza());
    }

    @Test
    public void codiceNulloOVuotoNonValido() {
        assertThrows(ValidazioneException.class, () -> new Aula(null, "Aula", "E", 0, 10));
        assertThrows(ValidazioneException.class, () -> new Aula("   ", "Aula", "E", 0, 10));
    }

    @Test
    public void nomeNulloOVuotoNonValido() {
        assertThrows(ValidazioneException.class, () -> new Aula("P3", null, "E", 0, 10));
        assertThrows(ValidazioneException.class, () -> new Aula("P3", " ", "E", 0, 10));
    }

    @Test
    public void edificioNulloOVuotoNonValido() {
        assertThrows(ValidazioneException.class, () -> new Aula("P3", "Aula", null, 0, 10));
        assertThrows(ValidazioneException.class, () -> new Aula("P3", "Aula", "", 0, 10));
    }

    @Test
    public void capienzaNonPositivaNonValida() {
        assertThrows(ValidazioneException.class, () -> new Aula("P3", "Aula", "E", 0, 0));
        assertThrows(ValidazioneException.class, () -> new Aula("P3", "Aula", "E", 0, -5));
    }

    @Test
    public void aulaConStessoCodiceIgnorandoMaiuscoleSonoUguali() throws ValidazioneException {
        Aula a = new Aula("p3", "Aula A", "E", 0, 10);
        Aula b = new Aula("P3 ", "Altro nome", "F", 2, 99);

        assertEquals(a, b);
        assertEquals(b, a);   
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void aulaConCodiceDiversoNonSonoUguali() throws ValidazioneException {
        assertNotEquals(new Aula("P3", "Aula", "E", 0, 10), new Aula("P4", "Aula", "E", 0, 10));
    }

    @Test
    public void equalsGestisceNullEOggettiDiAltraClasse() throws ValidazioneException {
        Aula a = new Aula("P3", "Aula", "E", 0, 10);

        assertEquals(a, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "P3");
    }

    @Test
    public void toStringContieneCodiceENome() throws ValidazioneException {
        String s = new Aula("p3", "Aula Magna", "E", 0, 10).toString();

        assertTrue(s.contains("P3"));
        assertTrue(s.contains("Aula Magna"));
    }
}
