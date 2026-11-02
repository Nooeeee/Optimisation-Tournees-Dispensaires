package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Boîte de dialogue non modale affichant la légende des deux itinéraires
 * calculés entre deux sommets : le chemin le plus court en durée (carré jaune)
 * et le chemin le plus fiable en durée estimée (carré vert), avec leur durée
 * respective.
 *
 * @author Ewen Fournier
 */
public class FenetreLegendeItineraire extends JDialog {

    private static final Color COULEUR_RAPIDE = Color.decode("#FFD700");
    private static final Color COULEUR_SURE = Color.decode("#2ECC71");
    private static final Color COULEUR_FOND = Color.WHITE;
    private static final Color COULEUR_BORDURE = Color.decode("#C8D8E8");

    /**
     * Crée et positionne la fenêtre de légende des itinéraires calculés.
     *
     * @param parent la fenêtre parente
     * @param depart l'identifiant du sommet de départ
     * @param arrivee l'identifiant du sommet d'arrivée
     * @param dureeCourt durée en minutes du chemin le plus court
     * @param dureeSure durée en minutes du chemin le plus fiable
     */
    public FenetreLegendeItineraire(JFrame parent, String depart, String arrivee,
            double dureeCourt, double dureeSure) {
        super(parent, "Résultats itinéraire", false); // false = non-modal
        initComposants(depart, arrivee, dureeCourt, dureeSure);
        this.pack();
        // Positionne la fenêtre en haut à droite de la fenêtre parente
        this.setLocation(
                parent.getX() + parent.getWidth() - this.getWidth() - 20,
                parent.getY() + 60
        );
        this.setResizable(false);
    }

    /**
     * Crée et positionne les composants graphiques de la fenêtre : un en-tête
     * affichant le trajet départ → arrivée, puis deux lignes de légende (une
     * par type de chemin) associant un carré de couleur, un libellé et la durée
     * correspondante.
     *
     * @param depart l'identifiant du sommet de départ
     * @param arrivee l'identifiant du sommet d'arrivée
     * @param dureeCourt durée en minutes du chemin le plus court
     * @param dureeSure durée en minutes du chemin le plus fiable
     */
    private void initComposants(String depart, String arrivee, double dureeCourt, double dureeSure) {
        JPanel panneauPrincipal = new JPanel(new BorderLayout());
        panneauPrincipal.setBackground(COULEUR_FOND);
        panneauPrincipal.setBorder(BorderFactory.createLineBorder(COULEUR_BORDURE, 1));

        // En-tête
        JPanel panneauEnTete = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panneauEnTete.setBackground(Color.decode("#376ED3"));
        JLabel lblTitre = new JLabel(depart + "  →  " + arrivee);
        lblTitre.setFont(new Font("Arial", Font.BOLD, 13));
        lblTitre.setForeground(COULEUR_FOND);
        panneauEnTete.add(lblTitre);
        panneauPrincipal.add(panneauEnTete, BorderLayout.NORTH);

        // Corps avec les deux lignes de résultats
        JPanel panneauCorps = new JPanel(new GridBagLayout());
        panneauCorps.setBackground(COULEUR_FOND);
        panneauCorps.setBorder(new EmptyBorder(12, 15, 12, 15));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;

        // Ligne 1 : chemin le plus court (jaune)
        gc.gridx = 0;
        gc.gridy = 0;
        panneauCorps.add(creerCarreCouleur(COULEUR_RAPIDE), gc);

        gc.gridx = 1;
        JLabel lblRapide = new JLabel("Plus court (durée)");
        lblRapide.setFont(new Font("Arial", Font.PLAIN, 12));
        panneauCorps.add(lblRapide, gc);

        gc.gridx = 2;
        JLabel lblDureeCourt = new JLabel(dureeCourt + " min");
        lblDureeCourt.setFont(new Font("Arial", Font.BOLD, 12));
        panneauCorps.add(lblDureeCourt, gc);

        // Ligne 2 : chemin le plus fiable (vert)
        gc.gridx = 0;
        gc.gridy = 1;
        panneauCorps.add(creerCarreCouleur(COULEUR_SURE), gc);

        gc.gridx = 1;
        JLabel lblSure = new JLabel("Plus fiable (durée estimée)");
        lblSure.setFont(new Font("Arial", Font.PLAIN, 12));
        panneauCorps.add(lblSure, gc);

        gc.gridx = 2;
        JLabel lblDureeSure = new JLabel(dureeSure + " min");
        lblDureeSure.setFont(new Font("Arial", Font.BOLD, 12));
        panneauCorps.add(lblDureeSure, gc);

        panneauPrincipal.add(panneauCorps, BorderLayout.CENTER);
        this.setContentPane(panneauPrincipal);
    }

    /**
     * Crée un petit carré coloré (pastille) utilisé comme repère visuel dans la
     * légende, avec une bordure légèrement plus foncée que la couleur de fond.
     *
     * @param couleur la couleur de remplissage du carré
     * @return le panneau représentant la pastille colorée
     */
    private JPanel creerCarreCouleur(Color couleur) {
        JPanel carre = new JPanel();
        carre.setBackground(couleur);
        carre.setPreferredSize(new Dimension(14, 14));
        carre.setBorder(BorderFactory.createLineBorder(couleur.darker(), 1));
        return carre;
    }
}
