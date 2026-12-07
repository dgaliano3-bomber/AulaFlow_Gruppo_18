/**
 * @file ModelTest.java
 * @brief Suite di unit test JUnit 5 per le entità di dominio del package model.
 *
 * Verifica invarianti, validazione degli input, ordinamenti naturali (Comparable)
 * e logica di rilevamento delle sovrapposizioni orarie (FR1, FR5, FR7, FR9, FR15, UCV).
 * @author Gruppo 18 Damiano Calabrese
 * @date 2026-7-12
 * @version 1.0
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


/**
 * @brief Test unitari per ArchivioDati, Aula, Docente, Prenotazione e TipoAttivita.
 */
public class ModelTest {
    
    @Test
    @DisplayName("ArchivioDati: inizializzazione con collezioni vuote e non nulle")
    public void testArchivioDatiInizializzazione() {
        ArchivioDati archivio = new ArchivioDati();

        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getPrenotazioni());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }
    @Test
    @DisplayName("Aula (FR1): creazione valida, aggiornamento campi e controllo invarianti")
    public void testAulaCreazioneESetter() {
        Aula aula = new Aula("  A1  ", "Aula Magna", "Edificio E", "Terra", 150);

        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals("Terra", aula.getPiano());
        assertEquals(150, aula.getCapienza());

        aula.setNome("Aula Magna Centrale");
        aula.setEdificio("Edificio F");
        aula.setPiano("Primo");
        aula.setCapienza(200);

        assertEquals("Aula Magna Centrale", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals("Primo", aula.getPiano());
        assertEquals(200, aula.getCapienza());

        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));
        assertThrows(IllegalArgumentException.class, () -> aula.setNome("   "));
    }
    
    @Test
    @DisplayName("Aula (FR1): rifiuto parametri nulli, vuoti o capienza non positiva")
    public void testAulaValidazioneCostruttore() {
        assertThrows(IllegalArgumentException.class, () -> new Aula(null, "Aula 1", "E", "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Aula("   ", "Aula 1", "E", "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "", "E", "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula 1", null, "1", 30));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula 1", "E", " ", 30));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula 1", "E", "1", 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula 1", "E", "1", -10));
    }
    @Test
    @DisplayName("Aula (FR3): ordinamento lessicografico per codice e uguaglianza su chiave")
    public void testAulaOrdinamentoEEquals() {
        Aula a2 = new Aula("A2", "Seconda", "E", "1", 40);
        Aula a1 = new Aula("A1", "Prima", "E", "1", 50);
        Aula a1Duplicata = new Aula("A1", "Altro Nome", "F", "2", 80);

        List<Aula> lista = Arrays.asList(a2, a1);
        Collections.sort(lista);

        assertEquals(Arrays.asList(a1, a2), lista);
        assertEquals(a1, a1Duplicata);
        assertEquals(a1.hashCode(), a1Duplicata.hashCode());
        assertNotEquals(a1, a2);
    }
    @Test
    @DisplayName("Docente (FR5): normalizzazione e-mail in minuscolo e rifiuto e-mail senza '@'")
    public void testDocenteValidazioneENormalizzazione() {
        Docente docente = new Docente("  Mario.Rossi@UNISA.IT  ", "Mario", "Rossi");
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());

        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mariorossi.unisa.it", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente(null, "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("   ", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("m.rossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("m.rossi@unisa.it", "Mario", null));
    }
    @Test
    @DisplayName("Docente (FR7): ordinamento alfabetico per cognome e nome (Rossi Anna precede Rossi Mario)")
    public void testDocenteOrdinamentoEEquals() {
        Docente rossiMario = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "Rossi");
        Docente bianchiLuca = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        Docente rossiMarioMaiuscolo = new Docente("M.ROSSI@UNISA.IT", "Mario", "Rossi");

        List<Docente> docenti = Arrays.asList(rossiMario, rossiAnna, bianchiLuca);
        Collections.sort(docenti);

        assertEquals(Arrays.asList(bianchiLuca, rossiAnna, rossiMario), docenti);
        assertEquals(rossiMario, rossiMarioMaiuscolo);
        assertEquals(rossiMario.hashCode(), rossiMarioMaiuscolo.hashCode());
    }
    @Test
    @DisplayName("Prenotazione (FR9): rifiuto ora inizio successiva o uguale all'ora di fine")
    public void testPrenotazioneValidazioneCostruttore() {
        Aula aula = new Aula("A1", "Aula 1", "E", "1", 60);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2026, 12, 10);

        // Ora inizio successiva all'ora di fine
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P1", null, aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(11, 0), LocalTime.of(9, 0)));

        // Ora inizio uguale all'ora di fine
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P2", null, aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(10, 0), LocalTime.of(10, 0)));

        // Denominazione vuota o parametri obbligatori nulli
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P3", null, aula, docente, TipoAttivita.ESAME, "   ",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertThrows(IllegalArgumentException.class, () -> new Prenotazione(
                "P4", null, null, docente, TipoAttivita.ESAME, "Appello",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }
     @Test
    @DisplayName("Prenotazione: distinzione tra occorrenza singola e serie ricorrente")
    public void testPrenotazioneSingolaERicorrente() {
        Aula aula = new Aula("A1", "Aula 1", "E", "1", 60);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2026, 12, 10);

        Prenotazione singola = new Prenotazione(
                "P1", null, aula, docente, TipoAttivita.SEMINARIO, "Seminario AI",
                data, LocalTime.of(15, 0), LocalTime.of(17, 0));
        Prenotazione ricorrente = new Prenotazione(
                "P2", "SERIE-01", aula, docente, TipoAttivita.LEZIONE, "Algoritmi",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertFalse(singola.isRicorrente());
        assertNull(singola.getIdSerie());
        assertTrue(ricorrente.isRicorrente());
        assertEquals("SERIE-01", ricorrente.getIdSerie());
    }
    @Test
    @DisplayName("Prenotazione (UCV): verifica sovrapposizioni e non-sovrapposizione su fasce adiacenti")
    public void testPrenotazioneSovrapposizioni() {
        Aula aula = new Aula("A1", "Aula 1", "E", "1", 60);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2026, 12, 10);

        Prenotazione base = new Prenotazione(
                "P1", null, aula, docente, TipoAttivita.LEZIONE, "Basi di Dati",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        // Sovrapposizione parziale (10:00 - 12:00) -> true
        assertTrue(base.siSovrapponeA(data, LocalTime.of(10, 0), LocalTime.of(12, 0)));

        // Sovrapposizione contenuta (09:30 - 10:30) -> true
        assertTrue(base.siSovrapponeA(data, LocalTime.of(9, 30), LocalTime.of(10, 30)));

        // Fasce adiacenti agli estremi (11:00 - 13:00 e 07:00 - 09:00) -> false
        assertFalse(base.siSovrapponeA(data, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertFalse(base.siSovrapponeA(data, LocalTime.of(7, 0), LocalTime.of(9, 0)));

        // Giorno diverso con stessa fascia oraria -> false
        assertFalse(base.siSovrapponeA(data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Confronto tra due oggetti Prenotazione
        Prenotazione sovrapposta = new Prenotazione(
                "P2", null, aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(10, 30), LocalTime.of(12, 30));
        Prenotazione adiacente = new Prenotazione(
                "P3", null, aula, docente, TipoAttivita.ESAME, "Esame 2",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertTrue(base.siSovrapponeCon(sovrapposta));
        assertFalse(base.siSovrapponeCon(adiacente));
    }
    @Test
    @DisplayName("Prenotazione (FR15): ordinamento cronologico crescente per data e ora")
    public void testPrenotazioneOrdinamentoCronologico() {
        Aula aula = new Aula("A1", "Aula 1", "E", "1", 60);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        Prenotazione giornoDopo = new Prenotazione(
                "P3", null, aula, docente, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 11), LocalTime.of(8, 0), LocalTime.of(10, 0));
        Prenotazione pomeriggio = new Prenotazione(
                "P2", null, aula, docente, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 10), LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione mattina = new Prenotazione(
                "P1", null, aula, docente, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Prenotazione> lista = Arrays.asList(giornoDopo, pomeriggio, mattina);
        Collections.sort(lista);

        assertEquals(Arrays.asList(mattina, pomeriggio, giornoDopo), lista);
    }
    @Test
    @DisplayName("TipoAttivita: presenza di tutte le categorie previste dal dominio")
    public void testTipoAttivitaEnum() {
        assertEquals(4, TipoAttivita.values().length);
        assertNotNull(TipoAttivita.valueOf("LEZIONE"));
        assertNotNull(TipoAttivita.valueOf("ESAME"));
        assertNotNull(TipoAttivita.valueOf("SEMINARIO"));
        assertNotNull(TipoAttivita.valueOf("ALTRO"));
    }
    }
