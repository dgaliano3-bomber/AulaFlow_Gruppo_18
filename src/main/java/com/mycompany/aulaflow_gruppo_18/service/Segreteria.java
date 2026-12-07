/**
 * @file Segreteria.java
 * @brief Facade centrale del sistema AulaFlow per il coordinamento tra GUI, servizi e persistenza.
 *
 * Espone un punto d'accesso unico all'interfaccia grafica (basso accoppiamento)
 * e garantisce il salvataggio automatico su file dopo ogni operazione di modifica (FR18).
 * @author  mbello18 Gruppo 18
 * @date 2026-30-11
 * @version 2.0
 */
package com.mycompany.aulaflow_gruppo_18.service;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import com.mycompany.aulaflow_gruppo_18.persistence.ArchivioRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Facade centrale del sistema AulaFlow per il coordinamento tra GUI, servizi e persistenza.
 * @invariant repository != null && archivio != null && aulaDocenteService != null && prenotazioneService != null
 */
public class Segreteria {

    private final ArchivioDati archivio;                    ///< Stato corrente dell'archivio in memoria.
    private final ArchivioRepository repository;            ///< Gestore della persistenza su file.
    private final AulaDocenteService aulaDocenteService;    ///< Servizio per aule e docenti.
    private final PrenotazioneService prenotazioneService;  ///< Servizio per prenotazioni.

    /**
     * @brief Inizializza la segreteria caricando i dati esistenti dal repository.
     * @param[in] repository Implementazione di ArchivioRepository da utilizzare.
     * @throws AulaFlowException Se il caricamento iniziale dal file fallisce.
     * @pre repository != null
     */
    public Segreteria(ArchivioRepository repository) throws AulaFlowException {
       if (repository == null) {
            throw new IllegalArgumentException("Il repository di persistenza non può essere nullo.");
        }
        this.repository = repository;
        ArchivioDati caricato = repository.carica();
        if (caricato == null) {
            throw new AulaFlowException("Impossibile inizializzare l'archivio dati dal repository.");
        }
        this.archivio = caricato;
        this.aulaDocenteService = new AulaDocenteService(this.archivio);
        this.prenotazioneService = new PrenotazioneService(this.archivio);
    }

    /**
     * @brief Registra una nuova aula e salva l'archivio su file (UC1).
     * @param[in] aula Aula da inserire.
     * @throws AulaFlowException In caso di duplicato o errore di salvataggio.
     * @pre aula != null
     */
    public void aggiungiAula(Aula aula) throws AulaFlowException {
  aulaDocenteService.inserisciAula(aula);
        salva();
    }

    /**
     * @brief Aggiorna i dati di un'aula e salva l'archivio su file (UC1).
     * @param[in] codice Codice dell'aula da modificare.
     * @param[in] nuovoNome Nuovo nome.
     * @param[in] nuovoEdificio Nuovo edificio.
     * @param[in] nuovoPiano Nuovo piano.
     * @param[in] nuovaCapienza Nuova capienza.
     * @throws AulaFlowException Se l'aula non esiste o i dati non sono validi.
     */
    public void aggiornaAula(String codice, String nuovoNome, String nuovoEdificio,
                             String nuovoPiano, int nuovaCapienza) throws AulaFlowException {
 aulaDocenteService.modificaAula(codice, nuovoNome, nuovoEdificio, nuovoPiano, nuovaCapienza);
        salva();
    }

    /**
     * @brief Rimuove un'aula priva di prenotazioni e salva l'archivio (UC1, FR19).
     * @param[in] codice Codice dell'aula da eliminare.
     * @throws AulaFlowException Se l'aula ha prenotazioni attive o non esiste.
     */
    public void rimuoviAula(String codice) throws AulaFlowException {
  aulaDocenteService.eliminaAula(codice);
        salva();    
    }

    /**
     * @brief Restituisce tutte le aule ordinate per codice (FR3).
     * @return Lista ordinata delle aule.
     */
    public List<Aula> getAule() {
        return aulaDocenteService.getElencoAuleOrdinato();
    
    }

    /**
     * @brief Filtra le aule secondo i criteri specificati (UC2).
     * @param[in] nome Filtro nome.
     * @param[in] codice Filtro codice.
     * @param[in] capienzaMinima Filtro capienza minima.
     * @return Lista delle aule corrispondenti.
     * @throws AulaFlowException Se la capienza minima non è valida.
     */
    public List<Aula> cercaAule(String nome, String codice, Integer capienzaMinima) throws AulaFlowException {
        return aulaDocenteService.cercaAule(nome, codice, capienzaMinima);
    }

    /**
     * @brief Registra un nuovo docente e salva l'archivio su file (UC3).
     * @param[in] docente Docente da inserire.
     * @throws AulaFlowException Se l'e-mail è già presente o non valida.
     */
    public void aggiungiDocente(Docente docente) throws AulaFlowException {
  aulaDocenteService.inserisciDocente(docente);
        salva();    
    }

    /**
     * @brief Aggiorna nome e cognome di un docente e salva l'archivio su file (UC3).
     * @param[in] email E-mail del docente da modificare.
     * @param[in] nuovoNome Nuovo nome.
     * @param[in] nuovoCognome Nuovo cognome.
     * @throws AulaFlowException Se il docente non esiste o i dati sono vuoti.
     */
    public void aggiornaDocente(String email, String nuovoNome, String nuovoCognome) throws AulaFlowException {
 aulaDocenteService.modificaDocente(email, nuovoNome, nuovoCognome);
        salva();    
    }

    /**
     * @brief Rimuove un docente privo di prenotazioni e salva l'archivio (UC3, FR19).
     * @param[in] email E-mail del docente da eliminare.
     * @throws AulaFlowException Se il docente ha prenotazioni attive o non esiste.
     */
    public void rimuoviDocente(String email) throws AulaFlowException {
        aulaDocenteService.eliminaDocente(email);
        salva();    
        }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome e nome (FR7).
     * @return Lista ordinata dei docenti.
     */
    public List<Docente> getDocenti() {
        return aulaDocenteService.getElencoDocentiOrdinato();
    }

    /**
     * @brief Cerca i docenti per cognome o e-mail (UC4).
     * @param[in] filtroTestuale Testo da cercare.
     * @return Lista ordinata dei docenti trovati.
     */
    public List<Docente> cercaDocenti(String filtroTestuale) {
        return aulaDocenteService.cercaDocenti(filtroTestuale);
    }

    /**
     * @brief Cerca le aule disponibili in una data e fascia oraria (UC5).
     * @param[in] data Data richiesta.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return Lista delle aule libere.
     * @throws AulaFlowException Se l'intervallo orario non è valido.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws AulaFlowException {
        return prenotazioneService.cercaAuleDisponibili(data, oraInizio, oraFine);
    }

    /**
     * @brief Inserisce una prenotazione singola e salva l'archivio su file (UC6).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione attività.
     * @param[in] data Data prenotazione.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return Prenotazione creata.
     * @throws AulaFlowException In caso di conflitto o dati non validi.
     */
    public Prenotazione prenotaSingola(Aula aula, Docente docente, TipoAttivita tipo,
                                       String denominazione, LocalDate data,
                                       LocalTime oraInizio, LocalTime oraFine) throws AulaFlowException {
  Prenotazione creata = prenotazioneService.inserisciPrenotazioneSingola(
                aula, docente, tipo, denominazione, data, oraInizio, oraFine);
        salva();
        return creata;    
    }

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale e salva l'archivio su file (UC6r).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione attività.
     * @param[in] dataInizio Data iniziale.
     * @param[in] dataFine Data finale inclusa.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return Lista delle occorrenze create.
     * @throws AulaFlowException Se almeno un'occorrenza è in conflitto.
     */
    public List<Prenotazione> prenotaRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                                String denominazione, LocalDate dataInizio,
                                                LocalDate dataFine, LocalTime oraInizio,
                                                LocalTime oraFine) throws AulaFlowException {
  List<Prenotazione> create = prenotazioneService.inserisciPrenotazioneRicorrente(
                aula, docente, tipo, denominazione, dataInizio, dataFine, oraInizio, oraFine);
        salva();
        return create;    
    }

    /**
     * @brief Restituisce le prenotazioni ordinate e filtrate per aula e/o docente (UC7).
     * @param[in] aula Filtro aula (opzionale).
     * @param[in] docente Filtro docente (opzionale).
     * @return Lista cronologica delle prenotazioni filtrate.
     */
    public List<Prenotazione> getPrenotazioni(Aula aula, Docente docente) {
        return prenotazioneService.getPrenotazioniFiltrate(aula, docente);
    }

    /**
     * @brief Cancella una singola prenotazione e salva l'archivio su file (UC8).
     * @param[in] idPrenotazione Identificativo dell'occorrenza.
     * @throws AulaFlowException Se l'occorrenza non viene trovata.
     */
    public void cancellaPrenotazioneSingola(String idPrenotazione) throws AulaFlowException {
 prenotazioneService.cancellaPrenotazioneSingola(idPrenotazione);
        salva();    
    }

    /**
     * @brief Cancella l'occorrenza selezionata e tutte le successive della serie e salva (UC8r).
     * @param[in] idPrenotazione Identificativo dell'occorrenza di partenza.
     * @throws AulaFlowException Se l'occorrenza non viene trovata.
     */
    public void cancellaSerieFutura(String idPrenotazione) throws AulaFlowException {
         prenotazioneService.cancellaSerieFutura(idPrenotazione);
        salva();
    }

    /**
     * @brief Salva lo stato corrente dell'archivio tramite il repository configurato.
     * @throws AulaFlowException Se si verifica un errore durante la persistenza su file.
     */
    private void salva() throws AulaFlowException {
        repository.salva(archivio);
    }
}