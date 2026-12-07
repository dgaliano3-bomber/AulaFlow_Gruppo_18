/**
 * @file MainFrame.java
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 *
 * Ospita il JTabbedPane con le tre aree operative (Aule, Docenti, Prenotazioni)
 * e coordina l'aggiornamento sincronizzato delle viste.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.0
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.persistence.ArchivioRepository;
import com.mycompany.aulaflow_gruppo_18.persistence.FileArchivioRepository;
import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 */

public class MainFrame extends JFrame {

    private static final String PERCORSO_ARCHIVIO_DEFAULT = "data/aulaflow_archivio.dat";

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
        if (segreteria == null) {
            throw new IllegalArgumentException("La facade Segreteria non può essere nulla.");
        }
        this.segreteria = segreteria;
        this.tabbedPane = new JTabbedPane();
        this.aulePanel = new AulePanel(segreteria);
        this.docentiPanel = new DocentiPanel(segreteria);
        this.prenotazioniPanel = new PrenotazioniPanel(segreteria);

        inizializzaFinestra();
    }

    /**
     * @brief Aggiorna i dati visualizzati in tutti i pannelli dell'interfaccia.
     */
    public void aggiornaTutteLeViste() {
        aulePanel.aggiornaTabella();
        docentiPanel.aggiornaTabella();
        prenotazioniPanel.aggiornaComboBoxAnagrafiche();
        prenotazioniPanel.aggiornaTabella();
    }

    /**
     * @brief Punto di ingresso principale dell'applicazione AulaFlow.
     * @param[in] args Argomenti da riga di comando.
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                | IllegalAccessException | UnsupportedLookAndFeelException ignored) {
            // Mantiene il Look & Feel predefinito della JVM in caso di indisponibilità
    }
        SwingUtilities.invokeLater(() -> {
            try {
                ArchivioRepository repository = new FileArchivioRepository(PERCORSO_ARCHIVIO_DEFAULT);
                Segreteria segreteria = new Segreteria(repository);
                MainFrame frame = new MainFrame(segreteria);
                frame.setVisible(true);
            } catch (AulaFlowException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Impossibile avviare AulaFlow: " + ex.getMessage(),
                        "Errore di inizializzazione",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
    
    private void inizializzaFinestra() {
        setTitle("AulaFlow - Gestione e Prenotazione Aule Universitarie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setPreferredSize(new Dimension(1080, 740));

        tabbedPane.addTab("Gestione Aule", aulePanel);
        tabbedPane.addTab("Gestione Docenti", docentiPanel);
        tabbedPane.addTab("Prenotazioni", prenotazioniPanel);

        tabbedPane.addChangeListener(e -> aggiornaTutteLeViste());

        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }
}