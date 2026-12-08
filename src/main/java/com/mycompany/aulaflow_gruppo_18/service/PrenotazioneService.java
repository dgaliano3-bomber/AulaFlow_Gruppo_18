/**
 * @file PrenotazioneService.java
 * @brief Servizio applicativo per la gestione delle prenotazioni e dei conflitti orari.
 *
 * Gestisce ricerca aule disponibili (UC5), inserimento singolo e ricorrente
 * atomico (UC6, UC6r), controllo sovrapposizioni (UCV), filtri (UC7) e cancellazioni (UC8, UC8r).
 * @author mbello18 Gruppo 18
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @brief Servizio applicativo per la gestione delle prenotazioni e dei conflitti orari.
 * @invariant archivio != null
 */
public class PrenotazioneService {

    private final ArchivioDati archivio; ///< Riferimento all'archivio dati condiviso.

    /**
     * @brief Costruisce il servizio prenotazioni collegandolo all'archivio dati.
     * @param[in] archivio Archivio dati in memoria.
     * @pre archivio != null
     */
    public PrenotazioneService(ArchivioDati archivio) {
  if (archivio == null) {
            throw new IllegalArgumentException("L'archivio dati non può essere nullo.");
        }
        this.archivio = archivio;
    }

    /**
     * @brief Inserisce una singola occorrenza di prenotazione verificando i conflitti (UC6).
     * @param[in] aula Aula richiesta.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipologia di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @return La prenotazione creata e aggiunta all'archivio.
     * @throws AulaFlowException Se l'aula o il docente sono già occupati o i parametri non sono validi.
     * @pre aula != null && docente != null && oraInizio.isBefore(oraFine)
     * @see verificaSovrapposizioni(List)
     */
    public Prenotazione inserisciPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo,
                                                      String denominazione, LocalDate data,
                                                      LocalTime oraInizio, LocalTime oraFine) throws AulaFlowException {
validaParametriBase(aula, docente, tipo, denominazione, data, oraInizio, oraFine);

        String id = UUID.randomUUID().toString();
        Prenotazione nuova = new Prenotazione(id, null, aula, docente, tipo, denominazione, data, oraInizio, oraFine);

        verificaSovrapposizioni(Collections.singletonList(nuova));
        archivio.getPrenotazioni().add(nuova);
        return nuova;    
        }

    /**
     * @brief Inserisce atomicamente una serie ricorrente settimanale fino a dataFine inclusa (UC6r, NFR3).
     * @param[in] aula Aula richiesta.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipologia di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] dataInizio Data della prima occorrenza.
     * @param[in] dataFine Data limite della ricorrenza (inclusa).
     * @param[in] oraInizio Orario di inizio.
     * @param[in] oraFine Orario di fine.
     * @return Lista delle occorrenze generate e salvate con lo stesso idSerie.
     * @throws AulaFlowException Se dataFine < dataInizio o se almeno un'occorrenza genera conflitto.
     * @pre !dataFine.isBefore(dataInizio) && oraInizio.isBefore(oraFine)
     * @post Tutte le occorrenze sono inserite oppure nessuna in caso di conflitto.
     * @see verificaSovrapposizioni(List)
     */
    public List<Prenotazione> inserisciPrenotazioneRicorrente(Aula aula, Docente docente, TipoAttivita tipo,
                                                              String denominazione, LocalDate dataInizio,
                                                              LocalDate dataFine, LocalTime oraInizio,
                                                              LocalTime oraFine) throws AulaFlowException {
 validaParametriBase(aula, docente, tipo, denominazione, dataInizio, oraInizio, oraFine);
        if (dataFine == null) {
            throw new AulaFlowException("La data di fine ricorrenza non può essere nulla.");
        }
        if (dataFine.isBefore(dataInizio)) {
            throw new AulaFlowException("La data di fine ricorrenza non può essere precedente alla data di inizio.");
        }

        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> candidate = new ArrayList<>();

        for (LocalDate dataCorrente = dataInizio; !dataCorrente.isAfter(dataFine); dataCorrente = dataCorrente.plusWeeks(1)) {
            String id = UUID.randomUUID().toString();
            candidate.add(new Prenotazione(id, idSerie, aula, docente, tipo, denominazione, dataCorrente, oraInizio, oraFine));
        }

        verificaSovrapposizioni(candidate);
        archivio.getPrenotazioni().addAll(candidate);
        return candidate;    
        }

    /**
     * @brief Verifica che nessuna delle prenotazioni candidate generi conflitti di aula o docente (UCV).
     * @param[in] candidate Lista di prenotazioni da validare prima dell'inserimento.
     * @throws AulaFlowException Se viene rilevata una sovrapposizione su aula o docente (FR12, FR13).
     * @pre candidate != null
     */
    public void verificaSovrapposizioni(List<Prenotazione> candidate) throws AulaFlowException {
if (candidate == null) {
            throw new AulaFlowException("L'elenco delle prenotazioni da verificare non può essere nullo.");
        }

        List<Prenotazione> esistenti = archivio.getPrenotazioni();
        for (int i = 0; i < candidate.size(); i++) {
            Prenotazione cand = candidate.get(i);

            for (Prenotazione esistente : esistenti) {
                controllaConflittoCoppia(esistente, cand);
            }

            for (int j = 0; j < i; j++) {
                controllaConflittoCoppia(candidate.get(j), cand);
            }
         }    
    }

    /**
     * @brief Restituisce le aule libere in una determinata data e fascia oraria (UC5).
     * @param[in] data Data da controllare.
     * @param[in] oraInizio Ora di inizio della fascia richiesta.
     * @param[in] oraFine Ora di fine della fascia richiesta.
     * @return Lista ordinata per codice delle aule disponibili.
     * @throws AulaFlowException Se oraInizio non precede oraFine.
     * @pre data != null && oraInizio != null && oraFine != null
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws AulaFlowException {
if (data == null) {
            throw new AulaFlowException("La data per la ricerca delle aule disponibili non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new AulaFlowException("L'ora di inizio e l'ora di fine non possono essere nulle.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new AulaFlowException("L'ora di inizio deve essere precedente all'ora di fine.");
        }

        Set<String> codiciAuleOccupate = new HashSet<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.siSovrapponeA(data, oraInizio, oraFine)) {
                codiciAuleOccupate.add(p.getAula().getCodice());
            }
        }

        List<Aula> auleDisponibili = new ArrayList<>();
        for (Aula aula : archivio.getAule().values()) {
            if (!codiciAuleOccupate.contains(aula.getCodice())) {
                auleDisponibili.add(aula);
            }
        }

        Collections.sort(auleDisponibili);
        return auleDisponibili;    
        }

    /**
     * @brief Restituisce le prenotazioni ordinate per data e ora, filtrate per aula e/o docente (UC7).
     * @param[in] aula Filtro aula (null per non filtrare per aula).
     * @param[in] docente Filtro docente (null per non filtrare per docente).
     * @return Lista cronologica delle prenotazioni corrispondenti.
     */
    public List<Prenotazione> getPrenotazioniFiltrate(Aula aula, Docente docente) {
  List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (aula != null && !p.getAula().getCodice().equals(aula.getCodice())) {
                continue;
            }
            if (docente != null && !p.getDocente().getEmail().equalsIgnoreCase(docente.getEmail())) {
                continue;
            }
            risultati.add(p);
        }

        Collections.sort(risultati);
        return risultati;    
        }

    /**
     * @brief Cancella esclusivamente la singola prenotazione specificata (UC8).
     * @param[in] idPrenotazione Identificativo univoco dell'occorrenza da rimuovere.
     * @throws AulaFlowException Se la prenotazione non esiste.
     * @pre idPrenotazione != null
     */
    public void cancellaPrenotazioneSingola(String idPrenotazione) throws AulaFlowException {
if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new AulaFlowException("Specificare l'identificativo della prenotazione da cancellare.");
        }

        String idPulito = idPrenotazione.trim();
        Iterator<Prenotazione> it = archivio.getPrenotazioni().iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(idPulito)) {
                it.remove();
                return;
            }
        }

        throw new AulaFlowException("Nessuna prenotazione trovata con identificativo '" + idPulito + "'.");
        }

    /**
     * @brief Cancella l'occorrenza selezionata e tutte le successive della stessa serie (UC8r).
     * @param[in] idPrenotazione Identificativo dell'occorrenza da cui avviare la cancellazione.
     * @throws AulaFlowException Se la prenotazione non esiste.
     * @pre idPrenotazione != null
     * @post Le occorrenze precedenti della serie restano intatte in archivio.
     */
    public void cancellaSerieFutura(String idPrenotazione) throws AulaFlowException {
   if (idPrenotazione == null || idPrenotazione.trim().isEmpty()) {
            throw new AulaFlowException("Specificare l'identificativo della prenotazione da cancellare.");
        }

        String idPulito = idPrenotazione.trim();
        Prenotazione riferimento = null;
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getId().equals(idPulito)) {
                riferimento = p;
                break;
            }
        }

        if (riferimento == null) {
            throw new AulaFlowException("Nessuna prenotazione trovata con identificativo '" + idPulito + "'.");
        }

        if (!riferimento.isRicorrente()) {
            archivio.getPrenotazioni().remove(riferimento);
            return;
        }

        String idSerie = riferimento.getIdSerie();
        LocalDate dataRiferimento = riferimento.getData();

        Iterator<Prenotazione> it = archivio.getPrenotazioni().iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (idSerie.equals(corrente.getIdSerie()) && !corrente.getData().isBefore(dataRiferimento)) {
                it.remove();
            }
        }
    }

    private void validaParametriBase(Aula aula, Docente docente, TipoAttivita tipo,
                                     String denominazione, LocalDate data,
                                     LocalTime oraInizio, LocalTime oraFine) throws AulaFlowException {
        if (aula == null) {
            throw new AulaFlowException("Selezionare un'aula valida per la prenotazione.");
        }
        if (docente == null) {
            throw new AulaFlowException("Selezionare un docente responsabile per la prenotazione.");
        }
        if (tipo == null) {
            throw new AulaFlowException("Selezionare una tipologia di attività valida.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new AulaFlowException("La denominazione dell'attività non può essere vuota.");
        }
        if (data == null) {
            throw new AulaFlowException("La data della prenotazione non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new AulaFlowException("L'ora di inizio e l'ora di fine non possono essere nulle.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new AulaFlowException("L'ora di inizio deve essere precedente all'ora di fine.");
        }
    }

    private void controllaConflittoCoppia(Prenotazione esistente, Prenotazione candidata) throws AulaFlowException {
        if (!esistente.siSovrapponeCon(candidata)) {
            return;
        }
        if (esistente.getAula().getCodice().equals(candidata.getAula().getCodice())) {
            throw new AulaFlowException(
                    "Conflitto aula: l'aula '" + candidata.getAula().getCodice() + "' è già occupata il "
                    + candidata.getData() + " nella fascia " + esistente.getOraInizio() + "-" + esistente.getOraFine() + ".");
        }
        if (esistente.getDocente().getEmail().equalsIgnoreCase(candidata.getDocente().getEmail())) {
            throw new AulaFlowException(
                    "Conflitto docente: il docente " + candidata.getDocente().getCognome() + " "
                    + candidata.getDocente().getNome() + " è già impegnato il "
                    + candidata.getData() + " nella fascia " + esistente.getOraInizio() + "-" + esistente.getOraFine() + ".");
        }
    }
}