package vue;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modele.CalculItineraire;
import modele.InfosTrajet;
import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Boîte de dialogue affichant les informations détaillées d'un centre
 * (maternité, bloc opératoire ou centre de nutrition) sélectionné sur la carte.
 *
 * Cette fenêtre présente le type du centre, les centres les plus proches en
 * temps de trajet, ainsi que des tableaux récapitulant les distances et les
 * durées vers l'ensemble des autres centres du graphe. Elle se ferme via le
 * bouton "Fermer" ou la fermeture de la fenêtre, ce qui réinitialise le nœud
 * sélectionné sur le panneau de la carte.
 *
 * @author Noe Robert
 */
public class InterfaceInfosCentre extends JDialog {

    private static final String CHEMIN_IMG_MATERNITE = "src/vue/images/imgMater.png";
    private static final String CHEMIN_IMG_BLOC = "src/vue/images/imgBloc.png";
    private static final String CHEMIN_IMG_NUTRITION = "src/vue/images/imgNutri.png";

    private JPanel mainPanel;
    private PanneauCarte panneauCarte;

    private JButton btClose;

    private String idNoeud;
    private SingleGraph graphe;

    /**
     * Ouvre la fenêtre d'informations pour le centre sélectionné.
     *
     * @param fenParente la fenêtre parente de ce dialogue
     * @param graphe le graphe contenant les nœuds et arêtes
     * @param idNoeud l'identifiant du nœud cliqué
     * @param panneauCarte le panneau carte pour réinitialiser le nœud à la
     * fermeture
     */
    public InterfaceInfosCentre(JFrame fenParente, SingleGraph graphe, String idNoeud, PanneauCarte panneauCarte) {
        super(fenParente, "Informations centre n°" + idNoeud.split("S")[1], true);
        this.panneauCarte = panneauCarte;
        this.idNoeud = idNoeud;
        this.graphe = graphe;

        this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        initComposants();
        initListeners();

        this.pack();
        this.setLocationRelativeTo(fenParente);
        this.setVisible(true);
    }

    /**
     * Initialise les écouteurs d'événements de la fenêtre.
     *
     * Ajoute un écouteur sur la fermeture de la fenêtre (croix ou bouton
     * "Fermer") qui réinitialise le nœud sélectionné sur le panneau de la carte
     * avant de libérer les ressources du dialogue.
     */
    private void initListeners() {
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                panneauCarte.reinitialiserNoeud();
                dispose();
            }
        });

        btClose.addActionListener((ActionEvent e) -> {
            panneauCarte.reinitialiserNoeud();
            dispose();
        });
    }

    /**
     * Initialise l'ensemble des composants graphiques de la fenêtre.
     *
     * Construit le panneau principal contenant les informations du centre, les
     * centres les plus proches, les tableaux de distances/durées et le panneau
     * du bas, puis place ce panneau principal dans un  JScrollPane}
     * défini comme contenu du dialogue.
     */
    private void initComposants() {
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initTopPanel();
        initCentresProchesPanel();
        initPanelsCentres();
        initBottomPannel();

        JScrollPane scrollPrincipal = new JScrollPane(mainPanel);
        scrollPrincipal.setPreferredSize(new Dimension(770, 650)); // hauteur max fixe
        this.setContentPane(scrollPrincipal);
    }

    /**
     * Initialise le panneau affichant les informations du centre cliqué.
     *
     * Affiche l'identifiant et le type du centre sélectionné, ainsi qu'une
     * icône correspondant au type de centre (maternité, bloc opératoire ou
     * centre de nutrition) lorsque celle-ci est disponible.
     */
    private void initTopPanel() {
        String typeCentre = graphe.getNode(idNoeud).getAttribute("Type");

        GridBagConstraints gc = new GridBagConstraints();

        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(null, "Informations centre",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));

        JLabel lbID = new JLabel("Centre : " + idNoeud);
        lbID.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 5, 0);

        topPanel.add(lbID, gc);

        JLabel lbType = new JLabel("Type : " + typeCentre);
        lbType.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

        gc.gridy = 1;
        topPanel.add(lbType, gc);

        ImageIcon img = null;
        switch (typeCentre) {
            case "Maternité":
                img = new ImageIcon(CHEMIN_IMG_MATERNITE);
                break;
            case "Bloc Opératoire":
                img = new ImageIcon(CHEMIN_IMG_BLOC);
                break;
            case "Centre de Nutrition":
                img = new ImageIcon(CHEMIN_IMG_NUTRITION);
                break;
        }
        if (img != null) {
            Image imgOrigin = img.getImage();
            Image imgScaled = imgOrigin.getScaledInstance(60, 50, Image.SCALE_SMOOTH);
            img = new ImageIcon(imgScaled);

            lbType.setIcon(img);
            lbType.setIconTextGap(10);
            lbType.setHorizontalTextPosition(JLabel.LEFT);
        }

        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 15, 0);
        mainPanel.add(topPanel, gc);
    }

    /**
     * Initialise le panneau affichant les centres les plus proches en temps de
     * trajet depuis le centre sélectionné.
     *
     * Calcule, pour chaque type de centre (maternité, bloc opératoire et centre
     * de nutrition), le centre le plus proche en durée réelle ainsi qu'en durée
     * estimée, et affiche ces résultats sous forme de deux tableaux.
     */
    private void initCentresProchesPanel() {
        JPanel prochesPanel = new JPanel(new GridBagLayout());
        prochesPanel.setBorder(BorderFactory.createTitledBorder(null, "Centres les plus proches (en temps)",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));

        GridBagConstraints gc = new GridBagConstraints();

        Node sourceNode = graphe.getNode(idNoeud);
        CalculItineraire calculItineraire = new CalculItineraire(graphe);
        HashMap<String, InfosTrajet> infoProches = calculItineraire.centresProches(sourceNode);

        DefaultTableModel modelDuree = creerTableModel("Type", "Durée (min)");

        String[] types = {"Maternité", "Bloc Opératoire", "Centre de Nutrition"};

        for (String type : types) {
            if (infoProches.get(type) != null && infoProches.get(type).getCentreDuree() != null) {
                modelDuree.addRow(new Object[]{
                    type,
                    infoProches.get(type).getCentreDuree().getId(),
                    infoProches.get(type).getDureeMini()
                });
            } else {
                modelDuree.addRow(new Object[]{type, "-", "-"});
            }
        }

        JTable tableDuree = new JTable(modelDuree);
        tableDuree.setCellSelectionEnabled(false);
        ajusterLargeurColonnes(tableDuree);

        JScrollPane spCentresDuree = new JScrollPane(tableDuree);
        spCentresDuree.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        ajusterHauteurTableau(tableDuree, spCentresDuree);

        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        prochesPanel.add(spCentresDuree, gc);

        DefaultTableModel modelDureeEstim = creerTableModel("Type", "Durée estimée (min)");
        for (String type : types) {
            if (infoProches.get(type) != null && infoProches.get(type).getCentreDureeEstimee() != null) {
                modelDureeEstim.addRow(new Object[]{
                    type,
                    infoProches.get(type).getCentreDureeEstimee().getId(),
                    infoProches.get(type).getDureeEstimee()
                });
            } else {
                modelDureeEstim.addRow(new Object[]{type, "-", "-"});
            }
        }

        JTable tableDureeEstim = new JTable(modelDureeEstim);
        tableDureeEstim.setCellSelectionEnabled(false);
        ajusterLargeurColonnes(tableDureeEstim);

        JScrollPane spCentresDureeEstim = new JScrollPane(tableDureeEstim);
        spCentresDureeEstim.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        ajusterHauteurTableau(tableDureeEstim, spCentresDureeEstim);

        gc.gridy = 1;
        prochesPanel.add(spCentresDureeEstim, gc);

        gc.gridy = 1;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 15, 0);
        mainPanel.add(prochesPanel, gc);
    }

    /**
     * Initialise les panneaux affichant les distances et les durées entre le
     * centre sélectionné et l'ensemble des autres centres.
     *
     * Crée un panneau de tableaux pour les distances en kilomètres et un autre
     * pour les durées en minutes, puis les ajoute au panneau principal.
     */
    private void initPanelsCentres() {
        JPanel panelKm = creerPanelTableaux("Distance", "Distances avec les autres centres", "Distance (km)",
                new String[]{"Distances aux Maternités", "Distances aux Blocs Opératoires", "Distances aux Centres de Nutrition"});
        JPanel panelMin = creerPanelTableaux("Duree", "Durées vers les autres centres", "Durée (min)",
                new String[]{"Durées aux Maternités", "Durées aux Blocs Opératoires", "Durées aux Centres de Nutrition"});

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 15, 0);

        gc.gridy = 3;
        mainPanel.add(panelKm, gc);

        gc.gridy = 4;
        mainPanel.add(panelMin, gc);
    }

    /**
     * Initialise le panneau du bas contenant le bouton de fermeture.
     *
     * Crée le bouton "Fermer" aligné à droite et l'ajoute au panneau principal.
     */
    private void initBottomPannel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        btClose = new JButton("Fermer");
        btClose.setPreferredSize(new Dimension(100, 30));
        bottomPanel.add(btClose);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 5;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.BOTH;

        mainPanel.add(bottomPanel, gc);
    }

    /**
     * Crée un panneau contenant trois tableaux (un par type de centre)
     * présentant une mesure donnée (distance ou durée) vers les autres centres.
     *
     * @param unite l'unité de mesure utilisée pour le calcul (par exemple
     * "Distance" ou "Duree"), correspondant à l'attribut d'arête utilisé par
     * l'algorithme de Dijkstra
     * @param titrePanel le titre affiché en bordure du panneau retourné
     * @param titreColonne le titre de la colonne contenant la valeur mesurée
     * (distance ou durée) dans chaque tableau
     * @param titreTypes les titres des colonnes "type" pour chacun des trois
     * tableaux, dans l'ordre Maternité, Bloc Opératoire, Centre de Nutrition
     * @return le panneau contenant les trois tableaux, un pour chaque type de
     * centre
     */
    private JPanel creerPanelTableaux(String unite, String titrePanel, String titreColonne, String[] titreTypes) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(null, titrePanel,
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.TOP, new Font(Font.SANS_SERIF, Font.BOLD, 12)));

        HashMap<String, DefaultTableModel> models = initModels(unite, titreColonne, titreTypes);

        String[] types = {"Maternité", "Bloc Opératoire", "Centre de Nutrition"};
        Color[] couleurs = {new Color(210, 40, 125), new Color(60, 200, 40), new Color(40, 150, 200)};

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(0, 0, 2, 0);

        for (int i = 0; i < types.length; i++) {
            DefaultTableModel model = models.get(types[i]);
            if (model.getRowCount() == 0) {
                model.addRow(new Object[]{"Aucun centre", "-", "-"});
            }

            JTable table = new JTable(model);
            table.setCellSelectionEnabled(false);
            ajusterLargeurColonnes(table);
            colorerEnTete(table, couleurs[i]);

            JScrollPane sp = new JScrollPane(table);
            ajusterHauteurTableau(table, sp);

            gc.gridy = i;
            panel.add(sp, gc);
        }

        return panel;
    }

    /**
     * Crée un modèle de tableau non éditable avec trois colonnes : le type,
     * l'identifiant du centre et une valeur mesurée.
     *
     * @param titre le titre de la première colonne (type de centre, ex. :
     * "Maternités", "Bloc opératoires", "Centres de nutrition")
     * @param unite le titre de la troisième colonne, correspondant à l'unité de
     * la valeur mesurée (ex. : "Distance (km)", "Durée (min)")
     * @return le modèle de tableau créé, avec les colonnes "titre", "ID" et
     * "unite"
     */
    private DefaultTableModel creerTableModel(String titre, String unite) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.setColumnIdentifiers(new String[]{titre, "ID", unite});
        return model;
    }

    /**
     * Calcule, à l'aide de l'algorithme de Dijkstra, les valeurs (distances ou
     * durées) entre le centre sélectionné et tous les autres nœuds du graphe,
     * et construit un modèle de tableau par type de centre.
     *
     * @param unite l'attribut d'arête à utiliser comme poids par l'algorithme
     * de Dijkstra (par exemple "Distance" ou "Duree")
     * @param titreColonne le titre de la colonne contenant la valeur mesurée
     * dans chaque modèle de tableau
     * @param titreTypes les titres des colonnes "type" pour chacun des trois
     * modèles, dans l'ordre Maternité, Bloc Opératoire, Centre de Nutrition
     * @return une table associative reliant chaque type de centre ("Maternité",
     * "Bloc Opératoire", "Centre de Nutrition") à son modèle de tableau rempli
     * avec les valeurs calculées
     */
    private HashMap<String, DefaultTableModel> initModels(String unite, String titreColonne, String[] titreTypes) {
        HashMap<String, DefaultTableModel> models = new HashMap<>();

        models.put("Maternité", creerTableModel(titreTypes[0], titreColonne));
        models.put("Bloc Opératoire", creerTableModel(titreTypes[1], titreColonne));
        models.put("Centre de Nutrition", creerTableModel(titreTypes[2], titreColonne));

        Dijkstra algoDijkstra = new Dijkstra(Dijkstra.Element.EDGE, null, unite);
        algoDijkstra.init(graphe);
        algoDijkstra.setSource(graphe.getNode(idNoeud));
        algoDijkstra.compute();

        for (Node noeud : graphe.getEachNode()) {
            if (noeud.getId().equals(idNoeud)) {
                continue;
            }

            String type = noeud.getAttribute("Type");
            double valeur = algoDijkstra.getPathLength(noeud);

            if (type != null && models.containsKey(type)) {
                String valeurAffichee = "" + valeur;
                if (valeur == Double.POSITIVE_INFINITY || valeur == Double.MAX_VALUE) {
                    valeurAffichee = "Inaccessible";
                }
                models.get(type).addRow(new Object[]{"", noeud.getId(), valeurAffichee});
            }
        }
        algoDijkstra.clear();

        return models;
    }

    /**
     * Ajuste automatiquement la largeur des colonnes d'un tableau en fonction
     * de la largeur préférée de leur en-tête et de leur contenu.
     *
     * @param table le tableau dont les largeurs de colonnes doivent être
     * ajustées
     */
    private void ajusterLargeurColonnes(JTable table) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int col = 0; col < table.getColumnCount(); col++) {
            int maxLargeur = 0;

            Object valeurTitre = table.getColumnModel().getColumn(col).getHeaderValue();
            if (valeurTitre != null) {
                Component composantTitre = table.getTableHeader().getDefaultRenderer()
                        .getTableCellRendererComponent(table, valeurTitre, false, false, -1, col);
                maxLargeur = Math.max(maxLargeur, composantTitre.getPreferredSize().width);
            }

            for (int ligne = 0; ligne < table.getRowCount(); ligne++) {
                Component comp = table.prepareRenderer(table.getCellRenderer(ligne, col), ligne, col);
                maxLargeur = Math.max(maxLargeur, comp.getPreferredSize().width);
            }

            table.getColumnModel().getColumn(col).setPreferredWidth(maxLargeur + 20);
        }

        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    /**
     * Colore l'en-tête d'un tableau avec la couleur spécifiée et applique un
     * texte blanc en gras.
     *
     * @param table le tableau dont l'en-tête doit être coloré
     * @param couleur la couleur de fond à appliquer à l'en-tête du tableau
     */
    private void colorerEnTete(JTable table, Color couleur) {
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(couleur);
                label.setForeground(Color.white);
                label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                return label;
            }
        });
    }

    /**
     * Ajuste la hauteur préférée du  JScrollPane} contenant le tableau
     * afin qu'elle corresponde exactement à la hauteur de l'en-tête et de
     * toutes les lignes du tableau, évitant ainsi une barre de défilement
     * verticale inutile.
     *
     * @param table le tableau dont la hauteur sert de référence pour le calcul
     * @param sp le  JScrollPane} contenant le tableau, dont la hauteur
     * préférée sera modifiée
     */
    private void ajusterHauteurTableau(JTable table, JScrollPane sp) {
        int hauteurTitres = table.getTableHeader().getPreferredSize().height;
        int hauteurLignes = table.getRowHeight() * table.getRowCount();
        sp.setPreferredSize(new Dimension(sp.getPreferredSize().width, hauteurTitres + hauteurLignes + 3));
    }
}
