/**
 * @file Prenotazione.java
 * @brief Entità di dominio che rappresenta una singola occorrenza di prenotazione.
 *
 * Collega un'Aula e un Docente in una specifica data e fascia oraria (FR9),
 * gestendo l'appartenenza a una serie ricorrente e il calcolo delle sovrapposizioni (UCV).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 1.1
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @invariant aula != null && docente != null && data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 @brief Entità di dominio che rappresenta una singola occorrenza di prenotazione.
 */
public class Prenotazione implements Serializable, Comparable<Prenotazione> {

    private static final long serialVersionUID = 1L; ///< Identificativo di serializzazione.
    private final String id;                ///< Identificativo univoco della singola occorrenza.
    private final String idSerie;           ///< Identificativo della serie ricorrente (null se singola).
    private final Aula aula;                ///< Aula oggetto della prenotazione.
    private final Docente docente;          ///< Docente responsabile dell'attività.
    private final TipoAttivita tipoAttivita;///< Tipologia dell'attività prenotata.
    private final String denominazione;     ///< Nome del corso o titolo dell'attività.
    private final LocalDate data;           ///< Data dell'occorrenza.
    private final LocalTime oraInizio;      ///< Orario di inizio dell'occupazione.
    private final LocalTime oraFine;        ///< Orario di fine dell'occupazione.

    /**
     * @brief Costruisce una nuova occorrenza di prenotazione.
     * @param[in] id Identificativo univoco dell'occorrenza.
     * @param[in] idSerie Identificativo della serie ricorrente (null se singola).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipoAttivita Tipologia di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @pre aula != null && docente != null && oraInizio.isBefore(oraFine)
     * @post getId().equals(id)
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente,
                        TipoAttivita tipoAttivita, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo univoco dell'occorrenza.
     * @return Identificativo dell'occorrenza.
     */
    public String getId() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return Identificativo della serie oppure null se prenotazione singola.
     */
    public String getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se l'occorrenza appartiene a una serie ricorrente settimanale.
     * @return true se idSerie != null, false altrimenti.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return Oggetto Aula associato.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Oggetto Docente associato.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Valore dell'enumerazione TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Nome del corso o titolo del seminario.
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Data dell'occorrenza.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return Orario di inizio.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return Orario di fine.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a una data e fascia oraria (UCV).
     * @param[in] dataVerifica Data da verificare.
     * @param[in] inizioVerifica Ora di inizio della fascia da verificare.
     * @param[in] fineVerifica Ora di fine della fascia da verificare.
     * @return true se la data coincide e vale inizioA < fineB && inizioB < fineA, false altrimenti.
     * @pre dataVerifica != null && inizioVerifica != null && fineVerifica != null
     * @see siSovrapponeCon(Prenotazione)
     */
    public boolean siSovrapponeA(LocalDate dataVerifica, LocalTime inizioVerifica, LocalTime fineVerifica) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione (UCV).
     * @param[in] altra Altra prenotazione da confrontare.
     * @return true se le due prenotazioni si sovrappongono nello stesso giorno, false altrimenti.
     * @pre altra != null
     * @see siSovrapponeA(LocalDate, LocalTime, LocalTime)
     */
    public boolean siSovrapponeCon(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ordina le prenotazioni per data e ora di inizio crescenti (FR15).
     * @param[in] altra Prenotazione da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordine cronologico.
     * @pre altra != null
     */
    @Override
    public int compareTo(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }
}


