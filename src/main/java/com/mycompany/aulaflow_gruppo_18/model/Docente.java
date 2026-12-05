/**
 * @file Docente.java
 * @brief Entità di dominio che rappresenta un docente universitario.
 *
 * Memorizza l'e-mail istituzionale univoca (normalizzata in minuscolo), il nome
 * e il cognome del docente (FR5), definendo l'ordinamento per cognome e nome (FR7).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 1.1
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.io.Serializable;



/**
 * @invariant email != null && email.contains("@") && nome != null && cognome != null
 * @brief Entità di dominio che rappresenta un docente universitario.
 */
public class Docente implements Serializable, Comparable<Docente> {

    private static final long serialVersionUID = 1L; ///< Identificativo di serializzazione.
    private final String email; ///< E-mail istituzionale univoca normalizzata in minuscolo (immutabile).
    private String nome;        ///< Nome di battesimo del docente.
    private String cognome;     ///< Cognome del docente.

    /**
     * @brief Costruisce una nuova istanza di Docente normalizzando l'e-mail in minuscolo.
     * @param[in] email E-mail istituzionale del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @pre email != null && email.contains("@") && nome != null && cognome != null
     * @post getEmail().equals(email.trim().toLowerCase())
     */
    public Docente(String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'e-mail istituzionale univoca del docente.
     * @return E-mail normalizzata in minuscolo.
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Nome del docente.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il nome del docente.
     * @param[in] nome Nuovo nome del docente.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post getNome().equals(nome)
     */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Cognome del docente.
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il cognome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post getCognome().equals(cognome)
     */
    public void setCognome(String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due docenti per cognome e, a parità di cognome, per nome (FR7).
     * @param[in] altro Docente da confrontare.
     * @return Valore negativo, zero o positivo secondo l'ordine alfabetico.
     * @pre altro != null
     */
    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Da implementare");
    }
}

