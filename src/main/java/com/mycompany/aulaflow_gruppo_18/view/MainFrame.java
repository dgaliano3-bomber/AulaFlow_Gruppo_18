/**
 * @file MainFrame.java
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 *
 * Ospita il JTabbedPane con le tre aree operative (Aule, Docenti, Prenotazioni)
 * e coordina l'aggiornamento sincronizzato delle viste.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 1.1
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/**
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 */

public class MainFrame extends JFrame {

    private final Segreteria segreteria;                ///< Facade per l'accesso alla logica applicativa.
    private final JTabbedPane tabbedPane;               ///< Contenitore a schede per le aree operative (NFR1).
    private final AulePanel aulePanel;                  ///< Pannello dedicato alla gestione aule (UC1, UC2).
    private final DocentiPanel docentiPanel;            ///< Pannello dedicato alla gestione docenti (UC3, UC4).
    private final PrenotazioniPanel prenotazioniPanel;  ///< Pannello dedicato alle prenotazioni (UC5-UC8).

    /**
     * @brief Costruisce la finestra principale e inizializza le schede operative.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public MainFrame(Segreteria segreteria) {
        this.segreteria = segreteria;
        this.tabbedPane = new JTabbedPane();
        this.aulePanel = new AulePanel(segreteria);
        this.docentiPanel = new DocentiPanel(segreteria);
        this.prenotazioniPanel = new PrenotazioniPanel(segreteria);
    }

    /**
     * @brief Aggiorna i dati visualizzati in tutti i pannelli dell'interfaccia.
     */
    public void aggiornaTutteLeViste() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Punto di ingresso principale dell'applicazione AulaFlow.
     * @param[in] args Argomenti da riga di comando.
     */
    public static void main(String[] args) {
        throw new UnsupportedOperationException("Da implementare");
    }
}