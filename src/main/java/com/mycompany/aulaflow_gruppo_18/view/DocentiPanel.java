/**
 * @file DocentiPanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC3 e UC4.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.2
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca dei docenti.
 */
public class DocentiPanel extends JPanel {

    private static final String[] COLONNE_TABELLA = {"Cognome", "Nome", "E-mail Istituzionale"};

    private static final Color COLORE_SFONDO = new Color(244, 246, 249);
    private static final Color COLORE_CARD = Color.WHITE;
    private static final Color COLORE_CARD_AZZURRO = new Color(232, 244, 253);
    private static final Color COLORE_BORDO = new Color(203, 213, 225);
    private static final Color COLORE_BORDO_AZZURRO = new Color(147, 197, 253);
    private static final Color COLORE_TITOLO_SEZIONE = new Color(30, 58, 138);
    private static final Color COLORE_TESTO = new Color(15, 23, 42);
    private static final Color COLORE_RIGA_ALTERNATA = new Color(248, 250, 252);
    private static final Color COLORE_SELEZIONE = new Color(219, 234, 254);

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
        setBackground(COLORE_SFONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pannelloSuperiore = new JPanel();
        pannelloSuperiore.setOpaque(false);
        pannelloSuperiore.setLayout(new BoxLayout(pannelloSuperiore, BoxLayout.Y_AXIS));
        pannelloSuperiore.add(creaPannelloForm());
        pannelloSuperiore.add(Box.createVerticalStrut(10));
        pannelloSuperiore.add(creaPannelloRicerca());

        add(pannelloSuperiore, BorderLayout.NORTH);
        add(creaPannelloTabella(), BorderLayout.CENTER);
    }

    private JPanel creaPannelloForm() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(true);
        panel.setBackground(COLORE_CARD_AZZURRO);
        panel.setBorder(creaBordoCard("Dati Docente (Inserimento / Modifica)", COLORE_BORDO_AZZURRO));

        JPanel campiPanel = new JPanel(new GridBagLayout());
        campiPanel.setOpaque(true);
        campiPanel.setBackground(COLORE_CARD_AZZURRO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCognome = creaCampoTesto(15);
        txtNome = creaCampoTesto(15);
        txtEmail = creaCampoTesto(22);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        campiPanel.add(creaLabel("Cognome*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.30;
        campiPanel.add(txtCognome, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(creaLabel("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.30;
        campiPanel.add(txtNome, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        campiPanel.add(creaLabel("E-mail istituzionale*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.40;
        campiPanel.add(txtEmail, gbc);

        JPanel pulsantiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        pulsantiPanel.setOpaque(true);
        pulsantiPanel.setBackground(COLORE_CARD_AZZURRO);

        JButton btnInserisci = creaPulsantePrimario("Inserisci");
        JButton btnModifica = creaPulsanteBiancoAccento("Modifica");
        JButton btnElimina = creaPulsantePericolo("Elimina");
        JButton btnPulisci = creaPulsanteNeutro("Pulisci campi");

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
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.setOpaque(true);
        panel.setBackground(COLORE_CARD);
        panel.setBorder(creaBordoCard("Ricerca Docenti", COLORE_BORDO));

        txtCercaFiltro = creaCampoTesto(26);
        JButton btnCerca = creaPulsanteSecondario("Cerca");
        JButton btnMostraTutti = creaPulsanteNeutro("Mostra tutti");

        btnCerca.addActionListener(e -> gestisciRicerca());
        btnMostraTutti.addActionListener(e -> {
            txtCercaFiltro.setText("");
            aggiornaTabella();
        });

        panel.add(creaLabel("Cognome o E-mail:"));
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
        tabellaDocenti.setRowHeight(30);
        tabellaDocenti.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabellaDocenti.setForeground(COLORE_TESTO);
        tabellaDocenti.setGridColor(new Color(226, 232, 240));
        tabellaDocenti.setShowVerticalLines(false);
        tabellaDocenti.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = tabellaDocenti.getTableHeader();
        header.setUI(new BasicTableHeaderUI());
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        DefaultTableCellRenderer headerRenderer = creaHeaderRenderer();
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = creaCellRenderer();
        for (int i = 0; i < tabellaDocenti.getColumnCount(); i++) {
            tabellaDocenti.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            tabellaDocenti.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        tabellaDocenti.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabellaDocenti.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabellaDocenti.getColumnModel().getColumn(2).setPreferredWidth(340);

        tabellaDocenti.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                caricaRigaSelezionataNelForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabellaDocenti);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLORE_BORDO, 1));
        return scrollPane;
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

    private Border creaBordoCard(String titolo, Color coloreBordo) {
        TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(coloreBordo, 1),
                " " + titolo + " "
        );
        titled.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        titled.setTitleColor(COLORE_TITOLO_SEZIONE);
        return BorderFactory.createCompoundBorder(
                titled,
                BorderFactory.createEmptyBorder(6, 10, 8, 10)
        );
    }

    private JLabel creaLabel(String testo) {
        JLabel label = new JLabel(testo);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private JTextField creaCampoTesto(int colonne) {
        JTextField field = new JTextField(colonne);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(COLORE_TESTO);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLORE_BORDO, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JButton creaPulsantePrimario(String testo) {
        return creaPulsanteStilizzato(testo, new Color(37, 99, 235), new Color(29, 78, 216), Color.WHITE, new Color(29, 78, 216));
    }

    private JButton creaPulsanteBiancoAccento(String testo) {
        return creaPulsanteStilizzato(testo, Color.WHITE, new Color(219, 234, 254), new Color(29, 78, 216), COLORE_BORDO_AZZURRO);
    }

    private JButton creaPulsanteSecondario(String testo) {
        return creaPulsanteStilizzato(testo, new Color(239, 246, 255), new Color(219, 234, 254), new Color(29, 78, 216), COLORE_BORDO_AZZURRO);
    }

    private JButton creaPulsantePericolo(String testo) {
        return creaPulsanteStilizzato(testo, new Color(220, 38, 38), new Color(185, 28, 28), Color.WHITE, new Color(185, 28, 28));
    }

    private JButton creaPulsanteNeutro(String testo) {
        return creaPulsanteStilizzato(testo, Color.WHITE, new Color(226, 232, 240), new Color(51, 65, 85), COLORE_BORDO);
    }

    private JButton creaPulsanteStilizzato(String testo, Color sfondo, Color sfondoHover, Color testoColore, Color bordoColore) {
        JButton btn = new JButton(testo);
        btn.setUI(new BasicButtonUI());
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(sfondo);
        btn.setForeground(testoColore);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bordoColore, 1),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(sfondoHover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(sfondo);
            }
        });
        return btn;
    }

    private DefaultTableCellRenderer creaHeaderRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBackground(new Color(226, 232, 240));
                lbl.setForeground(COLORE_TESTO);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, COLORE_BORDO),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        };
    }

    private DefaultTableCellRenderer creaCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    lbl.setBackground(COLORE_SELEZIONE);
                    lbl.setForeground(COLORE_TITOLO_SEZIONE);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : COLORE_RIGA_ALTERNATA);
                    lbl.setForeground(column == 2 ? new Color(37, 99, 235) : COLORE_TESTO);
                }
                lbl.setFont(new Font("Segoe UI", (column == 0) ? Font.BOLD : Font.PLAIN, 13));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setOpaque(true);
                return lbl;
            }
        };
    }
}
