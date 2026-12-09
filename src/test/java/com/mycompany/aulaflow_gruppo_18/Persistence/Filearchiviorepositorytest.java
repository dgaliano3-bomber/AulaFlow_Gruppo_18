
package com.mycompany.aulaflow_gruppo_18.Persistence;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import com.mycompany.aulaflow_gruppo_18.persistence.FileArchivioRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 *
 * @author Damiano Calabrese
 * 2026-9-12
 */

public class Filearchiviorepositorytest {
    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Costruttore: rifiuto percorso file nullo o vuoto")
    public void testCostruttorePercorsoNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new FileArchivioRepository(null));
        assertThrows(IllegalArgumentException.class, () -> new FileArchivioRepository("   "));
    }

    @Test
    @DisplayName("Primo avvio (FR18): carica() restituisce un ArchivioDati vuoto se il file non esiste")
    public void testCaricaFileInesistenteRestituisceArchivioVuoto() throws AulaFlowException {
        Path fileInesistente = tempDir.resolve("primo_avvio.dat");
        FileArchivioRepository repository = new FileArchivioRepository(fileInesistente.toString());

        ArchivioDati archivio = repository.carica();

        assertNotNull(archivio);
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertFalse(Files.exists(fileInesistente));
    }
    @Test
    
    @DisplayName("Persistenza completa (FR18): salvataggio e ricaricamento di aule, docenti e prenotazioni")
   
    public void testSalvaECaricaArchivioCompleto() throws AulaFlowException {
        Path percorsoArchivio = tempDir.resolve("subdir").resolve("archivio.dat");
        FileArchivioRepository repositoryScrittura = new FileArchivioRepository(percorsoArchivio.toString());

        ArchivioDati originale = new ArchivioDati();
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", "Terra", 120);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione prenotazione = new Prenotazione(
                "PREN-001",
                "SERIE-01",
                aula,
                docente,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDate.of(2026, 12, 14),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        originale.getAule().put(aula.getCodice(), aula);
        originale.getDocenti().put(docente.getEmail(), docente);
        originale.getPrenotazioni().add(prenotazione);

        repositoryScrittura.salva(originale);

        assertTrue(Files.exists(percorsoArchivio));
        assertFalse(Files.exists(tempDir.resolve("subdir").resolve("archivio.dat.tmp")));

        // Simulazione riavvio dell'applicazione con una nuova istanza del repository
        FileArchivioRepository repositoryLettura = new FileArchivioRepository(percorsoArchivio.toString());
        ArchivioDati ricaricato = repositoryLettura.carica();

        assertEquals(1, ricaricato.getAule().size());
        assertEquals("Aula Magna", ricaricato.getAule().get("A1").getNome());
        assertEquals(120, ricaricato.getAule().get("A1").getCapienza());

        assertEquals(1, ricaricato.getDocenti().size());
        assertEquals("Rossi", ricaricato.getDocenti().get("m.rossi@unisa.it").getCognome());

        assertEquals(1, ricaricato.getPrenotazioni().size());
        Prenotazione prenRicaricata = ricaricato.getPrenotazioni().get(0);
        assertEquals("PREN-001", prenRicaricata.getId());
        assertEquals("SERIE-01", prenRicaricata.getIdSerie());
        assertEquals("A1", prenRicaricata.getAula().getCodice());
        assertEquals("m.rossi@unisa.it", prenRicaricata.getDocente().getEmail());
        assertEquals(TipoAttivita.LEZIONE, prenRicaricata.getTipoAttivita());
        assertEquals("Ingegneria del Software", prenRicaricata.getDenominazione());
        assertEquals(LocalDate.of(2026, 12, 14), prenRicaricata.getData());
        assertEquals(LocalTime.of(9, 0), prenRicaricata.getOraInizio());
        assertEquals(LocalTime.of(11, 0), prenRicaricata.getOraFine());
    }

    @Test
    @DisplayName("Salvataggio nullo (NFR3): rifiuto di un archivio null con AulaFlowException")
    public void testSalvaArchivioNullSollevaEccezione() {
        Path percorsoArchivio = tempDir.resolve("archivio_null.dat");
        FileArchivioRepository repository = new FileArchivioRepository(percorsoArchivio.toString());

        assertThrows(AulaFlowException.class, () -> repository.salva(null));
    }
    @Test
    @DisplayName("Archivio corrotto (NFR3, FR20): file con contenuto binario non valido solleva AulaFlowException")
    public void testArchivioCorrotto() throws IOException {
        Path fileCorrotto = tempDir.resolve("corrotto.dat");
        Files.write(fileCorrotto, "CONTENUTO_NON_SERIALIZZATO_CORROTTO".getBytes(StandardCharsets.UTF_8));

        FileArchivioRepository repository = new FileArchivioRepository(fileCorrotto.toString());

        assertThrows(AulaFlowException.class, repository::carica);
    }

    @Test
    @DisplayName("Errore di scrittura (NFR3, FR20): destinazione non scrivibile solleva AulaFlowException")
    public void testErroreScritturaSuPercorsoNonValido() throws IOException {
        // Crea una directory al posto del file di destinazione per forzare il fallimento di Files.move
        Path directoryAlPostoDelFile = tempDir.resolve("cartella_bloccante");
        Files.createDirectory(directoryAlPostoDelFile);
        Files.write(directoryAlPostoDelFile.resolve("contenuto.txt"), "non vuota".getBytes(StandardCharsets.UTF_8));

        FileArchivioRepository repository = new FileArchivioRepository(directoryAlPostoDelFile.toString());

        assertThrows(AulaFlowException.class, () -> repository.salva(new ArchivioDati()));
        assertFalse(Files.exists(tempDir.resolve("cartella_bloccante.tmp")));
    }
}
    
    
    
    
    
    
    
    
    
}
