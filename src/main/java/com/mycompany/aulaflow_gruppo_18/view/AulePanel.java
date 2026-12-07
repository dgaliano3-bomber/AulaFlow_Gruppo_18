/**
 * @file AulePanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC1 e UC2.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.0
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 */

public class AulePanel extends JPanel {
    
    private static final String[] COLONNE_TABELLA = {"Codice", "Nome", "Edificio", "Piano", "Capienza"};

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    // Campi form anagrafica (UC1)
    private JTextField txtCodice;
    private JTextField txtNome;
    private JTextField txtEdificio;
    private JTextField txtPiano;
    private JTextField txtCapienza;

    // Campi barra di ricerca (UC2)
    private JTextField txtCercaNome;
    private JTextField txtCercaCodice;
    private JTextField txtCercaCapienza;

    // Tabella elenco aule
    private JTable tabellaAule;
    private DefaultTableModel tableModel;

    /**
     * @brief Costruisce il pannello di gestione delle aule.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public AulePanel(Segreteria segreteria) {
        if (segreteria == null) {
            throw new IllegalArgumentException("La facade Segreteria non può essere nulla.");
        }
        this.segreteria = segreteria;
        inizializzaInterfaccia();
        aggiornaTabella();
    }

    /**
     * @brief Ricarica nella tabella grafica l'elenco aggiornato delle aule (FR3).
     */
    public void aggiornaTabella() {
        popolaTabella(segreteria.getAule());
    }
    
    private void inizializzaInterfaccia() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pannelloSuperiore = new JPanel();
        pannelloSuperiore.setLayout(new BoxLayout(pannelloSuperiore, BoxLayout.Y_AXIS));
        pannelloSuperiore.add(creaPannelloForm());
        pannelloSuperiore.add(creaPannelloRicerca());

        add(pannelloSuperiore, BorderLayout.NORTH);
        add(creaPannelloTabella(), BorderLayout.CENTER);
    }
    
    private JPanel creaPannelloForm() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Dati Aula (Inserimento / Modifica)"));

        JPanel campiPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodice = new JTextField(10);
        txtNome = new JTextField(16);
        txtEdificio = new JTextField(10);
        txtPiano = new JTextField(8);
        txtCapienza = new JTextField(8);

        // Riga 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        campiPanel.add(new JLabel("Codice*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        campiPanel.add(txtCodice, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.45;
        campiPanel.add(txtNome, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        campiPanel.add(new JLabel("Capienza*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.20;
        campiPanel.add(txtCapienza, gbc);

        // Riga 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        campiPanel.add(new JLabel("Edificio*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        campiPanel.add(txtEdificio, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Piano*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.45;
        campiPanel.add(txtPiano, gbc);

        JPanel pulsantiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton btnInserisci = new JButton("Inserisci");
        JButton btnModifica = new JButton("Modifica");
        JButton btnElimina = new JButton("Elimina");
        JButton btnPulisci = new JButton("Pulisci campi");

        btnInserisci.addActionListener(e -> gestisciInserimento());
        btnModifica.addActionListener(e -> gestisciModifica());
        btnElimina.addActionListener(e -> gestisciEliminazione());
        btnPulisci.addActionListener(e -> pulisciCampiForm());

        pulsantiPanel.add(btnInserisci);
        pulsantiPanel.add(btnModifica);
        pulsantiPanel.add(btnElimina);
        pulsantiPanel.add(btnPulisci);

        panel.add(campiPanel, BorderLayout.CENTER);
        panel.add(pulsantiPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creaPannelloRicerca() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Ricerca Aule"));

        txtCercaNome = new JTextField(14);
        txtCercaCodice = new JTextField(10);
        txtCercaCapienza = new JTextField(7);

        JButton btnCerca = new JButton("Cerca");
        JButton btnMostraTutte = new JButton("Mostra tutte");

        btnCerca.addActionListener(e -> gestisciRicerca());
        btnMostraTutte.addActionListener(e -> {
            txtCercaNome.setText("");
            txtCercaCodice.setText("");
            txtCercaCapienza.setText("");
            aggiornaTabella();
        });

        panel.add(new JLabel("Nome:"));
        panel.add(txtCercaNome);
        panel.add(new JLabel("Codice:"));
        panel.add(txtCercaCodice);
        panel.add(new JLabel("Capienza min:"));
        panel.add(txtCercaCapienza);
        panel.add(btnCerca);
        panel.add(btnMostraTutte);

        return panel;
    }

    private JScrollPane creaPannelloTabella() {
        tableModel = new DefaultTableModel(COLONNE_TABELLA, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabellaAule = new JTable(tableModel);
        tabellaAule.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabellaAule.getTableHeader().setReorderingAllowed(false);

        tabellaAule.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                caricaRigaSelezionataNelForm();
            }
        });

        return new JScrollPane(tabellaAule);
    }

    private void caricaRigaSelezionataNelForm() {
        int riga = tabellaAule.getSelectedRow();
        if (riga < 0) {
            return;
        }
        txtCodice.setText(String.valueOf(tableModel.getValueAt(riga, 0)));
        txtNome.setText(String.valueOf(tableModel.getValueAt(riga, 1)));
        txtEdificio.setText(String.valueOf(tableModel.getValueAt(riga, 2)));
        txtPiano.setText(String.valueOf(tableModel.getValueAt(riga, 3)));
        txtCapienza.setText(String.valueOf(tableModel.getValueAt(riga, 4)));
    }

    private void gestisciInserimento() {
        try {
            int capienza = leggiCapienza(txtCapienza.getText(), "La capienza dell'aula deve essere un numero intero positivo.");
            Aula nuovaAula = new Aula(
                    txtCodice.getText(),
                    txtNome.getText(),
                    txtEdificio.getText(),
                    txtPiano.getText(),
                    capienza
            );
            segreteria.aggiungiAula(nuovaAula);
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Aula '" + nuovaAula.getCodice() + "' inserita correttamente.",
                    "Inserimento completato",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciModifica() {
        int riga = tabellaAule.getSelectedRow();
        if (riga < 0) {
            mostraErrore("Selezionare un'aula dalla tabella prima di procedere con la modifica.");
            return;
        }

        String codiceOriginale = String.valueOf(tableModel.getValueAt(riga, 0));
        if (!codiceOriginale.equals(txtCodice.getText().trim())) {
            txtCodice.setText(codiceOriginale);
            mostraErrore("Il codice identificativo dell'aula non è modificabile (chiave univoca).");
            return;
        }

        try {
            int nuovaCapienza = leggiCapienza(txtCapienza.getText(), "La capienza dell'aula deve essere un numero intero positivo.");
            segreteria.aggiornaAula(
                    codiceOriginale,
                    txtNome.getText(),
                    txtEdificio.getText(),
                    txtPiano.getText(),
                    nuovaCapienza
            );
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Aula '" + codiceOriginale + "' aggiornata correttamente.",
                    "Modifica completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciEliminazione() {
        int riga = tabellaAule.getSelectedRow();
        if (riga < 0) {
            mostraErrore("Selezionare un'aula dalla tabella da eliminare.");
            return;
        }

        String codice = String.valueOf(tableModel.getValueAt(riga, 0));
        String nome = String.valueOf(tableModel.getValueAt(riga, 1));

        int conferma = JOptionPane.showConfirmDialog(
                this,
                "Confermi l'eliminazione dell'aula '" + codice + " - " + nome + "'?",
                "Conferma eliminazione",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (conferma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            segreteria.rimuoviAula(codice);
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Aula '" + codice + "' eliminata correttamente.",
                    "Eliminazione completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciRicerca() {
        try {
            String testoCapienza = txtCercaCapienza.getText().trim();
            Integer capienzaMin = testoCapienza.isEmpty()
                    ? null
                    : leggiCapienza(testoCapienza, "La capienza minima deve essere un numero intero positivo.");

            List<Aula> risultati = segreteria.cercaAule(
                    txtCercaNome.getText(),
                    txtCercaCodice.getText(),
                    capienzaMin
            );
            popolaTabella(risultati);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void popolaTabella(List<Aula> aule) {
        tableModel.setRowCount(0);
        for (Aula a : aule) {
            tableModel.addRow(new Object[]{
                a.getCodice(),
                a.getNome(),
                a.getEdificio(),
                a.getPiano(),
                a.getCapienza()
            });
        }
    }

    private int leggiCapienza(String valoreTesto, String messaggioErrore) {
        if (valoreTesto == null || valoreTesto.trim().isEmpty()) {
            throw new IllegalArgumentException(messaggioErrore);
        }
        try {
            int valore = Integer.parseInt(valoreTesto.trim());
            if (valore <= 0) {
                throw new IllegalArgumentException(messaggioErrore);
            }
            return valore;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(messaggioErrore);
        }
    }

    private void pulisciCampiForm() {
        tabellaAule.clearSelection();
        txtCodice.setText("");
        txtNome.setText("");
        txtEdificio.setText("");
        txtPiano.setText("");
        txtCapienza.setText("");
    }

    private void mostraErrore(String messaggio) {
        JOptionPane.showMessageDialog(this, messaggio, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}