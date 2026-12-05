/**
 * @file AulePanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC1 e UC2.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 1.1
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import javax.swing.JPanel;

/**
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 */

public class AulePanel extends JPanel {

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    /**
     * @brief Costruisce il pannello di gestione delle aule.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public AulePanel(Segreteria segreteria) {
        this.segreteria = segreteria;
    }

    /**
     * @brief Ricarica nella tabella grafica l'elenco aggiornato delle aule (FR3).
     */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Da implementare");
    }
}