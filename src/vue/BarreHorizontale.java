package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modele.Graphe;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Composant graphique Swing représentant la barre horizontale affichée en haut
 * de l'application. Affiche le logo du projet à gauche, et à droite un
 * récapitulatif du nombre de centres par type (Maternité, Bloc Opératoire,
 * Centre de Nutrition) ainsi que le total, calculés à partir du graphe courant.
 *
 * @author Ewen Fournier
 */
public class BarreHorizontale extends JPanel {

    private JLabel lblLogo;
    private JLabel lblMaternite;
    private JLabel lblBloc;
    private JLabel lblNutri;
    private JLabel lblTotal;

    /**
     * Crée la barre horizontale et affiche les statistiques du graphe fourni.
     *
     * @param graphe le graphe dont on affiche les compteurs (peut être null)
     */
    public BarreHorizontale(SingleGraph graphe) {

        this.setPreferredSize(new Dimension(1440, 35));
        this.setBackground(Color.decode("#FFFFFF"));
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.decode("#C8D8E8")));
        this.setLayout(new BorderLayout());

        lblLogo = new JLabel(new ImageIcon(getClass().getResource("/img/logo.png")));
        lblLogo.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        this.add(lblLogo, BorderLayout.WEST);

        JPanel panelStats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));

        lblMaternite = new JLabel("");
        lblBloc = new JLabel("");
        lblNutri = new JLabel("");
        lblTotal = new JLabel("");

        panelStats.add(lblMaternite);
        panelStats.add(lblBloc);
        panelStats.add(lblNutri);
        panelStats.add(lblTotal);

        panelStats.setBackground(Color.decode("#FFFFFF"));
        this.add(panelStats, BorderLayout.EAST);

        style();
        affichageStat(graphe);
    }

    /**
     * Met à jour les compteurs affichés selon le graphe courant.
     *
     * @param graphe le graphe à analyser (ignoré si null)
     */
    public void affichageStat(SingleGraph graphe) {
        if (graphe != null) {
            int[] compteur = Graphe.mettreAJourCompteurs(graphe);
            lblMaternite.setText("🚼 Maternité : " + compteur[0]);
            lblBloc.setText("✂ Bloc Opératoire : " + compteur[1]);
            lblNutri.setText("🍎 Centre de Nutrition : " + compteur[2]);
            lblTotal.setText("Total : " + (compteur[0] + compteur[1] + compteur[2]));
        }
    }

    /**
     * Applique une couleur distincte à chaque label de statistique, en
     * cohérence avec la couleur associée à chaque type de centre dans le reste
     * de l'application (rose pour Maternité, vert pour Centre de Nutrition,
     * rouge pour Bloc Opératoire).
     */
    private void style() {
        lblMaternite.setForeground(new Color(214, 64, 128));
        lblNutri.setForeground(new Color(30, 158, 94));
        lblBloc.setForeground(new Color(212, 48, 48));
    }
}
