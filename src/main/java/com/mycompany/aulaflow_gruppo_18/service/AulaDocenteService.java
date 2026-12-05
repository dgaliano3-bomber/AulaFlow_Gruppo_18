/**
 * @file AulaDocenteService.java
 * @brief Servizio applicativo per la gestione delle anagrafiche di aule e docenti.
 *
 * Implementa operazioni CRUD, ricerche, ordinamenti e controlli di integrità
 * referenziale per aule e docenti (UC1, UC2, UC3, UC4, FR19).
 * @author mbello18 Gruppo 18
 * @date 2026-30-11
 * @version 1.1
 */
package com.mycompany.aulaflow_gruppo_18.service;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.ArchivioDati;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import java.util.List;

/**
 * @brief Servizio applicativo per la gestione delle anagrafiche di aule e docenti.
 * @invariant archivio != null
 */
public class AulaDocenteService {

    private final ArchivioDati archivio; ///< Riferimento all'archivio dati condiviso.

    /**
     * @brief Costruisce il servizio collegandolo all'archivio dati.
     * @param[in] archivio Archivio dati in memoria.
     * @pre archivio != null
     */
    public AulaDocenteService(ArchivioDati archivio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula verificando l'univocità del codice (UC1).
     * @param[in] aula Aula da inserire.
     * @throws AulaFlowException Se il codice esiste già o i dati non sono validi.
     * @pre aula != null
     * @post archivio.getAule().containsKey(aula.getCodice())
     */
    public void inserisciAula(Aula aula) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati di un'aula esistente mantenendo immutato il codice (UC1).
     * @param[in] codice Codice dell'aula da modificare.
     * @param[in] nuovoNome Nuovo nome dell'aula.
     * @param[in] nuovoEdificio Nuovo edificio dell'aula.
     * @param[in] nuovoPiano Nuovo piano dell'aula.
     * @param[in] nuovaCapienza Nuova capienza (> 0).
     * @throws AulaFlowException Se l'aula non esiste o i nuovi valori non sono validi.
     * @pre codice != null && nuovaCapienza > 0
     */
    public void modificaAula(String codice, String nuovoNome, String nuovoEdificio,
                             String nuovoPiano, int nuovaCapienza) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula solo se non ha prenotazioni associate (UC1, FR19).
     * @param[in] codice Codice dell'aula da rimuovere.
     * @throws AulaFlowException Se l'aula non esiste o ha prenotazioni collegate.
     * @pre codice != null
     * @post !archivio.getAule().containsKey(codice)
     */
    public void eliminaAula(String codice) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco completo delle aule ordinato per codice (FR3).
     * @return Lista ordinata di tutte le aule.
     */
    public List<Aula> getElencoAuleOrdinato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule che soddisfano in AND i criteri compilati (UC2).
     * @param[in] nome Frammento del nome (case-insensitive, ignorato se vuoto/null).
     * @param[in] codice Frammento del codice (ignorato se vuoto/null).
     * @param[in] capienzaMinima Capienza minima richiesta (ignorata se null).
     * @return Lista ordinata delle aule corrispondenti ai criteri.
     * @throws AulaFlowException Se capienzaMinima <= 0.
     */
    public List<Aula> cercaAule(String nome, String codice, Integer capienzaMinima) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce un nuovo docente verificando l'univocità dell'e-mail (UC3).
     * @param[in] docente Docente da inserire.
     * @throws AulaFlowException Se l'e-mail è già registrata o non valida.
     * @pre docente != null
     * @post archivio.getDocenti().containsKey(docente.getEmail())
     */
    public void inserisciDocente(Docente docente) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica nome e cognome di un docente mantenendo immutata l'e-mail (UC3).
     * @param[in] email E-mail identificativa del docente.
     * @param[in] nuovoNome Nuovo nome del docente.
     * @param[in] nuovoCognome Nuovo cognome del docente.
     * @throws AulaFlowException Se il docente non esiste o i campi sono vuoti.
     * @pre email != null
     */
    public void modificaDocente(String email, String nuovoNome, String nuovoCognome) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente solo se non ha prenotazioni associate (UC3, FR19).
     * @param[in] email E-mail istituzionale del docente da eliminare.
     * @throws AulaFlowException Se il docente non esiste o ha prenotazioni collegate.
     * @pre email != null
     * @post !archivio.getDocenti().containsKey(email.trim().toLowerCase())
     */
    public void eliminaDocente(String email) throws AulaFlowException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinato per cognome e nome (FR7).
     * @return Lista ordinata di tutti i docenti.
     */
    public List<Docente> getElencoDocentiOrdinato() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti per frammento di cognome o e-mail istituzionale (UC4).
     * @param[in] filtroTestuale Testo da ricercare (case-insensitive).
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocenti(String filtroTestuale) {
        throw new UnsupportedOperationException("Da implementare");
    }
}