/**
 * @file PrenotazioniPanel.java
 * @brief Pannello Swing per la gestione completa delle prenotazioni e la ricerca disponibilità.
 *
 * Implementa l'interfaccia utente relativa ai casi d'uso UC5, UC6, UC6r, UC7, UC8 e UC8r.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 2.0
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.model.Aula;
import com.mycompany.aulaflow_gruppo_18.model.Docente;
import com.mycompany.aulaflow_gruppo_18.model.Prenotazione;
import com.mycompany.aulaflow_gruppo_18.model.TipoAttivita;
import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * @brief Pannello Swing per la gestione completa delle prenotazioni e la ricerca disponibilità.
 */

public class PrenotazioniPanel extends JPanel {

    private static final String[] COLONNE_TABELLA = {
        "Data", "Ora Inizio", "Ora Fine", "Aula", "Docente", "Tipo", "Denominazione", "Modalità"
    };
    private static final String OPZIONE_TUTTE_AULE = "-- Tutte le aule --";
    private static final String OPZIONE_TUTTI_DOCENTI = "-- Tutti i docenti --";
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("H:mm");

    private final Segreteria segreteria; ///< Riferimento alla facade Segreteria.

    // Componenti form prenotazione e disponibilità (UC5, UC6, UC6r)
    private JComboBox<Aula> cmbAula;
    private JComboBox<Docente> cmbDocente;
    private JComboBox<TipoAttivita> cmbTipoAttivita;
    private JTextField txtDenominazione;
    private JTextField txtData;
    private JTextField txtOraInizio;
    private JTextField txtOraFine;
    private JCheckBox chkRicorrente;
    private JTextField txtDataFineRicorrenza;

    // Componenti barra filtri (UC7)
    private JComboBox<Object> cmbFiltroAula;
    private JComboBox<Object> cmbFiltroDocente;
    private boolean aggiornamentoComboInCorso;

    // Tabella prenotazioni
    private JTable tabellaPrenotazioni;
    private DefaultTableModel tableModel;
    private List<Prenotazione> prenotazioniVisualizzate;

    /**
     * @brief Costruisce il pannello di gestione delle prenotazioni.
     * @param[in] segreteria Istanza della facade Segreteria.
     * @pre segreteria != null
     */
    public PrenotazioniPanel(Segreteria segreteria) {
        if (segreteria == null) {
            throw new IllegalArgumentException("La facade Segreteria non può essere nulla.");
        }
        this.segreteria = segreteria;
        this.prenotazioniVisualizzate = new ArrayList<>();
        inizializzaInterfaccia();
        aggiornaComboBoxAnagrafiche();
        aggiornaTabella();
    }

    /**
     * @brief Ricarica nella tabella grafica le prenotazioni filtrate e ordinate (FR15).
     */
    public void aggiornaTabella() {
        Aula filtroAula = (cmbFiltroAula.getSelectedItem() instanceof Aula)
                ? (Aula) cmbFiltroAula.getSelectedItem()
                : null;
        Docente filtroDocente = (cmbFiltroDocente.getSelectedItem() instanceof Docente)
                ? (Docente) cmbFiltroDocente.getSelectedItem()
                : null;

        prenotazioniVisualizzate = segreteria.getPrenotazioni(filtroAula, filtroDocente);
        tableModel.setRowCount(0);

        for (Prenotazione p : prenotazioniVisualizzate) {
            tableModel.addRow(new Object[]{
                p.getData().toString(),
                p.getOraInizio().toString(),
                p.getOraFine().toString(),
                p.getAula().getCodice() + " - " + p.getAula().getNome(),
                p.getDocente().getCognome() + " " + p.getDocente().getNome(),
                p.getTipoAttivita(),
                p.getDenominazione(),
                p.isRicorrente() ? "Serie settimanale" : "Singola"
            });
        }
    }

    /**
     * @brief Aggiorna i menu a tendina con le aule e i docenti attualmente registrati.
     */
    public void aggiornaComboBoxAnagrafiche() {
        aggiornamentoComboInCorso = true;
        try {
            Aula aulaSelezionata = (Aula) cmbAula.getSelectedItem();
            Docente docenteSelezionato = (Docente) cmbDocente.getSelectedItem();
            Object filtroAulaSel = cmbFiltroAula.getSelectedItem();
            Object filtroDocenteSel = cmbFiltroDocente.getSelectedItem();

            List<Aula> aule = segreteria.getAule();
            List<Docente> docenti = segreteria.getDocenti();

            cmbAula.removeAllItems();
            cmbFiltroAula.removeAllItems();
            cmbFiltroAula.addItem(OPZIONE_TUTTE_AULE);
            for (Aula a : aule) {
                cmbAula.addItem(a);
                cmbFiltroAula.addItem(a);
            }

            cmbDocente.removeAllItems();
            cmbFiltroDocente.removeAllItems();
            cmbFiltroDocente.addItem(OPZIONE_TUTTI_DOCENTI);
            for (Docente d : docenti) {
                cmbDocente.addItem(d);
                cmbFiltroDocente.addItem(d);
            }

            if (aulaSelezionata != null) {
                cmbAula.setSelectedItem(aulaSelezionata);
            }
            if (docenteSelezionato != null) {
                cmbDocente.setSelectedItem(docenteSelezionato);
            }
            if (filtroAulaSel != null) {
                cmbFiltroAula.setSelectedItem(filtroAulaSel);
            }
            if (filtroDocenteSel != null) {
                cmbFiltroDocente.setSelectedItem(filtroDocenteSel);
            }
        } finally {
            aggiornamentoComboInCorso = false;
        }
    }
    
    private void inizializzaInterfaccia() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pannelloSuperiore = new JPanel();
        pannelloSuperiore.setLayout(new BoxLayout(pannelloSuperiore, BoxLayout.Y_AXIS));
        pannelloSuperiore.add(creaPannelloNuovaPrenotazione());
        pannelloSuperiore.add(creaPannelloFiltri());

        add(pannelloSuperiore, BorderLayout.NORTH);
        add(creaPannelloTabella(), BorderLayout.CENTER);
        add(creaPannelloAzioniCancellazione(), BorderLayout.SOUTH);
    }

    private JPanel creaPannelloNuovaPrenotazione() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Nuova Prenotazione / Ricerca Aule Disponibili"));

        JPanel campiPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbAula = new JComboBox<>();
        cmbDocente = new JComboBox<>();
        cmbTipoAttivita = new JComboBox<>(TipoAttivita.values());
        txtDenominazione = new JTextField(18);
        txtData = new JTextField(10);
        txtData.setToolTipText("Formato AAAA-MM-GG (es. 2026-12-15)");
        txtOraInizio = new JTextField(6);
        txtOraInizio.setToolTipText("Formato HH:MM (es. 09:00)");
        txtOraFine = new JTextField(6);
        txtOraFine.setToolTipText("Formato HH:MM (es. 11:00)");

        chkRicorrente = new JCheckBox("Ripeti ogni settimana fino al (AAAA-MM-GG):");
        txtDataFineRicorrenza = new JTextField(10);
        txtDataFineRicorrenza.setEnabled(false);
        chkRicorrente.addActionListener(e -> {
            txtDataFineRicorrenza.setEnabled(chkRicorrente.isSelected());
            if (!chkRicorrente.isSelected()) {
                txtDataFineRicorrenza.setText("");
            }
        });

        // Riga 1: Aula, Docente
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        campiPanel.add(new JLabel("Aula*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.45;
        campiPanel.add(cmbAula, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Docente*:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; gbc.weightx = 0.55;
        campiPanel.add(cmbDocente, gbc);
        gbc.gridwidth = 1;

        // Riga 2: Tipo attività, Denominazione
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        campiPanel.add(new JLabel("Tipo attività*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25;
        campiPanel.add(cmbTipoAttivita, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Denominazione*:"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; gbc.weightx = 0.75;
        campiPanel.add(txtDenominazione, gbc);
        gbc.gridwidth = 1;

        // Riga 3: Data, Ora inizio, Ora fine
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Data (AAAA-MM-GG)*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.30;
        campiPanel.add(txtData, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        campiPanel.add(new JLabel("Ora inizio (HH:MM)*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25;
        campiPanel.add(txtOraInizio, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        campiPanel.add(new JLabel("Ora fine (HH:MM)*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.25;
        campiPanel.add(txtOraFine, gbc);

        // Riga 4: Ricorrenza settimanale
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 0;
        campiPanel.add(chkRicorrente, gbc);
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.weightx = 0.30;
        campiPanel.add(txtDataFineRicorrenza, gbc);
        gbc.gridwidth = 1;

        JPanel pulsantiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        JButton btnAuleDisponibili = new JButton("Aule disponibili");
        JButton btnPrenota = new JButton("Prenota");
        JButton btnPulisci = new JButton("Pulisci campi");

        btnAuleDisponibili.addActionListener(e -> gestisciRicercaAuleDisponibili());
        btnPrenota.addActionListener(e -> gestisciInserimentoPrenotazione());
        btnPulisci.addActionListener(e -> pulisciCampiForm());

        pulsantiPanel.add(btnAuleDisponibili);
        pulsantiPanel.add(btnPrenota);
        pulsantiPanel.add(btnPulisci);

        panel.add(campiPanel, BorderLayout.CENTER);
        panel.add(pulsantiPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creaPannelloFiltri() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Filtra Elenco Prenotazioni"));

        cmbFiltroAula = new JComboBox<>();
        cmbFiltroDocente = new JComboBox<>();

        cmbFiltroAula.addActionListener(e -> {
            if (!aggiornamentoComboInCorso) {
                aggiornaTabella();
            }
        });
        cmbFiltroDocente.addActionListener(e -> {
            if (!aggiornamentoComboInCorso) {
                aggiornaTabella();
            }
        });

        JButton btnMostraTutte = new JButton("Mostra tutte");
        btnMostraTutte.addActionListener(e -> {
            aggiornamentoComboInCorso = true;
            try {
                cmbFiltroAula.setSelectedIndex(0);
                cmbFiltroDocente.setSelectedIndex(0);
            } finally {
                aggiornamentoComboInCorso = false;
            }
            aggiornaTabella();
        });

        panel.add(new JLabel("Aula:"));
        panel.add(cmbFiltroAula);
        panel.add(new JLabel("Docente:"));
        panel.add(cmbFiltroDocente);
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

        tabellaPrenotazioni = new JTable(tableModel);
        tabellaPrenotazioni.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabellaPrenotazioni.getTableHeader().setReorderingAllowed(false);

        return new JScrollPane(tabellaPrenotazioni);
    }

    private JPanel creaPannelloAzioniCancellazione() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnCancellaSingola = new JButton("Cancella selezionata");
        JButton btnCancellaSerieFutura = new JButton("Cancella questa e le successive della serie");

        btnCancellaSingola.addActionListener(e -> gestisciCancellazioneSingola());
        btnCancellaSerieFutura.addActionListener(e -> gestisciCancellazioneSerieFutura());

        panel.add(btnCancellaSingola);
        panel.add(btnCancellaSerieFutura);
        return panel;
    }

    private void gestisciRicercaAuleDisponibili() {
        try {
            LocalDate data = leggiData(txtData.getText(), "Inserire una data valida nel formato AAAA-MM-GG (es. 2026-12-15).");
            LocalTime oraInizio = leggiOra(txtOraInizio.getText(), "Inserire un'ora di inizio valida nel formato HH:MM (es. 09:00).");
            LocalTime oraFine = leggiOra(txtOraFine.getText(), "Inserire un'ora di fine valida nel formato HH:MM (es. 11:00).");

            List<Aula> libere = segreteria.cercaAuleDisponibili(data, oraInizio, oraFine);
            if (libere.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nessuna aula disponibile per il " + data + " nella fascia " + oraInizio + "-" + oraFine + ".",
                        "Aule disponibili",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Aule disponibili il ").append(data)
              .append(" (").append(oraInizio).append(" - ").append(oraFine).append("):\n\n");
            for (Aula a : libere) {
                sb.append("• ").append(a.getCodice())
                  .append(" - ").append(a.getNome())
                  .append(" (Edificio ").append(a.getEdificio())
                  .append(", Piano ").append(a.getPiano())
                  .append(", Capienza: ").append(a.getCapienza()).append(" posti)\n");
            }

            JOptionPane.showMessageDialog(this,
                    sb.toString(),
                    "Aule disponibili (" + libere.size() + ")",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciInserimentoPrenotazione() {
        try {
            Aula aula = (Aula) cmbAula.getSelectedItem();
            Docente docente = (Docente) cmbDocente.getSelectedItem();
            TipoAttivita tipo = (TipoAttivita) cmbTipoAttivita.getSelectedItem();
            String denominazione = txtDenominazione.getText();
            LocalDate data = leggiData(txtData.getText(), "Inserire una data valida nel formato AAAA-MM-GG (es. 2026-12-15).");
            LocalTime oraInizio = leggiOra(txtOraInizio.getText(), "Inserire un'ora di inizio valida nel formato HH:MM (es. 09:00).");
            LocalTime oraFine = leggiOra(txtOraFine.getText(), "Inserire un'ora di fine valida nel formato HH:MM (es. 11:00).");

            if (!chkRicorrente.isSelected()) {
                segreteria.prenotaSingola(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
                aggiornaTabella();
                txtDenominazione.setText("");
                JOptionPane.showMessageDialog(this,
                        "Prenotazione singola registrata correttamente.",
                        "Prenotazione confermata",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                LocalDate dataFine = leggiData(
                        txtDataFineRicorrenza.getText(),
                        "Inserire una data di termine valida nel formato AAAA-MM-GG."
                );
                List<Prenotazione> create = segreteria.prenotaRicorrente(
                        aula, docente, tipo, denominazione, data, dataFine, oraInizio, oraFine
                );
                aggiornaTabella();
                txtDenominazione.setText("");
                JOptionPane.showMessageDialog(this,
                        "Serie ricorrente registrata correttamente (" + create.size() + " occorrenze create).",
                        "Prenotazione ricorrente confermata",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (AulaFlowException | IllegalArgumentException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciCancellazioneSingola() {
        int riga = tabellaPrenotazioni.getSelectedRow();
        if (riga < 0 || riga >= prenotazioniVisualizzate.size()) {
            mostraErrore("Selezionare una prenotazione dall'elenco prima di procedere con la cancellazione.");
            return;
        }

        Prenotazione selezionata = prenotazioniVisualizzate.get(riga);
        int conferma = JOptionPane.showConfirmDialog(
                this,
                "Confermi la cancellazione della singola prenotazione '" + selezionata.getDenominazione()
                + "' del " + selezionata.getData() + " (" + selezionata.getOraInizio() + "-" + selezionata.getOraFine() + ")?",
                "Conferma cancellazione",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (conferma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            segreteria.cancellaPrenotazioneSingola(selezionata.getId());
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Prenotazione cancellata correttamente.",
                    "Cancellazione completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private void gestisciCancellazioneSerieFutura() {
        int riga = tabellaPrenotazioni.getSelectedRow();
        if (riga < 0 || riga >= prenotazioniVisualizzate.size()) {
            mostraErrore("Selezionare una prenotazione dall'elenco prima di procedere con la cancellazione.");
            return;
        }

        Prenotazione selezionata = prenotazioniVisualizzate.get(riga);
        String messaggioConferma = selezionata.isRicorrente()
                ? "Confermi la cancellazione di questa occorrenza del " + selezionata.getData()
                  + " e di tutte le occorrenze successive della serie '" + selezionata.getDenominazione() + "'?"
                : "La prenotazione selezionata non appartiene a una serie ricorrente. Confermi comunque la sua cancellazione?";

        int conferma = JOptionPane.showConfirmDialog(
                this,
                messaggioConferma,
                "Conferma cancellazione serie futura",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (conferma != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            segreteria.cancellaSerieFutura(selezionata.getId());
            aggiornaTabella();
            JOptionPane.showMessageDialog(this,
                    "Operazione di cancellazione completata correttamente.",
                    "Cancellazione completata",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AulaFlowException ex) {
            mostraErrore(ex.getMessage());
        }
    }

    private LocalDate leggiData(String testo, String messaggioErrore) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new IllegalArgumentException(messaggioErrore);
        }
        try {
            return LocalDate.parse(testo.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(messaggioErrore);
        }
    }

    private LocalTime leggiOra(String testo, String messaggioErrore) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new IllegalArgumentException(messaggioErrore);
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(messaggioErrore);
        }
    }

    private void pulisciCampiForm() {
        txtDenominazione.setText("");
        txtData.setText("");
        txtOraInizio.setText("");
        txtOraFine.setText("");
        chkRicorrente.setSelected(false);
        txtDataFineRicorrenza.setText("");
        txtDataFineRicorrenza.setEnabled(false);
    }

    private void mostraErrore(String messaggio) {
        JOptionPane.showMessageDialog(this, messaggio, "Errore", JOptionPane.ERROR_MESSAGE);
    }
}