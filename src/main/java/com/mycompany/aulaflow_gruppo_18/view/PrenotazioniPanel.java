/**
 * @file PrenotazioniPanel.java
 * @brief Pannello Swing per la gestione completa delle prenotazioni e la ricerca disponibilità.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC5, UC6, UC6r, UC7, UC8 e UC8r.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 1.1
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import javax.swing.JPanel;

/**
 * @brief Pannello Swing per la gestione completa delle prenotazioni e la ricerca disponibilità.
 */

public class PrenotazioniPanel extends JPanel {

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    /**
     * @brief Costruisce il pannello di gestione delle prenotazioni.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public PrenotazioniPanel(Segreteria segreteria) {
        this.segreteria = segreteria;
    }

    /**
     * @brief Ricarica nella tabella grafica le prenotazioni filtrate e ordinate (FR15).
     */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i menu a tendina con le aule e i docenti attualmente registrati.
     */
    public void aggiornaComboBoxAnagrafiche() {
        throw new UnsupportedOperationException("Da implementare");
    }
}