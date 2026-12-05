/**
 * @file ArchivioDati.java
 * @brief Contenitore aggregato serializzabile dell'intero archivio del sistema.
 *
 * Raccoglie le collezioni di aule, docenti e prenotazioni per consentirne il
 * salvataggio e il caricamento unitario su file (FR18).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 1.1
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @invariant aule != null && docenti != null && prenotazioni != null
 * @brief Contenitore aggregato serializzabile dell'intero archivio del sistema.
 */
public class ArchivioDati implements Serializable {

    private static final long serialVersionUID = 1L; ///< Identificativo di serializzazione.
    private final Map<String, Aula> aule;             ///< Mappa delle aule indicizzata per codice univoco.
    private final Map<String, Docente> docenti;       ///< Mappa dei docenti indicizzata per e-mail in minuscolo.
    private final List<Prenotazione> prenotazioni;    ///< Lista delle occorrenze di prenotazione registrate.

    /**
     * @brief Inizializza un archivio dati vuoto.
     * @post getAule().isEmpty() && getDocenti().isEmpty() && getPrenotazioni().isEmpty()
     */
    public ArchivioDati() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la mappa delle aule registrate.
     * @return Mappa con chiave codice aula e valore oggetto Aula.
     */
    public Map<String, Aula> getAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la mappa dei docenti registrati.
     * @return Mappa con chiave e-mail normalizzata e valore oggetto Docente.
     */
    public Map<String, Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni registrate.
     * @return Lista delle prenotazioni presenti in archivio.
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
