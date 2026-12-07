/**
 * @file DocentiPanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC3 e UC4.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.0
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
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
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 */

public class DocentiPanel extends JPanel {

    private static final String[] COLONNE_TABELLA = {"Cognome", "Nome", "E-mail Istituzionale"};

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    // Campi form anagrafica (UC3)
    private JTextField txtCognome;
    private JTextField txtNome;
    private JTextField txtEmail;

    // Campo barra di ricerca (UC4)
    private JTextField txtCercaFiltro;

    // Tabella elenco docenti
    private JTable tabellaDocenti;
    private DefaultTableModel tableModel;

    /**
     * @brief Costruisce il pannello di gestione dei docenti.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public DocentiPanel(Segreteria segreteria) {
        if (segreteria == null) {
            throw new IllegalArgumentException("La facade Segreteria non può essere nulla.");
        }
        this.segreteria = segreteria;
        inizializzaInterfaccia();
        aggiornaTabella();
    }

    /**
     * @brief Ricarica nella tabella grafica l'elenco aggiornato dei docenti (FR7).
     */
    public void aggiornaTabella() {
        popolaTabella(segreteria.getDocenti());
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
        panel.setBorder(BorderFactory.createTitledBorder("Dati Docente (Inserimento / Modifica)"));

        JPanel campiPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCognome = new JTextField(15);
        txtNome = new JTextField(15);
        txtEmail = new JTextField(22);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        campiPanel.add(new JLabel("Cognome*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.30;
        campiPanel.add(txtCognome, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.30;
        campiPanel.add(txtNome, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        campiPanel.add(new JLabel("E-mail istituzionale*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.40;
        campiPanel.add(txtEmail, gbc);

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
        panel.setBorder(BorderFactory.createTitledBorder("Ricerca Docenti"));

        txtCercaFiltro = new JTextField(24);
        JButton btnCerca = new JButton("Cerca");
        JButton btnMostraTutti = new JButton("Mostra tutti");

        btnCerca.addActionListener(e -> gestisciRicerca());
        btnMostraTutti.addActionListener(e -> {
            txtCercaFiltro.setText("");
            aggiornaTabella();
        });

        panel.add(new JLabel("Cognome o E-mail:"));
        panel.add(txtCercaFiltro);
        panel.add(btnCerca);
        panel.add(btnMostraTutti);

        return panel;
    }

    private JScrollPane creaPannelloTabella() {
        tableModel = new DefaultTableModel(COLONNE_TABELLA, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabellaDocenti = new JTable(tableModel);
        tabellaDocenti.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabellaDocenti.getTableHeader().setReorderingAllowed(false);

        tabellaDocenti.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                caricaRigaSelezionataNelForm();
            }
        });

        return new JScrollPane(tabellaDocenti);
    }

    private void caricaRigaSelezionataNelForm() {
        int riga = tabellaDocenti.getSelectedRow();
        if (riga < 0) {
            return;
        }
        txtCognome.setText(String.valueOf(tableModel.getValueAt(riga, 0)));
        txtNome.setText(String.valueOf(tableModel.getValueAt(riga, 1)));
        txtEmail.setText(String.valueOf(tableModel.getValueAt(riga, 2)));
    }

    private void gestisciInserimento() {
        try {
            Docente nuovoDocente = new Docente(
                    txtEmail.getText(),
                    txtNome.getText(),
                    txtCognome.getText()
            );
            segreteria.aggiungiDocente(nuovoDocente);
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Docente '" + nuovoDocente.getCognome() + " " + nuovoDocente.getNome() + "' inserito correttamente.",
                    "Inserimento completato",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciModifica() {
        int riga = tabellaDocenti.getSelectedRow();
        if (riga < 0) {
            mostraErrore("Selezionare un docente dalla tabella prima di procedere con la modifica.");
            return;
        }

        String emailOriginale = String.valueOf(tableModel.getValueAt(riga, 2));
        if (!emailOriginale.equalsIgnoreCase(txtEmail.getText().trim())) {
            txtEmail.setText(emailOriginale);
            mostraErrore("L'e-mail istituzionale del docente non è modificabile (identificativo univoco).");
            return;
        }

        try {
            segreteria.aggiornaDocente(
                    emailOriginale,
                    txtNome.getText(),
                    txtCognome.getText()
            );
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Dati del docente '" + emailOriginale + "' aggiornati correttamente.",
                    "Modifica completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciEliminazione() {
        int riga = tabellaDocenti.getSelectedRow();
        if (riga < 0) {
            mostraErrore("Selezionare un docente dalla tabella da eliminare.");
            return;
        }

        String cognome = String.valueOf(tableModel.getValueAt(riga, 0));
        String nome = String.valueOf(tableModel.getValueAt(riga, 1));
        String email = String.valueOf(tableModel.getValueAt(riga, 2));

        int conferma = JOptionPane.showConfirmDialog(
                this,
                "Confermi l'eliminazione del docente '" + cognome + " " + nome + " (" + email + ")'?",
                "Conferma eliminazione",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (conferma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            segreteria.rimuoviDocente(email);
            pulisciCampiForm();
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Docente '" + cognome + " " + nome + "' eliminato correttamente.",
                    "Eliminazione completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciRicerca() {
        List<Docente> risultati = segreteria.cercaDocenti(txtCercaFiltro.getText());
        popolaTabella(risultati);
    }

    private void popolaTabella(List<Docente> docenti) {
        tableModel.setRowCount(0);
        for (Docente d : docenti) {
            tableModel.addRow(new Object[]{
                d.getCognome(),
                d.getNome(),
                d.getEmail()
            });
        }
    }

    private void pulisciCampiForm() {
        tabellaDocenti.clearSelection();
        txtCognome.setText("");
        txtNome.setText("");
        txtEmail.setText("");
    }

    private void mostraErrore(String messaggio) {
        JOptionPane.showMessageDialog(this, messaggio, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}