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

public class PrenotazioneServiceTest {

    private ArchivioDati archivio;
    private AulaDocenteService aulaDocenteService;
    private PrenotazioneService prenotazioneService;

    private Aula aulaA1;
    private Aula aulaA2;
    private Docente docenteRossi;
    private Docente docenteBianchi;

    @BeforeEach
    public void setUp() throws AulaFlowException {
        archivio = new ArchivioDati();
        aulaDocenteService = new AulaDocenteService(archivio);
        prenotazioneService = new PrenotazioneService(archivio);

        aulaA1 = new Aula("A1", "Aula Magna", "Edificio E", "Terra", 150);
        aulaA2 = new Aula("A2", "Aula Seminari", "Edificio E", "Primo", 60);
        docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");

        aulaDocenteService.inserisciAula(aulaA1);
        aulaDocenteService.inserisciAula(aulaA2);
        aulaDocenteService.inserisciDocente(docenteRossi);
        aulaDocenteService.inserisciDocente(docenteBianchi);
    }

    @Test
    @DisplayName("Costruttore: rifiuto di archivio dati nullo")
    public void testCostruttoreArchivioNullo() {
        assertThrows(IllegalArgumentException.class, () -> new PrenotazioneService(null));
    }

    @Test
    @DisplayName("FR9 (UC6): rifiuto prenotazione con ora inizio successiva o uguale all'ora di fine")
    public void testValidazioneParametriPrenotazione() {
        LocalDate data = LocalDate.of(2026, 12, 14);

        // Ora inizio successiva alla fine
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(12, 0), LocalTime.of(10, 0)
        ));

        // Ora inizio uguale alla fine
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(10, 0), LocalTime.of(10, 0)
        ));

        // Denominazione vuota o parametri nulli
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "   ",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneSingola(
                null, docenteRossi, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, null, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
    }

    @Test
    @DisplayName("FR10 (UC6): inserimento prenotazione singola e verifica presenza in archivio")
    public void testInserisciPrenotazioneSingola() throws AulaFlowException {
        LocalDate data = LocalDate.of(2026, 12, 14);
        Prenotazione creata = prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        assertNotNull(creata);
        assertFalse(creata.isRicorrente());
        assertNull(creata.getIdSerie());
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(creata, prenotazioneService.getPrenotazioniFiltrate(null, null).get(0));
    }

    @Test
    @DisplayName("FR11 (UC6r): prenotazione ricorrente dal 7/12/2026 al 18/01/2027 genera esattamente 7 occorrenze")
    public void testInserisciPrenotazioneRicorrenteSetteSettimane() throws AulaFlowException {
        LocalDate dataInizio = LocalDate.of(2026, 12, 7);
        LocalDate dataFine = LocalDate.of(2027, 1, 18);

        List<Prenotazione> serie = prenotazioneService.inserisciPrenotazioneRicorrente(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Algoritmi e Strutture Dati",
                dataInizio, dataFine, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        assertEquals(7, serie.size());
        assertEquals(7, archivio.getPrenotazioni().size());

        String idSerie = serie.get(0).getIdSerie();
        assertNotNull(idSerie);
        for (int i = 0; i < 7; i++) {
            assertTrue(serie.get(i).isRicorrente());
            assertEquals(idSerie, serie.get(i).getIdSerie());
            assertEquals(dataInizio.plusWeeks(i), serie.get(i).getData());
        }

        // Data fine antecedente alla data iniziale -> AulaFlowException
        assertThrows(AulaFlowException.class, () -> prenotazioneService.inserisciPrenotazioneRicorrente(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso",
                dataInizio, dataInizio.minusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)
        ));
    }

    @Test
    @DisplayName("FR12 (UCV): conflitto aula nella stessa fascia rifiutato; fascia adiacente ammessa")
    public void testConflittoAulaStessaFascia() throws AulaFlowException {
        LocalDate data = LocalDate.of(2026, 12, 14);
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso 1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Aula A1 10:00-12:00 con altro docente -> rifiutato per conflitto aula
        AulaFlowException ex = assertThrows(AulaFlowException.class, () ->
                prenotazioneService.inserisciPrenotazioneSingola(
                        aulaA1, docenteBianchi, TipoAttivita.ESAME, "Esame",
                        data, LocalTime.of(10, 0), LocalTime.of(12, 0)
                )
        );
        assertTrue(ex.getMessage().toLowerCase().contains("aula"));

        // Aula A1 11:00-13:00 (fascia adiacente) -> ammesso
        assertDoesNotThrow(() -> prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteBianchi, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0)
        ));
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    @DisplayName("FR13 (UCV): stesso docente in aule diverse nella stessa fascia viene rifiutato")
    public void testConflittoDocenteInAuleDiverse() throws AulaFlowException {
        LocalDate data = LocalDate.of(2026, 12, 14);
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso 1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Rossi prenotato in A2 dalle 10:00 alle 12:00 -> rifiutato per conflitto docente
        AulaFlowException ex = assertThrows(AulaFlowException.class, () ->
                prenotazioneService.inserisciPrenotazioneSingola(
                        aulaA2, docenteRossi, TipoAttivita.SEMINARIO, "Seminario",
                        data, LocalTime.of(10, 0), LocalTime.of(12, 0)
                )
        );
        assertTrue(ex.getMessage().toLowerCase().contains("docente"));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    @DisplayName("NFR3 (UC6r): inserimento atomico serie ricorrente - conflitto alla 3ª occorrenza annulla tutto")
    public void testRicorrenzaAtomica() throws AulaFlowException {
        LocalDate primaSettimana = LocalDate.of(2026, 12, 7);
        LocalDate terzaSettimana = primaSettimana.plusWeeks(2); // 2026-12-21
        LocalDate quartaSettimana = primaSettimana.plusWeeks(3); // 2026-12-28

        // Occupa aula A1 nella 3ª settimana (21/12) dalle 10:00 alle 12:00
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteBianchi, TipoAttivita.ESAME, "Appello Straordinario",
                terzaSettimana, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        assertEquals(1, archivio.getPrenotazioni().size());

        // Tenta serie di 4 settimane (7/12 - 28/12) in A1 dalle 09:00 alle 11:00 -> conflitto alla 3ª
        assertThrows(AulaFlowException.class, () ->
                prenotazioneService.inserisciPrenotazioneRicorrente(
                        aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                        primaSettimana, quartaSettimana, LocalTime.of(9, 0), LocalTime.of(11, 0)
                )
        );

        // Nessuna delle 4 occorrenze candidate deve essere stata inserita
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    @DisplayName("FR14 (UC5): ricerca aule disponibili e adiacenza fasce orarie")
    public void testAuleDisponibili() throws AulaFlowException {
        LocalDate data = LocalDate.of(2026, 12, 14);
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Fascia sovrapposta (10:00-12:00): A1 occupata, solo A2 disponibile
        List<Aula> libereSovrapposta = prenotazioneService.cercaAuleDisponibili(
                data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertEquals(1, libereSovrapposta.size());
        assertEquals("A2", libereSovrapposta.get(0).getCodice());

        // Fascia adiacente (11:00-13:00): entrambe le aule libere e ordinate per codice
        List<Aula> libereAdiacente = prenotazioneService.cercaAuleDisponibili(
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertEquals(2, libereAdiacente.size());
        assertEquals("A1", libereAdiacente.get(0).getCodice());
        assertEquals("A2", libereAdiacente.get(1).getCodice());

        // Intervallo non valido (oraInizio >= oraFine) -> AulaFlowException
        assertThrows(AulaFlowException.class, () ->
                prenotazioneService.cercaAuleDisponibili(data, LocalTime.of(11, 0), LocalTime.of(11, 0)));
        assertThrows(AulaFlowException.class, () ->
                prenotazioneService.cercaAuleDisponibili(data, LocalTime.of(13, 0), LocalTime.of(11, 0)));
    }

    @Test
    @DisplayName("FR15 (UC7): ordinamento cronologico delle prenotazioni per data e ora")
    public void testElencoOrdinato() throws AulaFlowException {
        LocalDate giorno1 = LocalDate.of(2026, 12, 14);
        LocalDate giorno2 = LocalDate.of(2026, 12, 15);

        Prenotazione p3 = prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Terza",
                giorno2, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = prenotazioneService.inserisciPrenotazioneSingola(
                aulaA2, docenteBianchi, TipoAttivita.LEZIONE, "Seconda",
                giorno1, LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione p1 = prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Prima",
                giorno1, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Prenotazione> ordinate = prenotazioneService.getPrenotazioniFiltrate(null, null);

        assertEquals(3, ordinate.size());
        assertEquals(p1.getId(), ordinate.get(0).getId());
        assertEquals(p2.getId(), ordinate.get(1).getId());
        assertEquals(p3.getId(), ordinate.get(2).getId());
    }

    @Test
    @DisplayName("FR15 (UC7): filtraggio combinato in AND per aula e docente")
    public void testFiltri() throws AulaFlowException {
        LocalDate data = LocalDate.of(2026, 12, 14);
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Rossi in A1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA1, docenteBianchi, TipoAttivita.ESAME, "Bianchi in A1",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));
        prenotazioneService.inserisciPrenotazioneSingola(
                aulaA2, docenteRossi, TipoAttivita.SEMINARIO, "Rossi in A2",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));

        // Filtro solo per aula A1 -> 2 prenotazioni
        List<Prenotazione> soloA1 = prenotazioneService.getPrenotazioniFiltrate(aulaA1, null);
        assertEquals(2, soloA1.size());
        assertTrue(soloA1.stream().allMatch(p -> p.getAula().getCodice().equals("A1")));

        // Filtro solo per docente Rossi -> 2 prenotazioni
        List<Prenotazione> soloRossi = prenotazioneService.getPrenotazioniFiltrate(null, docenteRossi);
        assertEquals(2, soloRossi.size());
        assertTrue(soloRossi.stream().allMatch(p -> p.getDocente().getEmail().equals("m.rossi@unisa.it")));

        // Filtro combinato (A1 AND Rossi) -> 1 prenotazione
        List<Prenotazione> a1ERossi = prenotazioneService.getPrenotazioniFiltrate(aulaA1, docenteRossi);
        assertEquals(1, a1ERossi.size());
        assertEquals("Rossi in A1", a1ERossi.get(0).getDenominazione());
    }

    @Test
    @DisplayName("FR16 (UC8): cancellazione di una singola occorrenza preserva le altre della serie")
    public void testCancellaSingola() throws AulaFlowException {
        LocalDate dataInizio = LocalDate.of(2026, 12, 7);
        LocalDate dataFine = dataInizio.plusWeeks(3); // 4 occorrenze

        List<Prenotazione> serie = prenotazioneService.inserisciPrenotazioneRicorrente(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso",
                dataInizio, dataFine, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        assertEquals(4, serie.size());

        // Cancella solo la 2ª occorrenza
        String idSeconda = serie.get(1).getId();
        prenotazioneService.cancellaPrenotazioneSingola(idSeconda);

        List<Prenotazione> rimaste = prenotazioneService.getPrenotazioniFiltrate(null, null);
        assertEquals(3, rimaste.size());
        assertFalse(rimaste.stream().anyMatch(p -> p.getId().equals(idSeconda)));

        assertThrows(AulaFlowException.class,
                () -> prenotazioneService.cancellaPrenotazioneSingola("ID_INESISTENTE"));
    }

    @Test
    @DisplayName("FR17 (UC8r): cancellazione serie futura dalla 3ª di 6 occorrenze elimina 4 prenotazioni e conserva le prime 2")
    public void testCancellaSerieFutura() throws AulaFlowException {
        LocalDate dataInizio = LocalDate.of(2026, 12, 7);
        LocalDate dataFine = dataInizio.plusWeeks(5); // 6 occorrenze (indici 0..5)

        List<Prenotazione> serie = prenotazioneService.inserisciPrenotazioneRicorrente(
                aulaA1, docenteRossi, TipoAttivita.LEZIONE, "Corso Ricorrente",
                dataInizio, dataFine, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        assertEquals(6, serie.size());

        // Seleziona la 3ª occorrenza (indice 2) -> elimina indice 2, 3, 4, 5 (4 prenotazioni)
        String idTerzaOccorrenza = serie.get(2).getId();
        prenotazioneService.cancellaSerieFutura(idTerzaOccorrenza);

        List<Prenotazione> rimaste = prenotazioneService.getPrenotazioniFiltrate(null, null);
        assertEquals(2, rimaste.size());
        assertEquals(serie.get(0).getId(), rimaste.get(0).getId());
        assertEquals(serie.get(1).getId(), rimaste.get(1).getId());

        assertThrows(AulaFlowException.class,
                () -> prenotazioneService.cancellaSerieFutura("ID_INESISTENTE"));
    }
}