/**
 * @file Aula.java
 * @brief Entità di dominio che rappresenta un'aula universitaria.
 *
 * Memorizza i dati anagrafici e logistici di un'aula (FR1) e definisce
 * l'ordinamento naturale crescente per codice identificativo (FR3).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 2.0
 */

package com.mycompany.aulaflow_gruppo_18.model;

import java.io.Serializable;
import java.util.Objects;



/**
 * @invariant codice != null && !codice.trim().isEmpty() && capienza > 0
 * @brief Entità di dominio che rappresenta un'aula universitaria.
 */
public class Aula implements Serializable, Comparable<Aula> {

    private static final long serialVersionUID = 1L; ///< Identificativo di serializzazione.
    private final String codice; ///< Codice identificativo univoco dell'aula (case-sensitive, immutabile).
    private String nome;         ///< Denominazione dell'aula.
    private String edificio;     ///< Edificio in cui è ubicata l'aula.
    private String piano;        ///< Piano dell'edificio in cui si trova l'aula.
    private int capienza;        ///< Numero massimo di posti disponibili nell'aula.

    /**
     * @brief Costruisce una nuova istanza di Aula validandone gli attributi.
     * @param[in] codice Codice identificativo univoco (case-sensitive).
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio di appartenenza.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Capienza massima in posti a sedere.
     * @pre codice != null && !codice.trim().isEmpty() && capienza > 0
     * @post getCodice().equals(codice) && getCapienza() == capienza
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere vuoto.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere vuoto.");
        }
        if (piano == null || piano.trim().isEmpty()) {
            throw new IllegalArgumentException("Il piano dell'aula non può essere vuoto.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere maggiore di zero.");
        }

        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano.trim();
        this.capienza = capienza;
    } 

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Codice identificativo dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
         return nome;
    }

    /**
     * @brief Aggiorna il nome dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post getNome().equals(nome)
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce l'edificio dell'aula.
     * @return Nome o sigla dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Aggiorna l'edificio dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post getEdificio().equals(edificio)
     */
    public void setEdificio(String edificio) {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere vuoto.");
        }
        this.edificio = edificio.trim();
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Piano dell'edificio.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Aggiorna il piano dell'aula.
     * @param[in] piano Nuovo piano dell'edificio.
     * @pre piano != null && !piano.trim().isEmpty()
     * @post getPiano().equals(piano)
     */
    public void setPiano(String piano) {
        if (piano == null || piano.trim().isEmpty()) {
            throw new IllegalArgumentException("Il piano dell'aula non può essere vuoto.");
        }
        this.piano = piano.trim();
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero di posti dell'aula.
     */
    public int getCapienza() {
       return capienza;
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula.
     * @param[in] capienza Nuova capienza dell'aula.
     * @pre capienza > 0
     * @post getCapienza() == capienza
     */
    public void setCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere maggiore di zero.");
        }
        this.capienza = capienza;
    }

    /**
     * @brief Confronta due aule in base al codice identificativo (FR3).
     * @param[in] altra Aula da confrontare con l'istanza corrente.
     * @return Valore negativo, zero o positivo secondo l'ordine lessicografico di codice.
     * @pre altra != null
     */
    @Override
    public int compareTo(Aula altra) {
        if (altra == null) {
            throw new NullPointerException("L'aula da confrontare non può essere nulla.");
        }
        return this.codice.compareTo(altra.codice);
    }
    
    
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Aula aula = (Aula) o;
        return Objects.equals(codice, aula.codice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }

    @Override
    public String toString() {
        return codice + " - " + nome + " (" + capienza + " posti)";
    }
}

