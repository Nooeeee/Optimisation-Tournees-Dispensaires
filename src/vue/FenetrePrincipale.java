package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modele.CalculItineraire;
import modele.Graphe;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Fenêtre principale de l'application "MedLink". Assemble les différents
 * composants de l'interface (barre de menu, barre horizontale de statistiques,
 * barre verticale de contrôles, panneau d'affichage du graphe) et fait le lien
 * entre eux : chargement d'un graphe (aléatoire ou depuis un fichier CSV), mise
 * à jour de l'affichage lors d'un changement de graphe, et actions globales
 * (filtrage des arêtes/nœuds, coloration des chemins dangereux,
 * réinitialisation de l'affichage).
 *
 * @author Ewen Fournier
 */
public class FenetrePrincipale extends JFrame {

    private JPanel panneauPrincipal;
    private BarreHorizontale barreHorizontale;
    private BarreVerticale barreVerticale;
    private PanneauCarte panneauCarte;
    private JMenuBar barreMenu;
    private JMenu chargementGraphe;
    private JMenuItem jmiGrapheAleatoire;
    private JMenuItem jmiGrapheCSV;
    private JMenuItem jmiExit;
    private JMenu affichage;
    private JMenuItem jmiReinitialiser;
    private JMenuItem jmiReinitialisationAffichage;

    private SingleGraph grapheCourant;

    /**
     * Crée et affiche la fenêtre principale de l'application. Initialise un
     * graphe aléatoire de 10 sommets au démarrage.
     */
    public FenetrePrincipale() {
        super("MedLink");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.setSize(new Dimension(1024, 720));
        this.setResizable(false);
        System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

        initComposants();
        initEcouteurMenu();
        this.setContentPane(panneauPrincipal);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    /**
     * Crée et assemble l'ensemble des composants graphiques de la fenêtre : la
     * barre de menu (chargement de graphe, options d'affichage, quitter), et
     * les trois zones principales (barre horizontale, barre verticale, panneau
     * carte), avec un graphe aléatoire de 10 sommets affiché par défaut.
     */
    private void initComposants() {

        barreMenu = new JMenuBar();
        chargementGraphe = new JMenu("Chargement Carte");
        jmiGrapheAleatoire = new JMenuItem("Générer un Graphe Aléatoire");
        jmiGrapheCSV = new JMenuItem("Importer un Graphe depuis un CSV");
        chargementGraphe.add(jmiGrapheCSV);
        chargementGraphe.add(jmiGrapheAleatoire);
        barreMenu.add(chargementGraphe);
        affichage = new JMenu("Affichage");
        jmiReinitialiser = new JMenuItem("Réinitialiser les arêtes");
        affichage.add(jmiReinitialiser);
        barreMenu.add(affichage);
        jmiExit = new JMenuItem("Quitter");
        barreMenu.add(jmiExit);
        jmiReinitialisationAffichage = new JMenuItem("Réinitialiser l'affichage");
        affichage.add(jmiReinitialisationAffichage);
        this.setJMenuBar(barreMenu);

        panneauPrincipal = new JPanel();
        panneauPrincipal.setLayout(new BorderLayout());
        panneauPrincipal.setBackground(Color.decode("#50654d"));

        barreHorizontale = new BarreHorizontale(grapheCourant);
        barreVerticale = new BarreVerticale(this);
        panneauCarte = new PanneauCarte();
        grapheCourant = Graphe.aleatoire(10);
        grapheCourant.setAttribute("nomFichier", "GrapheAleatoire_Defaut");
        barreHorizontale.affichageStat(grapheCourant);
        panneauCarte.afficherGraphe(grapheCourant);
        barreVerticale.remplirCombo();

        panneauPrincipal.add(barreHorizontale, BorderLayout.NORTH);
        panneauPrincipal.add(barreVerticale, BorderLayout.WEST);
        panneauPrincipal.add(panneauCarte, BorderLayout.CENTER);
    }

    /**
     * Remplace le graphe courant et met à jour tous les composants de
     * l'interface.
     *
     * @param graphe le nouveau graphe à afficher
     */
    public void changerGraphe(SingleGraph graphe) {
        panneauCarte.afficherGraphe(graphe);
        this.grapheCourant = graphe;
        barreVerticale.resetCombo();
        barreVerticale.remplirCombo();
        barreVerticale.resetCheckbox();
        barreHorizontale.affichageStat(graphe);
        graphe.setAttribute("ui.stylesheet", "url('style/style.css')");
    }

    /**
     * Attache à chaque élément de la barre de menu son écouteur d'événement :
     *
     *  jmiGrapheCSV : ouvre un sélecteur de fichier et charge le
     * graphe depuis le fichier CSV choisi (affiche une erreur si le fichier
     * n'est pas au format .csv)
     *  jmiGrapheAleatoire : demande un nombre de sommets et génère
     * un nouveau graphe aléatoire (affiche une erreur si la saisie n'est pas un
     * entier valide)
     *  jmiReinitialiser : réinitialise les couleurs des arêtes du
     * graphe courant
     *  jmiExit : ferme l'application
     *  jmiReinitialisationAffichage : retire les étiquettes des
     * arêtes, réaffiche tous les centres masqués, et réinitialise les boutons
     * radio et cases à cocher de la barre verticale
     *
     */
    private void initEcouteurMenu() {
        jmiGrapheCSV.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser jfcCSV = new JFileChooser("./src/data/");
                jfcCSV.showOpenDialog(null);
                File fichierSelectionne = jfcCSV.getSelectedFile();
                if (fichierSelectionne != null) {
                    String chemin = fichierSelectionne.getPath();
                    if (chemin.toLowerCase().endsWith(".csv")) {
                        SingleGraph graphe = Graphe.depuisFichierCSV(chemin);
                        
                        String nomGraphe = fichierSelectionne.getName().replace(".csv", "");
                        graphe.setAttribute("nomFichier", nomGraphe);
                        
                        FenetrePrincipale.this.changerGraphe(graphe);
                    } else {
                        JOptionPane.showMessageDialog(FenetrePrincipale.this, "ERREUR : Le fichier sélectionné doit être au format .CSV", "ERREUR", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        jmiGrapheAleatoire.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nbSommets = JOptionPane.showInputDialog(null, "Entrez le nombre de sommet de votre choix", "Génération de Graphe Aléatoire", JOptionPane.QUESTION_MESSAGE);
                if (nbSommets != null) {
                    try {
                        int nombreSommets = Integer.parseInt(nbSommets);
                        if (nombreSommets > 1) {
                            SingleGraph grapheAleatoire = Graphe.aleatoire(nombreSommets);
                            
                            grapheAleatoire.setAttribute("nomFichier", "GrapheAleatoire_" + nombreSommets);
                            
                            FenetrePrincipale.this.changerGraphe(grapheAleatoire);
                        }
                    } catch (NumberFormatException nfe) {
                        JOptionPane.showMessageDialog(FenetrePrincipale.this, "ERREUR : Le nombre de sommet doit être un entier", "ERREUR", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        jmiReinitialiser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (grapheCourant != null) {
                    CalculItineraire calcItineraire = new CalculItineraire(grapheCourant);
                    calcItineraire.reinitialiserCouleursAretes();
                }
            }
        });
        jmiExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                FenetrePrincipale.this.dispose();
                System.exit(0);
            }
        });
        jmiReinitialisationAffichage.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (grapheCourant != null) {
                    // Enlève les étiquettes des arêtes
                    for (Edge arete : grapheCourant.getEachEdge()) {
                        arete.setAttribute("ui.label", "");
                    }
                    // Réaffiche tous les nœuds masqués
                    filtrerCentres("Maternité", true);
                    filtrerCentres("Bloc Opératoire", true);
                    filtrerCentres("Centre de Nutrition", true);
                }
                // Décoche les radios, recoche les checkboxes
                barreVerticale.resetRadioEtCheckbox();
            }
        });
    }

    /**
     * Retourne le graphe actuellement affiché.
     *
     * @return le graphe courant
     */
    public SingleGraph grapheCourant() {
        return grapheCourant;
    }

    /**
     * Affiche la valeur d'un attribut sur chaque arête du graphe.
     *
     * @param filtre l'attribut à afficher ("Duree", "Distance" ou "Fiabilite")
     * @param graphe le graphe dont les arêtes sont à étiqueter
     */
    public static void filtreAretes(String filtre, SingleGraph graphe) {
        for (Edge arete : graphe.getEachEdge()) {
            arete.setAttribute("ui.label", "" + arete.getAttribute(filtre));
        }

    }

    /**
     * Colorie les arêtes selon leur fiabilité par rapport à un seuil. Les
     * arêtes au-dessus du seuil sont affichées en rouge, les autres en vert.
     *
     * @param seuil la valeur seuil de fiabilité (entre 0 et 100)
     * @param graphe le graphe dont les arêtes sont à colorier
     */
    public void colorationCheminDanger(double seuil, SingleGraph graphe) {
        for (Edge arete : graphe.getEachEdge()) {
            double fiabilite = arete.getAttribute("Fiabilite");
            if (fiabilite >= seuil) {
                arete.setAttribute("ui.style", "fill-color: #FF4821;");
            } else {
                arete.setAttribute("ui.style", "fill-color: #2a9d8f;");
            }
        }
    }

    /**
     * Affiche ou masque les nœuds d'un type donné sur le graphe courant.
     *
     * @param type le type de centre ("Maternité", "Bloc Opératoire" ou "Centre
     * de Nutrition")
     * @param visible true pour afficher, false pour masquer
     */
    public void filtrerCentres(String type, boolean visible) {
        for (Node noeud : grapheCourant.getEachNode()) {
            if (type.equals(noeud.getAttribute("Type"))) {
                if (visible) {
                    noeud.setAttribute("ui.style", "size: 30px; text-visibility-mode: normal;");
                } else {
                    noeud.setAttribute("ui.style", "size: 0px; text-visibility-mode: hidden;");
                }
            }
        }

    }
}
