/**
 * @file AulePanel.java
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC1 e UC2.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.2
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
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
 * @brief Pannello Swing per l'inserimento, modifica, cancellazione e ricerca delle aule.
 */
public class AulePanel extends JPanel {

    private static final String[] COLONNE_TABELLA = {"Codice", "Nome", "Edificio", "Piano", "Capienza"};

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
        panel.setBorder(creaBordoCard("Dati Aula (Inserimento / Modifica)", COLORE_BORDO_AZZURRO));

        JPanel campiPanel = new JPanel(new GridBagLayout());
        campiPanel.setOpaque(true);
        campiPanel.setBackground(COLORE_CARD_AZZURRO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodice = creaCampoTesto(10);
        txtNome = creaCampoTesto(16);
        txtEdificio = creaCampoTesto(10);
        txtPiano = creaCampoTesto(8);
        txtCapienza = creaCampoTesto(8);

        // Riga 1
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        campiPanel.add(creaLabel("Codice*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        campiPanel.add(txtCodice, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(creaLabel("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.45;
        campiPanel.add(txtNome, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        campiPanel.add(creaLabel("Capienza*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.20;
        campiPanel.add(txtCapienza, gbc);

        // Riga 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        campiPanel.add(creaLabel("Edificio*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        campiPanel.add(txtEdificio, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(creaLabel("Piano*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.45;
        campiPanel.add(txtPiano, gbc);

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
        panel.setBorder(creaBordoCard("Ricerca Aule", COLORE_BORDO));

        txtCercaNome = creaCampoTesto(14);
        txtCercaCodice = creaCampoTesto(10);
        txtCercaCapienza = creaCampoTesto(7);

        JButton btnCerca = creaPulsanteSecondario("Cerca");
        JButton btnMostraTutte = creaPulsanteNeutro("Mostra tutte");

        btnCerca.addActionListener(e -> gestisciRicerca());
        btnMostraTutte.addActionListener(e -> {
            txtCercaNome.setText("");
            txtCercaCodice.setText("");
            txtCercaCapienza.setText("");
            aggiornaTabella();
        });

        panel.add(creaLabel("Nome:"));
        panel.add(txtCercaNome);
        panel.add(creaLabel("Codice:"));
        panel.add(txtCercaCodice);
        panel.add(creaLabel("Capienza min:"));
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
        tabellaAule.setRowHeight(30);
        tabellaAule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabellaAule.setForeground(COLORE_TESTO);
        tabellaAule.setGridColor(new Color(226, 232, 240));
        tabellaAule.setShowVerticalLines(false);
        tabellaAule.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = tabellaAule.getTableHeader();
        header.setUI(new BasicTableHeaderUI());
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        DefaultTableCellRenderer headerRenderer = creaHeaderRenderer();
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = creaCellRenderer();
        for (int i = 0; i < tabellaAule.getColumnCount(); i++) {
            tabellaAule.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            tabellaAule.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        tabellaAule.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabellaAule.getColumnModel().getColumn(1).setPreferredWidth(280);
        tabellaAule.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabellaAule.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabellaAule.getColumnModel().getColumn(4).setPreferredWidth(110);

        tabellaAule.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                caricaRigaSelezionataNelForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tabellaAule);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLORE_BORDO, 1));
        return scrollPane;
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
                lbl.setHorizontalAlignment((column == 0 || column == 3 || column == 4)
                        ? SwingConstants.CENTER
                        : SwingConstants.LEFT);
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
                    lbl.setForeground(COLORE_TESTO);
                }
                lbl.setFont(new Font("Segoe UI", (column == 0) ? Font.BOLD : Font.PLAIN, 13));
                lbl.setHorizontalAlignment((column == 0 || column == 3 || column == 4)
                        ? SwingConstants.CENTER
                        : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setOpaque(true);
                return lbl;
            }
        };
    }
}
