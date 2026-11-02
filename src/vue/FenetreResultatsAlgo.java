package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/**
 * Boîte de dialogue modale affichant le résultat d'un algorithme de tournée :
 * son titre, la durée totale calculée, et le détail du ou des itinéraires (un
 * par camion) dans une zone de texte défilante.
 *
 * @author Ewen Fournier
 */
public class FenetreResultatsAlgo extends JDialog {

    private static final Color COULEUR_PRINCIPALE = Color.decode("#376ED3");
    private static final Color COULEUR_FOND = Color.WHITE;

    private String titreAlgo;
    private String chemin;
    private String duree;

    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel bodyPanel;
    private JPanel footerPanel;
    private JLabel lblTitre;
    private JLabel lblDuree;
    private JLabel lblChemin;
    private JTextArea zoneTexte;
    private JScrollPane scrollPane;
    private JButton btnFermer;

    /**
     * Crée la fenêtre d'affichage des résultats d'une tournée.
     *
     * @param parent la fenêtre parente
     * @param titreAlgo le nom de l'algorithme utilisé
     * @param chemin l'itinéraire formaté à afficher
     * @param duree la durée totale de la tournée
     */
    public FenetreResultatsAlgo(JFrame parent, String titreAlgo, String chemin, String duree) {
        super(parent, "Résultats de l'Algorithme", true);
        this.titreAlgo = titreAlgo;
        this.chemin = chemin;
        this.duree = duree;

        initComposants();
        initEcouteurs();

        this.setSize(500, 450);
        this.setLocationRelativeTo(parent);
        this.setResizable(true);
    }

    /**
     * Crée et positionne les composants graphiques de la fenêtre : un en-tête
     * affichant le titre de l'algorithme, un corps présentant la durée totale
     * et le détail des itinéraires dans une zone de texte non éditable avec
     * retour à la ligne automatique, et un pied de page avec le bouton
     * "Fermer".
     */
    private void initComposants() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COULEUR_FOND);

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COULEUR_PRINCIPALE);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setBackground(COULEUR_FOND);
        bodyPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerPanel.setBackground(COULEUR_FOND);
        footerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        lblTitre = new JLabel(titreAlgo);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitre.setForeground(COULEUR_FOND);

        lblDuree = new JLabel("Durée totale : " + duree);
        lblDuree.setFont(new Font("Arial", Font.BOLD, 16));

        lblChemin = new JLabel("Itinéraire(s) :");
        lblChemin.setFont(new Font("Arial", Font.BOLD, 16));

        zoneTexte = new JTextArea(chemin);
        zoneTexte.setFont(new Font("Arial", Font.PLAIN, 14));
        zoneTexte.setEditable(false);
        zoneTexte.setBackground(COULEUR_FOND);
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);

        scrollPane = new JScrollPane(zoneTexte);
        scrollPane.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnFermer = new JButton("Fermer");
        btnFermer.setBackground(COULEUR_PRINCIPALE);
        btnFermer.setForeground(COULEUR_FOND);

        headerPanel.add(lblTitre, BorderLayout.WEST);

        bodyPanel.add(lblDuree);
        bodyPanel.add(Box.createVerticalStrut(20));
        bodyPanel.add(lblChemin);
        bodyPanel.add(Box.createVerticalStrut(10));
        bodyPanel.add(scrollPane);

        footerPanel.add(btnFermer);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(bodyPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        this.setContentPane(mainPanel);
    }

    /**
     * Attache au bouton "Fermer" l'écouteur qui ferme la fenêtre.
     */
    private void initEcouteurs() {
        btnFermer.addActionListener(e -> dispose());
    }
}
