/**
 * @file Prenotazione.java
 * @brief Entità di dominio che rappresenta una singola occorrenza di prenotazione.
 *
 * Collega un'Aula e un Docente in una specifica data e fascia oraria (FR9),
 * gestendo l'appartenenza a una serie ricorrente e il calcolo delle sovrapposizioni (UCV).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 2.0
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;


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
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identificativo della prenotazione non può essere vuoto.");
        }
        if (aula == null) {
            throw new IllegalArgumentException("L'aula della prenotazione non può essere nulla.");
        }
        if (docente == null) {
            throw new IllegalArgumentException("Il docente della prenotazione non può essere nullo.");
        }
        if (tipoAttivita == null) {
            throw new IllegalArgumentException("Il tipo di attività non può essere nullo.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione dell'attività non può essere vuota.");
        }
        if (data == null) {
            throw new IllegalArgumentException("La data della prenotazione non può essere nulla.");
        }
        if (oraInizio == null || oraFine == null || !oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'ora di inizio deve essere precedente all'ora di fine.");
        }

        this.id = id.trim();
        this.idSerie = (idSerie == null || idSerie.trim().isEmpty()) ? null : idSerie.trim();
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce l'identificativo univoco dell'occorrenza.
     * @return Identificativo dell'occorrenza.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return Identificativo della serie oppure null se prenotazione singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Indica se l'occorrenza appartiene a una serie ricorrente settimanale.
     * @return true se idSerie != null, false altrimenti.
     */
    public boolean isRicorrente() {
       return idSerie != null;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return Oggetto Aula associato.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Oggetto Docente associato.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Valore dell'enumerazione TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
         return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Nome del corso o titolo del seminario.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Data dell'occorrenza.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return Orario di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return Orario di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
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
        if (dataVerifica == null || inizioVerifica == null || fineVerifica == null) {
            throw new IllegalArgumentException("Data e fasce orarie da verificare non possono essere nulle.");
        }
        if (!this.data.equals(dataVerifica)) {
            return false;
        }
        return this.oraInizio.isBefore(fineVerifica) && inizioVerifica.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione (UCV).
     * @param[in] altra Altra prenotazione da confrontare.
     * @return true se le due prenotazioni si sovrappongono nello stesso giorno, false altrimenti.
     * @pre altra != null
     * @see siSovrapponeA(LocalDate, LocalTime, LocalTime)
     */
    public boolean siSovrapponeCon(Prenotazione altra) {
        if (altra == null) {
            throw new IllegalArgumentException("La prenotazione da confrontare non può essere nulla.");
        }
        return siSovrapponeA(altra.data, altra.oraInizio, altra.oraFine);
    }

    /**
     * @brief Ordina le prenotazioni per data e ora di inizio crescenti (FR15).
     * @param[in] altra Prenotazione da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordine cronologico.
     * @pre altra != null
     */
    @Override
    public int compareTo(Prenotazione altra) {
        if (altra == null) {
            throw new NullPointerException("La prenotazione da confrontare non può essere nulla.");
        }
        int confrontoData = this.data.compareTo(altra.data);
        if (confrontoData != 0) {
            return confrontoData;
        }
        int confrontoOraInizio = this.oraInizio.compareTo(altra.oraInizio);
        if (confrontoOraInizio != 0) {
            return confrontoOraInizio;
        }
        int confrontoOraFine = this.oraFine.compareTo(altra.oraFine);
        if (confrontoOraFine != 0) {
            return confrontoOraFine;
        }
        return this.id.compareTo(altra.id);
    }
    
     @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}


