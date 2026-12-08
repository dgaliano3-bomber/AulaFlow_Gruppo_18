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

public class PerformanceTest {

    private static final int NUMERO_PRENOTAZIONI = 10_000;
    private static final long SOGLIA_MASSIMA_MS = 1_000L;
 private ArchivioDati archivio;
    private AulaDocenteService aulaDocenteService;
    private PrenotazioneService prenotazioneService;
    private List<Aula> aule;
    private List<Docente> docenti;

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

        // Genera 10.000 prenotazioni valide e prive di conflitti:
        // 250 giorni x 2 fasce orarie x 20 coppie (aula, docente) = 10.000 occorrenze
        LocalDate dataBase = LocalDate.of(2025, 1, 1);
        int contatore = 0;
        for (int giorno = 0; giorno < 250; giorno++) {
            LocalDate dataCorrente = dataBase.plusDays(giorno);
            for (int fascia = 0; fascia < 2; fascia++) {
                LocalTime inizio = (fascia == 0) ? LocalTime.of(9, 0) : LocalTime.of(11, 0);
                LocalTime fine = (fascia == 0) ? LocalTime.of(11, 0) : LocalTime.of(13, 0);
                for (int idx = 0; idx < 20; idx++) {
                    contatore++;
                    archivio.getPrenotazioni().add(new Prenotazione(
                            "PREN-" + contatore,
                            null,
                            aule.get(idx),
                            docenti.get(idx),
                            TipoAttivita.LEZIONE,
                            "Insegnamento " + idx,
                            dataCorrente,
                            inizio,
                            fine
                    ));
                }
            }
        }

        assertEquals(NUMERO_PRENOTAZIONI, archivio.getPrenotazioni().size());
    }

 @Test
    @DisplayName("NFR5: inserimento singola prenotazione su archivio da 10.000 record in meno di 1000 ms")
    public void testPerformanceInserimentoCon10000Prenotazioni() throws AulaFlowException {





}
@Test
    @DisplayName("NFR5: ricerca aule disponibili su archivio da 10.000 record in meno di 1000 ms")
    public void testPerformanceRicercaAuleDisponibiliCon10000Prenotazioni() throws AulaFlowException {
}
@Test
    @DisplayName("NFR5: estrazione e ordinamento cronologico di 10.000 prenotazioni in meno di 1000 ms")
    public void testPerformanceOrdinamentoEFiltraggio10000Prenotazioni() {


}

}