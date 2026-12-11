/**
 * @file MainFrame.java
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 *
 * Ospita il JTabbedPane con le tre aree operative (Aule, Docenti, Prenotazioni)
 * e coordina l'aggiornamento sincronizzato delle viste.
 * @author Gruppo 18 - Davide Galiano
 * @date 2026-30-11
 * @version 3.0
 */
package com.mycompany.aulaflow_gruppo_18.view;

import com.mycompany.aulaflow_gruppo_18.exception.AulaFlowException;
import com.mycompany.aulaflow_gruppo_18.persistence.ArchivioRepository;
import com.mycompany.aulaflow_gruppo_18.persistence.FileArchivioRepository;
import com.mycompany.aulaflow_gruppo_18.service.Segreteria;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * @brief Finestra principale dell'applicazione grafica Swing organizzata a schede (NFR1).
 */
public class MainFrame extends JFrame {

    private static final String PERCORSO_ARCHIVIO_DEFAULT = "data/aulaflow_archivio.dat";

    private static final Color COLORE_PRIMARIO_SCURO = new Color(30, 58, 138);
    private static final Color COLORE_PRIMARIO_ACCENTO = new Color(37, 99, 235);
    private static final Color COLORE_SFONDO_APP = new Color(244, 246, 249);
    private static final Color COLORE_BORDO = new Color(203, 213, 225);
    private static final Color COLORE_TESTO_MUTED = new Color(71, 85, 105);

    private final Segreteria segreteria;                ///< Facade per l'accesso alla logica applicativa.
    private final JTabbedPane tabbedPane;               ///< Contenitore a schede per le aree operative (NFR1).
    private final AulePanel aulePanel;                  ///< Pannello dedicato alla gestione aule (UC1, UC2).
    private final DocentiPanel docentiPanel;            ///< Pannello dedicato alla gestione docenti (UC3, UC4).
    private final PrenotazioniPanel prenotazioniPanel;  ///< Pannello dedicato alle prenotazioni (UC5-UC8).
    private JLabel lblRiepilogoStato;                   ///< Etichetta per il riepilogo dello stato nel footer.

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
        aggiornaBarraStato();
    }

    /**
     * @brief Aggiorna i dati visualizzati in tutti i pannelli dell'interfaccia.
     */
    public void aggiornaTutteLeViste() {
        aulePanel.aggiornaTabella();
        docentiPanel.aggiornaTabella();
        prenotazioniPanel.aggiornaComboBoxAnagrafiche();
        prenotazioniPanel.aggiornaTabella();
        aggiornaBarraStato();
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
        setMinimumSize(new Dimension(1020, 700));
        setPreferredSize(new Dimension(1140, 760));

        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(COLORE_SFONDO_APP);
        tabbedPane.setForeground(new Color(15, 23, 42));

        tabbedPane.addTab("  Gestione Aule  ", aulePanel);
        tabbedPane.addTab("  Gestione Docenti  ", docentiPanel);
        tabbedPane.addTab("  Prenotazioni  ", prenotazioniPanel);

        tabbedPane.addChangeListener(e -> aggiornaTutteLeViste());

        JPanel contenitoreCentrale = new JPanel(new BorderLayout());
        contenitoreCentrale.setBackground(COLORE_SFONDO_APP);
        contenitoreCentrale.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        contenitoreCentrale.add(tabbedPane, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        getContentPane().setBackground(COLORE_SFONDO_APP);
        add(creaHeader(), BorderLayout.NORTH);
        add(contenitoreCentrale, BorderLayout.CENTER);
        add(creaFooter(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel creaHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, COLORE_PRIMARIO_ACCENTO),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JPanel sinistra = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        sinistra.setOpaque(false);

        ImageIcon logoIcon = caricaLogo();
        if (logoIcon != null) {
            JLabel lblLogo = new JLabel(logoIcon);
            sinistra.add(lblLogo);

            JPanel separatore = new JPanel();
            separatore.setPreferredSize(new Dimension(1, 38));
            separatore.setBackground(COLORE_BORDO);
            sinistra.add(separatore);

            JLabel lblDescrizione = new JLabel("Gestione e Prenotazione Aule Universitarie");
            lblDescrizione.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblDescrizione.setForeground(COLORE_TESTO_MUTED);
            sinistra.add(lblDescrizione);
        } else {
            JPanel titoliFallback = new JPanel();
            titoliFallback.setOpaque(false);
            titoliFallback.setLayout(new BoxLayout(titoliFallback, BoxLayout.Y_AXIS));

            JLabel lblTitolo = new JLabel("AulaFlow — Gruppo 18");
            lblTitolo.setFont(new Font("Segoe UI", Font.BOLD, 21));
            lblTitolo.setForeground(COLORE_PRIMARIO_SCURO);

            JLabel lblSottotitolo = new JLabel("Sistema di Gestione e Prenotazione Aule Universitarie");
            lblSottotitolo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblSottotitolo.setForeground(COLORE_TESTO_MUTED);

            titoliFallback.add(lblTitolo);
            titoliFallback.add(Box.createVerticalStrut(2));
            titoliFallback.add(lblSottotitolo);
            sinistra.add(titoliFallback);
        }

        JLabel lblBadge = new JLabel("Archivio locale attivo");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBadge.setForeground(COLORE_PRIMARIO_SCURO);
        lblBadge.setOpaque(true);
        lblBadge.setBackground(new Color(239, 246, 255));
        lblBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253), 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        JPanel destra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        destra.setOpaque(false);
        destra.add(lblBadge);

        header.add(sinistra, BorderLayout.WEST);
        header.add(destra, BorderLayout.EAST);
        return header;
    }

    private JPanel creaFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLORE_BORDO),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));

        JLabel lblInfo = new JLabel("Gruppo 18 — Università degli Studi di Salerno");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(COLORE_TESTO_MUTED);

        lblRiepilogoStato = new JLabel();
        lblRiepilogoStato.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRiepilogoStato.setForeground(COLORE_PRIMARIO_SCURO);

        footer.add(lblInfo, BorderLayout.WEST);
        footer.add(lblRiepilogoStato, BorderLayout.EAST);
        return footer;
    }

    private void aggiornaBarraStato() {
        if (lblRiepilogoStato != null) {
            int numAule = segreteria.getAule().size();
            int numDocenti = segreteria.getDocenti().size();
            int numPrenotazioni = segreteria.getPrenotazioni(null, null).size();
            lblRiepilogoStato.setText(
                    "Aule registrate: " + numAule
                    + "   |   Docenti registrati: " + numDocenti
                    + "   |   Prenotazioni attive: " + numPrenotazioni
            );
        }
    }

    private ImageIcon caricaLogo() {
        String[] percorsi = {
            "data/logo.png",
            "logo.png",
            "src/main/resources/logo.png",
            "src/main/resources/com/mycompany/aulaflow_gruppo_18/view/logo.png"
        };
        for (String p : percorsi) {
            File f = new File(p);
            if (f.exists() && f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        return ridimensionaLogoProporzionale(img, 56);
                    }
                } catch (Exception ignored) {
                    // Fallback silenzioso
                }
            }
        }
        try {
            URL url = getClass().getResource("/logo.png");
            if (url != null) {
                BufferedImage img = ImageIO.read(url);
                if (img != null) {
                    return ridimensionaLogoProporzionale(img, 56);
                }
            }
        } catch (Exception ignored) {
            // Fallback silenzioso
        }
        return null;
    }

    private ImageIcon ridimensionaLogoProporzionale(BufferedImage source, int altezzaTarget) {
        BufferedImage ritagliata = ritagliaBordiBianchi(source);
        int larghezzaTarget = (int) Math.round(
                ((double) ritagliata.getWidth() / ritagliata.getHeight()) * altezzaTarget
        );
        Image scalata = ritagliata.getScaledInstance(larghezzaTarget, altezzaTarget, Image.SCALE_SMOOTH);
        return new ImageIcon(scalata);
    }

    private BufferedImage ritagliaBordiBianchi(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Esclude l'eventuale marchio nell'angolo inferiore destro
                if (x > width * 0.88 && y > height * 0.88) {
                    continue;
                }
                int rgb = source.getRGB(x, y);
                int alpha = (rgb >> 24) & 0xff;
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                if (alpha > 20 && (r < 245 || g < 245 || b < 245)) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            return source;
        }
        return source.getSubimage(minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }
}
