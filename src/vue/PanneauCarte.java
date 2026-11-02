package vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.GraphicElement;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.swingViewer.DefaultView;
import org.graphstream.ui.view.Camera;
import org.graphstream.ui.view.util.DefaultMouseManager;

/**
 * Panneau Swing responsable de l'affichage interactif d'un graphe de centres
 * (maternités, blocs opératoires, centres de nutrition) à l'aide de
 * GraphStream.
 *
 * Ce panneau gère le rendu du graphe, la sélection d'un centre par clic droit
 * (avec mise en évidence du nœud sélectionné et ouverture d'une fenêtre
 * d'informations), ainsi que le zoom à la molette de la souris centré sur la
 * position du curseur.
 *
 * @author Ewen Fournier (Affichage Graphe et Zoom), Noe Robert (Ecouteur et
 * interaction avec les Noeuds)
 */
public class PanneauCarte extends JPanel {

    private static final double FACTEUR_ZOOM = 0.15;
    private static final double ZOOM_MIN = 0.01;
    private static final double ZOOM_MAX = 10.0;

    private Component vueGrapheCourante;
    private DefaultView vueParDefaut;
    private SingleGraph grapheCourant;
    private String noeudSelectionne = null;

    /**
     * Crée un panneau carte vide prêt à accueillir un graphe.
     */
    public PanneauCarte() {
        this.setLayout(new BorderLayout());
    }

    /**
     * Affiche le graphe donné dans le panneau carte. Remplace le graphe
     * précédemment affiché s'il y en avait un.
     *
     * @param graphe le graphe à afficher
     */
    public void afficherGraphe(SingleGraph graphe) {
        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

        this.grapheCourant = graphe;
        if (vueGrapheCourante != null) {
            this.remove(vueGrapheCourante);
        }

        graphe.setAttribute("ui.stylesheet", "url('style/style.css')");

        Viewer viewer = new Viewer(graphe, Viewer.ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
        viewer.enableAutoLayout();

        vueParDefaut = (DefaultView) viewer.addDefaultView(false);
        this.vueGrapheCourante = vueParDefaut;

        vueParDefaut.setMouseManager(new DefaultMouseManager());

        this.add(this.vueParDefaut, BorderLayout.CENTER);

        this.revalidate();
        this.repaint();
        initEcouteurCentres();
        initZoom();
    }

    /**
     * Initialise l'écouteur de souris permettant de sélectionner un centre par
     * clic droit sur le graphe.
     *
     * Lorsque l'utilisateur effectue un clic droit sur un nœud du graphe, ce
     * nœud devient le nœud sélectionné : son apparence est modifiée et la
     * fenêtre d'informations du centre correspondant est ouverte.
     */
    private void initEcouteurCentres() {
        vueParDefaut.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    GraphicElement element = vueParDefaut.findNodeOrSpriteAt(e.getX(), e.getY());
                    if (element != null) {
                        noeudSelectionne = element.getId();
                        grossirNoeud(noeudSelectionne);
                        afficherInfosNoeud(noeudSelectionne);
                    }
                }
            }
        });
    }

    /**
     * Modifie l'apparence du nœud spécifié pour le mettre en évidence sur le
     * graphe affiché.
     *
     * @param idNoeud l'identifiant du nœud à mettre en évidence
     */
    private void grossirNoeud(String idNoeud) {
        if (grapheCourant != null && idNoeud != null) {
            grapheCourant.getNode(idNoeud).setAttribute("ui.class", "important");
        }
    }

    /**
     * Réinitialise l'apparence du nœud actuellement sélectionné et efface la
     * sélection courante.
     */
    public void reinitialiserNoeud() {
        if (grapheCourant != null && noeudSelectionne != null) {
            grapheCourant.getNode(noeudSelectionne).removeAttribute("ui.class");

            if (vueParDefaut != null) {
                vueParDefaut.repaint();
            }

            noeudSelectionne = null;
        }
    }

    /**
     * Ouvre la fenêtre d'informations détaillées pour le centre correspondant
     * au nœud spécifié.
     *
     * La fenêtre parente nécessaire à l'ouverture du dialogue est recherchée
     * dynamiquement à partir de la fenêtre ancêtre de ce panneau ; aucune
     * fenêtre n'est ouverte si cet ancêtre n'est pas un  JFrame.
     *
     * @param idNoeud l'identifiant du nœud cliqué dont les informations doivent
     * être affichées
     */
    private void afficherInfosNoeud(String idNoeud) {
        Window fenParent = SwingUtilities.getWindowAncestor(this);
        if (fenParent instanceof JFrame jFrame) {
            new InterfaceInfosCentre(jFrame, grapheCourant, idNoeud, this);
        }
    }

    /**
     * Initialise l'écouteur de la molette de la souris permettant de zoomer ou
     * dézoomer sur le graphe.
     *
     * Le zoom est centré sur la position du curseur au moment du défilement :
     * la vue est recalculée afin que le point sous le curseur reste fixe à
     * l'écran pendant le zoom. Le niveau de zoom appliqué est borné entre
     *  ZOOM_MIN et ZOOM_MAX.
     */
    private void initZoom() {
        vueParDefaut.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                Camera camera = vueParDefaut.getCamera();
                double ancienZoom = camera.getViewPercent();
                Point3 pivot = camera.transformPxToGu(e.getX(), e.getY());

                double nouveauZoom;
                if (e.getWheelRotation() < 0) {
                    nouveauZoom = ancienZoom * (1.0 - FACTEUR_ZOOM);
                } else {
                    nouveauZoom = ancienZoom * (1.0 + FACTEUR_ZOOM);
                }

                nouveauZoom = Math.max(ZOOM_MIN, Math.min(ZOOM_MAX, nouveauZoom));
                camera.setViewPercent(nouveauZoom);

                Point3 centre = camera.getViewCenter();
                double ratio = nouveauZoom / ancienZoom;
                camera.setViewCenter(
                        pivot.x + (centre.x - pivot.x) * ratio,
                        pivot.y + (centre.y - pivot.y) * ratio,
                        centre.z
                );
            }
        });
    }
}
