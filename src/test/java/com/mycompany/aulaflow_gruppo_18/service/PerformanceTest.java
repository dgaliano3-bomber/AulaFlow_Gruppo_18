package com.mycompany.aulaflow_gruppo_18.service;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica le prestazioni dei servizi rispetto al requisito NFR5.
 * Il setup prepara 10.000 prenotazioni in memoria; il tempo viene misurato
 * solo durante le operazioni sotto verifica, escludendo la preparazione dei dati.
 */
public class PerformanceTest {

    private static final int NUMERO_PRENOTAZIONI = 10_000;
    private static final long SOGLIA_MASSIMA_MS = 1_000L;
    private ArchivioDati archivio;
    private AulaDocenteService aulaDocenteService;
    private PrenotazioneService prenotazioneService;
    private List<Aula> aule;
    private List<Docente> docenti;


/**
 * Prepara un archivio indipendente per ogni test, con 20 aule,
 * 20 docenti e 10.000 prenotazioni senza sovrapposizioni.
 */
    @BeforeEach
    public void setUp() throws AulaFlowException {
        archivio = new ArchivioDati();
        aulaDocenteService = new AulaDocenteService(archivio);
        prenotazioneService = new PrenotazioneService(archivio);
        aule = new ArrayList<>();
        docenti = new ArrayList<>();

        // Registra 20 aule e 20 docenti
        for (int i = 1; i <= 20; i++) {
            String codice = String.format("A%02d", i);
            Aula aula = new Aula(codice, "Aula " + i, "Edificio E", "Piano 1", 50 + i);
            aulaDocenteService.inserisciAula(aula);
            aule.add(aula);

            Docente docente = new Docente("docente" + i + "@unisa.it", "Nome" + i, "Cognome" + i);
            aulaDocenteService.inserisciDocente(docente);
            docenti.add(docente);
        }

        /**
         * Genera 10.000 prenotazioni: 250 giorni x 2 fasce orarie
         * x 20 coppie aula-docente. Le due fasce sono adiacenti,
         * così i dati di prova non contengono conflitti.
         */
        LocalDate dataBase = LocalDate.of(2025, 1, 1);
        int contatore = 0;
        for (int giorno = 0; giorno < 250; giorno++) {
            LocalDate dataCorrente = dataBase.plusDays(giorno);
            for (int fascia = 0; fascia < 2; fascia++) {
                LocalTime inizio = (fascia == 0) ? LocalTime.of(9, 0) : LocalTime.of(11, 0);
                LocalTime fine = (fascia == 0) ? LocalTime.of(11, 0) : LocalTime.of(13, 0);
                for (int idx = 0; idx < 20; idx++) {
                    contatore++;
                    archivio.getPrenotazioni().add(new Prenotazione("PREN-" + contatore,null,aule.get(idx),docenti.get(idx),TipoAttivita.LEZIONE,"Insegnamento " + idx,dataCorrente,inizio,fine));
                }
            }
        }

        assertEquals(NUMERO_PRENOTAZIONI, archivio.getPrenotazioni().size());
    }


/** 
* Misura l'inserimento di una prenotazione singola
* con 10.000 prenotazioni già presenti nell'archivio.
*/
@Test
@DisplayName("NFR5: inserimento singola prenotazione su archivio da 10.000 record in meno di 1000 ms")
public void testPerformanceInserimentoCon10000Prenotazioni() throws AulaFlowException {
        Aula aulaTarget = aule.get(0);
        Docente docenteTarget = docenti.get(0);
        LocalDate dataNuova = LocalDate.of(2026, 12, 15);

        long inizioNs = System.nanoTime();
        Prenotazione creata = prenotazioneService.inserisciPrenotazioneSingola(aulaTarget,docenteTarget,TipoAttivita.ESAME,"Appello Ingegneria del Software",dataNuova,LocalTime.of(15, 0),LocalTime.of(17, 0) );
        long durataMs = (System.nanoTime() - inizioNs) / 1_000_000L;

        assertNotNull(creata);
        assertEquals(NUMERO_PRENOTAZIONI + 1, archivio.getPrenotazioni().size());
        assertTrue(durataMs < SOGLIA_MASSIMA_MS,"L'inserimento ha impiegato " + durataMs + " ms (limite massimo: " + SOGLIA_MASSIMA_MS + " ms).");
}


/**
* Misura la ricerca delle aule disponibili
* in fasce occupate e libere su un archivio da 10.000 prenotazioni.
* Il tempo attuale è quello complessivo delle due ricerche.
*/

@Test
@DisplayName("NFR5: ricerca aule disponibili su archivio da 10.000 record in meno di 1000 ms")
public void testPerformanceRicercaAuleDisponibiliCon10000Prenotazioni() throws AulaFlowException {
    // Data già popolata nel setup nella fascia 09:00-11:00 (tutte e 20 le aule occupate)
    LocalDate dataOccupata = LocalDate.of(2025, 3, 10);

    long inizioNs = System.nanoTime();
    List<Aula> libereMattina = prenotazioneService.cercaAuleDisponibili(dataOccupata, LocalTime.of(9, 0), LocalTime.of(11, 0));
    List<Aula> liberePomeriggio = prenotazioneService.cercaAuleDisponibili(dataOccupata, LocalTime.of(15, 0), LocalTime.of(17, 0));
    long durataMs = (System.nanoTime() - inizioNs) / 1_000_000L;

        assertTrue(libereMattina.isEmpty());
        assertEquals(20, liberePomeriggio.size());
        assertTrue(durataMs < SOGLIA_MASSIMA_MS,"La ricerca delle aule disponibili ha impiegato " + durataMs + " ms (limite massimo: " + SOGLIA_MASSIMA_MS + " ms).");
    }

// Misura l'estrazione e l'ordinamento dell'elenco completo
// e il filtro delle prenotazioni per una singola aula.

@Test
@DisplayName("NFR5: estrazione e ordinamento cronologico di 10.000 prenotazioni in meno di 1000 ms")
public void testPerformanceOrdinamentoEFiltraggio10000Prenotazioni() {
     long inizioNs = System.nanoTime();
        List<Prenotazione> tutteOrdinate = prenotazioneService.getPrenotazioniFiltrate(null, null);
        List<Prenotazione> filtratePerAula = prenotazioneService.getPrenotazioniFiltrate(aule.get(0), null);
        long durataMs = (System.nanoTime() - inizioNs) / 1_000_000L;

        assertEquals(NUMERO_PRENOTAZIONI, tutteOrdinate.size());
        assertEquals(500, filtratePerAula.size());
        assertTrue(durataMs < SOGLIA_MASSIMA_MS,"L'estrazione e l'ordinamento hanno impiegato " + durataMs + " ms (limite massimo: " + SOGLIA_MASSIMA_MS + " ms).");
    }


}