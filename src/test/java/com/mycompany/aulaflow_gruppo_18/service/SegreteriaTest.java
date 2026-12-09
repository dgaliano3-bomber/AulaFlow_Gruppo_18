package com.mycompany.aulaflow_gruppo_18.service;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import com.mycompany.aulaflow_gruppo_18.persistence.ArchivioRepository;
import com.mycompany.aulaflow_gruppo_18.persistence.FileArchivioRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.scene.shape.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;



public class SegreteriaTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Costruttore: rifiuto di repository nullo")
    public void testCostruttoreRepositoryNullo() {
        assertThrows(IllegalArgumentException.class, () -> new Segreteria(null));
    }

    @Test
    @DisplayName("FR18: persistenza completa dell'archivio tra chiusura e riapertura dell'applicazione")
    public void testPersistenzaTraSessioni() throws AulaFlowException {
        Path fileArchivio = tempDir.resolve("aulaflow_sessioni.dat");
        ArchivioRepository repoSessione1 = new FileArchivioRepository(fileArchivio.toString());
        Segreteria segreteria1 = new Segreteria(repoSessione1);

        Aula aulaA1 = new Aula("A1", "Aula Magna", "Edificio E", "Terra", 150);
        Aula aulaA2 = new Aula("A2", "Laboratorio", "Edificio F", "Primo", 40);
        Docente rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");

        segreteria1.aggiungiAula(aulaA1);
        segreteria1.aggiungiAula(aulaA2);
        segreteria1.aggiungiDocente(rossi);
        segreteria1.aggiungiDocente(bianchi);

        LocalDate dataSingola = LocalDate.of(2026, 12, 14);
        segreteria1.prenotaSingola(
                aulaA1, rossi, TipoAttivita.ESAME, "Appello Ingegneria del Software",
                dataSingola, LocalTime.of(9, 0), LocalTime.of(12, 0)
        );

        LocalDate inizioSerie = LocalDate.of(2026, 12, 15);
        LocalDate fineSerie = inizioSerie.plusWeeks(2); // 3 occorrenze
        segreteria1.prenotaRicorrente(
                aulaA2, bianchi, TipoAttivita.LEZIONE, "Programmazione ad Oggetti",
                inizioSerie, fineSerie, LocalTime.of(14, 0), LocalTime.of(16, 0)
        );

        // Simulazione riavvio dell'applicazione con nuova istanza di repository e Segreteria
        ArchivioRepository repoSessione2 = new FileArchivioRepository(fileArchivio.toString());
        Segreteria segreteria2 = new Segreteria(repoSessione2);

        assertEquals(2, segreteria2.getAule().size());
        assertEquals("A1", segreteria2.getAule().get(0).getCodice());
        assertEquals("A2", segreteria2.getAule().get(1).getCodice());

        assertEquals(2, segreteria2.getDocenti().size());
        assertEquals("Bianchi", segreteria2.getDocenti().get(0).getCognome());
        assertEquals("Rossi", segreteria2.getDocenti().get(1).getCognome());

        List<Prenotazione> prenotazioniRicaricate = segreteria2.getPrenotazioni(null, null);
        assertEquals(4, prenotazioniRicaricate.size());
        assertEquals("Appello Ingegneria del Software", prenotazioniRicaricate.get(0).getDenominazione());
    }

    @Test
    @DisplayName("NFR3 (FR20): apertura di un archivio corrotto solleva AulaFlowException")
    public void testArchivioCorrotto() throws IOException {
        Path fileCorrotto = tempDir.resolve("archivio_corrotto.dat");
        Files.write(fileCorrotto, "DATI_BINARI_CORROTTI".getBytes(StandardCharsets.UTF_8));

        ArchivioRepository repository = new FileArchivioRepository(fileCorrotto.toString());
        assertThrows(AulaFlowException.class, () -> new Segreteria(repository));
    }

    @Test
    @DisplayName("UC1-UC4 e FR19: aggiornamento anagrafiche e integrità referenziale persistita su file")
    public void testGestioneAnagraficheEVincoliIntegrita() throws AulaFlowException {
        Path fileArchivio = tempDir.resolve("anagrafiche_vincoli.dat");
        Segreteria segreteria = new Segreteria(new FileArchivioRepository(fileArchivio.toString()));

        Aula aula = new Aula("B1", "Aula B1", "Edificio B", "1", 50);
        Docente docente = new Docente("g.verdi@unisa.it", "Giuseppe", "Verdi");

        segreteria.aggiungiAula(aula);
        segreteria.aggiungiDocente(docente);

        segreteria.aggiornaAula("B1", "Aula B1 Rinnovata", "Edificio B", "1", 70);
        segreteria.aggiornaDocente("g.verdi@unisa.it", "Giuseppe", "Verdi-Neri");

        assertEquals(1, segreteria.cercaAule("Rinnovata", "B1", 60).size());
        assertEquals(1, segreteria.cercaDocenti("Verdi-Neri").size());

        Prenotazione p = segreteria.prenotaSingola(
                aula, docente, TipoAttivita.SEMINARIO, "Seminario Cloud",
                LocalDate.of(2026, 12, 16), LocalTime.of(10, 0), LocalTime.of(12, 0)
        );

        // Con prenotazione attiva, né aula né docente possono essere eliminati
        assertThrows(AulaFlowException.class, () -> segreteria.rimuoviAula("B1"));
        assertThrows(AulaFlowException.class, () -> segreteria.rimuoviDocente("g.verdi@unisa.it"));

        // Dopo aver cancellato la prenotazione, entrambi diventano eliminabili e la modifica persiste
        segreteria.cancellaPrenotazioneSingola(p.getId());
        segreteria.rimuoviAula("B1");
        segreteria.rimuoviDocente("g.verdi@unisa.it");

        Segreteria dopoRiavvio = new Segreteria(new FileArchivioRepository(fileArchivio.toString()));
        assertTrue(dopoRiavvio.getAule().isEmpty());
        assertTrue(dopoRiavvio.getDocenti().isEmpty());
        assertTrue(dopoRiavvio.getPrenotazioni(null, null).isEmpty());
    }

    @Test
    @DisplayName("UC5-UC8r e NFR3: disponibilità, atomicità serie su disco e cancellazione serie futura")
    public void testFlussoPrenotazioniEAtomicitaSuDisco() throws AulaFlowException {
        Path fileArchivio = tempDir.resolve("prenotazioni_flusso.dat");
        Segreteria segreteria = new Segreteria(new FileArchivioRepository(fileArchivio.toString()));

        Aula aula = new Aula("C1", "Aula C1", "Edificio C", "T", 90);
        Docente doc1 = new Docente("a.neri@unisa.it", "Anna", "Neri");
        Docente doc2 = new Docente("p.gialli@unisa.it", "Paolo", "Gialli");

        segreteria.aggiungiAula(aula);
        segreteria.aggiungiDocente(doc1);
        segreteria.aggiungiDocente(doc2);

        LocalDate lunedi1 = LocalDate.of(2026, 12, 7);
        LocalDate lunedi2 = lunedi1.plusWeeks(1);
        LocalDate lunedi3 = lunedi1.plusWeeks(2);
        LocalDate lunedi4 = lunedi1.plusWeeks(3);

        // Inserisce prenotazione singola sul 3° lunedì
        Prenotazione singolaBloccante = segreteria.prenotaSingola(
                aula, doc2, TipoAttivita.ESAME, "Esame Scritto",
                lunedi3, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica disponibilità sul 3° lunedì: occupata 9-11, libera 11-13
        assertTrue(segreteria.cercaAuleDisponibili(lunedi3, LocalTime.of(9, 0), LocalTime.of(11, 0)).isEmpty());
        assertEquals(1, segreteria.cercaAuleDisponibili(lunedi3, LocalTime.of(11, 0), LocalTime.of(13, 0)).size());

        // Tenta inserimento ricorrente su 4 lunedì: conflitto sul 3° lunedì -> annullamento atomico
        assertThrows(AulaFlowException.class, () -> segreteria.prenotaRicorrente(
                aula, doc1, TipoAttivita.LEZIONE, "Basi di Dati",
                lunedi1, lunedi4, LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));

        // Anche ricaricando da disco deve esserci solo la singola prenotazione iniziale
        Segreteria verificaAtomicita = new Segreteria(new FileArchivioRepository(fileArchivio.toString()));
        assertEquals(1, verificaAtomicita.getPrenotazioni(null, null).size());

        // Rimuove il blocco, inserisce la serie di 4 settimane e cancella dalla 2ª occorrenza in poi
        segreteria.cancellaPrenotazioneSingola(singolaBloccante.getId());
        List<Prenotazione> serie = segreteria.prenotaRicorrente(
                aula, doc1, TipoAttivita.LEZIONE, "Basi di Dati",
                lunedi1, lunedi4, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        assertEquals(4, serie.size());

        segreteria.cancellaSerieFutura(serie.get(1).getId());

        // Verifica persistenza finale: resta solo la 1ª occorrenza
        Segreteria finale = new Segreteria(new FileArchivioRepository(fileArchivio.toString()));
        List<Prenotazione> rimaste = finale.getPrenotazioni(aula, doc1);
        assertEquals(1, rimaste.size());
        assertEquals(lunedi1, rimaste.get(0).getData());
    }
}