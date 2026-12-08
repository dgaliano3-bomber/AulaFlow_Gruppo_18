package com.mycompany.aulaflow_gruppo_18.service;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AulaDocenteServiceTest {

    private ArchivioDati archivio;
    private AulaDocenteService service;

    @BeforeEach
    public void setUp() {
        archivio = new ArchivioDati();
        service = new AulaDocenteService(archivio);
    }

    @Test
    @DisplayName("Costruttore: rifiuto di archivio dati nullo")
    public void testCostruttoreArchivioNullo() {
        assertThrows(IllegalArgumentException.class, () -> new AulaDocenteService(null));
    }

    @Test
    @DisplayName("FR1: inserimento aula e rifiuto codice duplicato (case-sensitive)")
    public void testInserisciAulaEDuplicato() throws AulaFlowException {
        Aula aulaA1 = new Aula("A1", "Aula Magna", "Edificio E", "Terra", 120);
        service.inserisciAula(aulaA1);

        assertEquals(1, archivio.getAule().size());
        assertTrue(archivio.getAule().containsKey("A1"));

        // Codice identico -> deve sollevare AulaFlowException
        Aula duplicata = new Aula("A1", "Altra Aula", "Edificio F", "Primo", 50);
        assertThrows(AulaFlowException.class, () -> service.inserisciAula(duplicata));

        // Codice con maiuscole/minuscole diverse -> ammesso (Assunzione 6: case-sensitive)
        Aula aulaMinuscola = new Aula("a1", "Laboratorio", "Edificio E", "Terra", 30);
        assertDoesNotThrow(() -> service.inserisciAula(aulaMinuscola));
        assertEquals(2, archivio.getAule().size());

        // Aula nulla -> AulaFlowException
        assertThrows(AulaFlowException.class, () -> service.inserisciAula(null));
    }

    @Test
    @DisplayName("FR2: modifica dei dati e della capienza di un'aula esistente")
    public void testModificaAula() throws AulaFlowException {
        service.inserisciAula(new Aula("B2", "Aula Vecchia", "Edificio C", "Primo", 40));

        service.modificaAula("B2", "Aula Rinnovata", "Edificio D", "Secondo", 75);

        List<Aula> aule = service.getElencoAuleOrdinato();
        assertEquals(1, aule.size());
        Aula aggiornata = aule.get(0);
        assertEquals("B2", aggiornata.getCodice());
        assertEquals("Aula Rinnovata", aggiornata.getNome());
        assertEquals("Edificio D", aggiornata.getEdificio());
        assertEquals("Secondo", aggiornata.getPiano());
        assertEquals(75, aggiornata.getCapienza());

        // Errori di validazione o aula inesistente
        assertThrows(AulaFlowException.class,
                () -> service.modificaAula("INESISTENTE", "Nome", "Edificio", "1", 50));
        assertThrows(AulaFlowException.class,
                () -> service.modificaAula("B2", "Nome", "Edificio", "1", 0));
        assertThrows(AulaFlowException.class,
                () -> service.modificaAula("B2", "   ", "Edificio", "1", 50));
    }

    @Test
    @DisplayName("FR3: elenco aule ordinato lessicograficamente per codice")
    public void testGetElencoAuleOrdinato() throws AulaFlowException {
        service.inserisciAula(new Aula("C10", "Aula C10", "Edificio C", "1", 60));
        service.inserisciAula(new Aula("A01", "Aula A01", "Edificio A", "T", 100));
        service.inserisciAula(new Aula("B05", "Aula B05", "Edificio B", "2", 45));

        List<Aula> ordinate = service.getElencoAuleOrdinato();

        assertEquals(3, ordinate.size());
        assertEquals("A01", ordinate.get(0).getCodice());
        assertEquals("B05", ordinate.get(1).getCodice());
        assertEquals("C10", ordinate.get(2).getCodice());
    }

    @Test
    @DisplayName("FR4 (UC2): ricerca aule combinata e valore limite capienza minima (30 vs 29)")
    public void testCercaAuleCriteriEValoreLimite() throws AulaFlowException {
        service.inserisciAula(new Aula("A1", "Laboratorio Informatica", "Edificio E", "1", 30));
        service.inserisciAula(new Aula("A2", "Laboratorio Fisica", "Edificio E", "1", 29));
        service.inserisciAula(new Aula("B1", "Aula Informatica Grande", "Edificio F", "T", 80));

        // Valore limite capienza = 30: A1 (30) e B1 (80) incluse, A2 (29) esclusa
        List<Aula> perCapienza30 = service.cercaAule(null, null, 30);
        assertEquals(2, perCapienza30.size());
        assertEquals("A1", perCapienza30.get(0).getCodice());
        assertEquals("B1", perCapienza30.get(1).getCodice());

        // Ricerca combinata in AND: nome contiene "informatica" + codice contiene "A" + capienza >= 30
        List<Aula> combinata = service.cercaAule("informatica", "a", 30);
        assertEquals(1, combinata.size());
        assertEquals("A1", combinata.get(0).getCodice());

        // Criteri vuoti -> restituisce tutte le aule ordinate
        List<Aula> tutte = service.cercaAule("  ", "", null);
        assertEquals(3, tutte.size());

        // Capienza minima <= 0 -> AulaFlowException
        assertThrows(AulaFlowException.class, () -> service.cercaAule(null, null, 0));
        assertThrows(AulaFlowException.class, () -> service.cercaAule(null, null, -5));
    }

    @Test
    @DisplayName("FR19 (UC1): eliminazione aula libera e blocco se ha prenotazioni associate")
    public void testNonSiRimuoveAulaConPrenotazioni() throws AulaFlowException {
        Aula aulaConPrenotazione = new Aula("A1", "Aula Magna", "Edificio E", "T", 150);
        Aula aulaLibera = new Aula("A2", "Aula Seminari", "Edificio E", "1", 40);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        service.inserisciAula(aulaConPrenotazione);
        service.inserisciAula(aulaLibera);
        service.inserisciDocente(docente);

        archivio.getPrenotazioni().add(new Prenotazione(
                "P1", null, aulaConPrenotazione, docente,
                TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));

        // L'aula con prenotazioni non deve essere eliminata e deve segnalare il vincolo referenziale
        AulaFlowException ex = assertThrows(AulaFlowException.class,
                () -> service.eliminaAula("A1"));
        assertTrue(ex.getMessage().toLowerCase().contains("prenotazioni associate"));
        assertTrue(archivio.getAule().containsKey("A1"));

        // L'aula libera viene eliminata regolarmente
        service.eliminaAula("A2");
        assertFalse(archivio.getAule().containsKey("A2"));

        // Aula inesistente
        assertThrows(AulaFlowException.class, () -> service.eliminaAula("NON_ESISTE"));
    }

    @Test
    @DisplayName("FR6 (UC3): inserimento docente e controllo univocità e-mail case-insensitive")
    public void testInserisciDocenteEEmailCaseInsensitive() throws AulaFlowException {
        Docente docente1 = new Docente("Mario.Rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente(docente1);

        assertEquals(1, archivio.getDocenti().size());
        assertTrue(archivio.getDocenti().containsKey("mario.rossi@unisa.it"));

        // Stessa e-mail con maiuscole diverse -> rifiutata con AulaFlowException
        Docente duplicato = new Docente("MARIO.ROSSI@UNISA.IT", "Mario", "Rossi");
        assertThrows(AulaFlowException.class, () -> service.inserisciDocente(duplicato));

        assertThrows(AulaFlowException.class, () -> service.inserisciDocente(null));
    }

    @Test
    @DisplayName("FR6 (UC3): modifica nome e cognome di un docente mantenendo l'e-mail")
    public void testModificaDocente() throws AulaFlowException {
        service.inserisciDocente(new Docente("l.bianchi@unisa.it", "Luca", "Bianchi"));

        service.modificaDocente("L.BIANCHI@UNISA.IT", "Gianluca", "Bianchi-Verdi");

        List<Docente> docenti = service.getElencoDocentiOrdinato();
        assertEquals(1, docenti.size());
        assertEquals("l.bianchi@unisa.it", docenti.get(0).getEmail());
        assertEquals("Gianluca", docenti.get(0).getNome());
        assertEquals("Bianchi-Verdi", docenti.get(0).getCognome());

        assertThrows(AulaFlowException.class,
                () -> service.modificaDocente("inesistente@unisa.it", "Nome", "Cognome"));
        assertThrows(AulaFlowException.class,
                () -> service.modificaDocente("l.bianchi@unisa.it", "", "Cognome"));
    }

    @Test
    @DisplayName("FR7: elenco docenti ordinato per cognome e nome (Rossi Anna precede Rossi Mario)")
    public void testGetElencoDocentiOrdinato() throws AulaFlowException {
        service.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        service.inserisciDocente(new Docente("a.rossi@unisa.it", "Anna", "Rossi"));
        service.inserisciDocente(new Docente("g.verdi@unisa.it", "Giuseppe", "Verdi"));

        List<Docente> ordinati = service.getElencoDocentiOrdinato();

        assertEquals(3, ordinati.size());
        assertEquals("Anna", ordinati.get(0).getNome());
        assertEquals("Rossi", ordinati.get(0).getCognome());
        assertEquals("Mario", ordinati.get(1).getNome());
        assertEquals("Rossi", ordinati.get(1).getCognome());
        assertEquals("Verdi", ordinati.get(2).getCognome());
    }

    @Test
    @DisplayName("FR8 (UC4): ricerca docenti per frammento di cognome o e-mail (case-insensitive)")
    public void testCercaDocenti() throws AulaFlowException {
        service.inserisciDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        service.inserisciDocente(new Docente("a.rossi@unisa.it", "Anna", "Rossi"));
        service.inserisciDocente(new Docente("l.bianchi@unisa.it", "Luca", "Bianchi"));

        // Ricerca per frammento di cognome "ross" -> trova entrambi i Rossi ordinati per nome
        List<Docente> trovatiCognome = service.cercaDocenti("ross");
        assertEquals(2, trovatiCognome.size());
        assertEquals("Anna", trovatiCognome.get(0).getNome());
        assertEquals("Mario", trovatiCognome.get(1).getNome());

        // Ricerca per frammento di e-mail
        List<Docente> trovatiEmail = service.cercaDocenti("L.BIANCHI@");
        assertEquals(1, trovatiEmail.size());
        assertEquals("l.bianchi@unisa.it", trovatiEmail.get(0).getEmail());

        // Nessuna corrispondenza -> lista vuota
        assertTrue(service.cercaDocenti("inesistente").isEmpty());

        // Filtro nullo o vuoto -> restituisce tutti
        assertEquals(3, service.cercaDocenti("   ").size());
        assertEquals(3, service.cercaDocenti(null).size());
    }

    @Test
    @DisplayName("FR19 (UC3): eliminazione docente libero e blocco se ha prenotazioni associate")
    public void testNonSiRimuoveDocenteConPrenotazioni() throws AulaFlowException {
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", "T", 150);
        Docente docenteImpegnato = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente docenteLibero = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");

        service.inserisciAula(aula);
        service.inserisciDocente(docenteImpegnato);
        service.inserisciDocente(docenteLibero);

        archivio.getPrenotazioni().add(new Prenotazione(
                "P1", null, aula, docenteImpegnato,
                TipoAttivita.ESAME, "Appello",
                LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(12, 0)
        ));

        AulaFlowException ex = assertThrows(AulaFlowException.class,
                () -> service.eliminaDocente("M.ROSSI@UNISA.IT"));
        assertTrue(ex.getMessage().toLowerCase().contains("prenotazioni associate"));
        assertTrue(archivio.getDocenti().containsKey("m.rossi@unisa.it"));

        service.eliminaDocente("l.bianchi@unisa.it");
        assertFalse(archivio.getDocenti().containsKey("l.bianchi@unisa.it"));

        assertThrows(AulaFlowException.class, () -> service.eliminaDocente("sconosciuto@unisa.it"));
    }
}