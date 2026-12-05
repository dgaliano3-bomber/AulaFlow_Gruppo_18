/**
 * @file DocentiPanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC3 e UC4.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 1.2
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import javax.swing.JPanel;

/**
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 */

public class DocentiPanel extends JPanel {

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    /**
     * @brief Costruisce il pannello di gestione dei docenti.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public DocentiPanel(Segreteria segreteria) {
        this.segreteria = segreteria;
    }

    /**
     * @brief Ricarica nella tabella grafica l'elenco aggiornato dei docenti (FR7).
     */
    public void aggiornaTabella() {
        throw new UnsupportedOperationException("Da implementare");
    }
}