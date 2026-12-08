/**
 * @file AulaDocenteService.java
 * @brief Servizio applicativo per la gestione delle anagrafiche di aule e docenti.
 *
 * Implementa operazioni CRUD, ricerche, ordinamenti e controlli di integrità
 * referenziale per aule e docenti (UC1, UC2, UC3, UC4, FR19).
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
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Locale;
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
       if (archivio == null) {
            throw new IllegalArgumentException("L'archivio dati non può essere nullo.");
        }
        this.archivio = archivio; 
    }

    /**
     * @brief Inserisce una nuova aula verificando l'univocità del codice (UC1).
     * @param[in] aula Aula da inserire.
     * @throws AulaFlowException Se il codice esiste già o i dati non sono validi.
     * @pre aula != null
     * @post archivio.getAule().containsKey(aula.getCodice())
     */
    public void inserisciAula(Aula aula) throws AulaFlowException {
       if (aula == null) {
            throw new AulaFlowException("I dati dell'aula da inserire non possono essere nulli.");
        }
        String codice = aula.getCodice();
        if (archivio.getAule().containsKey(codice)) {
            throw new AulaFlowException("Esiste già un'aula con codice '" + codice + "'.");
        }
        archivio.getAule().put(codice, aula);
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
        if (codice == null || codice.trim().isEmpty()) {
            throw new AulaFlowException("Specificare il codice dell'aula da modificare.");
        }
        Aula aula = archivio.getAule().get(codice.trim());
        if (aula == null) {
            throw new AulaFlowException("Nessuna aula trovata con codice '" + codice + "'.");
        }
        if (nuovoNome == null || nuovoNome.trim().isEmpty()) {
            throw new AulaFlowException("Il nome dell'aula non può essere vuoto.");
        }
        if (nuovoEdificio == null || nuovoEdificio.trim().isEmpty()) {
            throw new AulaFlowException("L'edificio dell'aula non può essere vuoto.");
        }
        if (nuovoPiano == null || nuovoPiano.trim().isEmpty()) {
            throw new AulaFlowException("Il piano dell'aula non può essere vuoto.");
        }
        if (nuovaCapienza <= 0) {
            throw new AulaFlowException("La capienza dell'aula deve essere maggiore di zero.");
        }

        aula.setNome(nuovoNome);
        aula.setEdificio(nuovoEdificio);
        aula.setPiano(nuovoPiano);
        aula.setCapienza(nuovaCapienza);
        }

    /**
     * @brief Elimina un'aula solo se non ha prenotazioni associate (UC1, FR19).
     * @param[in] codice Codice dell'aula da rimuovere.
     * @throws AulaFlowException Se l'aula non esiste o ha prenotazioni collegate.
     * @pre codice != null
     * @post !archivio.getAule().containsKey(codice)
     */
    public void eliminaAula(String codice) throws AulaFlowException {
      if (codice == null || codice.trim().isEmpty()) {
            throw new AulaFlowException("Specificare il codice dell'aula da eliminare.");
        }
        String codicePulito = codice.trim();
        if (!archivio.getAule().containsKey(codicePulito)) {
            throw new AulaFlowException("Nessuna aula trovata con codice '" + codicePulito + "'.");
        }

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula().getCodice().equals(codicePulito)) {
                throw new AulaFlowException(
                        "Impossibile eliminare l'aula '" + codicePulito + "': cancellare prima le prenotazioni associate.");
            }
        }

        archivio.getAule().remove(codicePulito);
    }

    /**
     * @brief Restituisce l'elenco completo delle aule ordinato per codice (FR3).
     * @return Lista ordinata di tutte le aule.
     */
    public List<Aula> getElencoAuleOrdinato() {
        List<Aula> elenco = new ArrayList<>(archivio.getAule().values());
        Collections.sort(elenco);
        return elenco;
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
     if (capienzaMinima != null && capienzaMinima <= 0) {
            throw new AulaFlowException("La capienza minima deve essere un numero maggiore di zero.");
        }

        String filtroNome = (nome != null && !nome.trim().isEmpty())
                ? nome.trim().toLowerCase(Locale.ROOT)
                : null;
        String filtroCodice = (codice != null && !codice.trim().isEmpty())
                ? codice.trim().toLowerCase(Locale.ROOT)
                : null;

        List<Aula> risultati = new ArrayList<>();
        for (Aula aula : archivio.getAule().values()) {
            if (filtroNome != null && !aula.getNome().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                continue;
            }
            if (filtroCodice != null && !aula.getCodice().toLowerCase(Locale.ROOT).contains(filtroCodice)) {
                continue;
            }
            if (capienzaMinima != null && aula.getCapienza() < capienzaMinima) {
                continue;
            }
            risultati.add(aula);
        }

        Collections.sort(risultati);
        return risultati;
    }

    /**
     * @brief Inserisce un nuovo docente verificando l'univocità dell'e-mail (UC3).
     * @param[in] docente Docente da inserire.
     * @throws AulaFlowException Se l'e-mail è già registrata o non valida.
     * @pre docente != null
     * @post archivio.getDocenti().containsKey(docente.getEmail())
     */
    public void inserisciDocente(Docente docente) throws AulaFlowException {
         if (docente == null) {
            throw new AulaFlowException("I dati del docente da inserire non possono essere nulli.");
        }
        String emailNorm = docente.getEmail().trim().toLowerCase(Locale.ROOT);
        if (archivio.getDocenti().containsKey(emailNorm)) {
            throw new AulaFlowException("Esiste già un docente registrato con e-mail '" + emailNorm + "'.");
        }
        archivio.getDocenti().put(emailNorm, docente);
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
 if (email == null || email.trim().isEmpty()) {
            throw new AulaFlowException("Specificare l'e-mail del docente da modificare.");
        }
        String emailNorm = email.trim().toLowerCase(Locale.ROOT);
        Docente docente = archivio.getDocenti().get(emailNorm);
        if (docente == null) {
            throw new AulaFlowException("Nessun docente trovato con e-mail '" + emailNorm + "'.");
        }
        if (nuovoNome == null || nuovoNome.trim().isEmpty()) {
            throw new AulaFlowException("Il nome del docente non può essere vuoto.");
        }
        if (nuovoCognome == null || nuovoCognome.trim().isEmpty()) {
            throw new AulaFlowException("Il cognome del docente non può essere vuoto.");
        }

        docente.setNome(nuovoNome);
        docente.setCognome(nuovoCognome);
            }

    /**
     * @brief Elimina un docente solo se non ha prenotazioni associate (UC3, FR19).
     * @param[in] email E-mail istituzionale del docente da eliminare.
     * @throws AulaFlowException Se il docente non esiste o ha prenotazioni collegate.
     * @pre email != null
     * @post !archivio.getDocenti().containsKey(email.trim().toLowerCase())
     */
    public void eliminaDocente(String email) throws AulaFlowException {
  if (email == null || email.trim().isEmpty()) {
            throw new AulaFlowException("Specificare l'e-mail del docente da eliminare.");
        }
        String emailNorm = email.trim().toLowerCase(Locale.ROOT);
        if (!archivio.getDocenti().containsKey(emailNorm)) {
            throw new AulaFlowException("Nessun docente trovato con e-mail '" + emailNorm + "'.");
        }

        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getDocente().getEmail().equalsIgnoreCase(emailNorm)) {
                throw new AulaFlowException(
                        "Impossibile eliminare il docente '" + emailNorm + "': cancellare prima le prenotazioni associate.");
            }
        }

        archivio.getDocenti().remove(emailNorm);
    
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti ordinato per cognome e nome (FR7).
     * @return Lista ordinata di tutti i docenti.
     */
    public List<Docente> getElencoDocentiOrdinato() {
       List<Docente> elenco = new ArrayList<>(archivio.getDocenti().values());
        Collections.sort(elenco);
        return elenco;
    }
    

    /**
     * @brief Cerca i docenti per frammento di cognome o e-mail istituzionale (UC4).
     * @param[in] filtroTestuale Testo da ricercare (case-insensitive).
     * @return Lista ordinata dei docenti corrispondenti.
     */
    public List<Docente> cercaDocenti(String filtroTestuale) {
 if (filtroTestuale == null || filtroTestuale.trim().isEmpty()) {
            return getElencoDocentiOrdinato();
        }

        String filtro = filtroTestuale.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultati = new ArrayList<>();
        for (Docente docente : archivio.getDocenti().values()) {
            boolean matchCognome = docente.getCognome().toLowerCase(Locale.ROOT).contains(filtro);
            boolean matchEmail = docente.getEmail().toLowerCase(Locale.ROOT).contains(filtro);
            if (matchCognome || matchEmail) {
                risultati.add(docente);
            }
        }

        Collections.sort(risultati);
        return risultati;
        
    }
}