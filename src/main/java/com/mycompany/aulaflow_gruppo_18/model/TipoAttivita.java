/**
 * @file TipoAttivita.java
 * @brief Enumerazione delle tipologie di attività prenotabili in un'aula.
 *
 * Definisce le categorie ammesse per una prenotazione universitaria (FR9).
 * @author Gruppo 18 LIVIO DEL GIUDICE
 * @date 2026-30-11
 * @version 1.1
 */

package com.mycompany.aulaflow_gruppo_18.model;

/**
 @brief Enumerazione delle tipologie di attività prenotabili in un'aula.
 */


public enum TipoAttivita {
    LEZIONE,   ///< Attività didattica ordinaria di un insegnamento.
    ESAME,     ///< Appello d'esame o prova di valutazione.
    SEMINARIO, ///< Conferenza, seminario o evento dipartimentale.
    ALTRO      ///< Altra attività istituzionale autorizzata.
}

