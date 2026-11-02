package vue;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import modele.CalculItineraire;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Composant graphique Swing représentant la barre verticale latérale de
 * l'application. Regroupe les contrôles permettant d'interagir avec le graphe
 * affiché : calcul d'itinéraire entre deux centres, calcul et coloration d'un
 * chemin selon un seuil de risque, choix de l'étiquette affichée sur les arêtes
 * (durée, fiabilité, distance), filtres d'affichage par type de centre, et
 * lancement de l'algorithme de tournée des camions.
 *
 * @author Ewen Fournier
 */
public class BarreVerticale extends JPanel {

    private JLabel lblItineraire;
    private JLabel lblDepart;
    private JComboBox cbDepart;
    private JLabel lblArrive;
    private JComboBox cbArrive;
    private JButton btTrajet;

    private JLabel lblCheminDangereux;
    private JLabel lblSeuil;
    private JTextField tfSeuil;
    private JButton btCheminDangereux;

    private JLabel lblEtiquettes;

    private ButtonGroup buttonGroup;
    private JRadioButton rbDuree;
    private JRadioButton rbFiab;
    private JRadioButton rbDist;

    private JLabel lblFiltresCentres;
    private JCheckBox ckBloc;
    private JCheckBox ckMater;
    private JCheckBox ckNutri;

    private JLabel lblAlgo;
    private JButton btAlgo;

    private static final Color COULEUR_BOUTON = Color.decode("#376ED3");
    private static final Color COULEUR_TEXTE_BOUTON = Color.decode("#F0F5FA");
    private static final Color COULEUR_FOND = Color.decode("#FFFFFF");

    private FenetrePrincipale fen;

    /**
     * Crée la barre verticale et l'associe à la fenêtre principale.
     *
     * @param fen la fenêtre principale permettant d'accéder au graphe courant
     */
    public BarreVerticale(FenetrePrincipale fen) {
        this.fen = fen;
        this.setLayout(new GridBagLayout());
        this.setPreferredSize(new Dimension(190, 620));
        this.setBackground(Color.decode("#FFFFFF"));
        this.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 2, Color.decode("#C8D8E8")));

        initComposants();
        initEcouteurs();
        style();
    }

    /**
     * Crée et positionne l'ensemble des composants graphiques de la barre
     * verticale (labels, listes déroulantes, champ de saisie, boutons radio,
     * cases à cocher, boutons) selon une disposition en grille
     * (GridBagLayout).
     */
    private void initComposants() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 3, 3, 3);

        gc.anchor = GridBagConstraints.WEST;

        lblItineraire = new JLabel("📌 ITINÉRAIRE");
        gc.gridy = 0;
        gc.gridx = 0;
        gc.gridwidth = 2;
        this.add(lblItineraire, gc);

        lblDepart = new JLabel("Départ");
        gc.gridx = 0;
        gc.gridy = 1;
        gc.gridwidth = 1;
        this.add(lblDepart, gc);

        lblArrive = new JLabel("Arrivé");
        gc.gridx = 1;
        gc.gridy = 1;
        this.add(lblArrive, gc);

        cbDepart = new JComboBox();
        cbDepart.setEditable(true);
        gc.gridx = 0;
        gc.gridy = 2;
        cbDepart.setPreferredSize(new Dimension(80, 25));
        this.add(cbDepart, gc);

        cbArrive = new JComboBox();
        cbArrive.setEditable(true);
        gc.gridx = 1;
        gc.gridy = 2;
        cbArrive.setPreferredSize(new Dimension(80, 25));
        this.add(cbArrive, gc);

        btTrajet = new JButton("Calculer");
        gc.gridx = 0;
        gc.gridy = 3;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        this.add(btTrajet, gc);

        gc.anchor = GridBagConstraints.WEST;
        lblCheminDangereux = new JLabel("⚠ CHEMIN DANGEREUX");
        gc.gridx = 0;
        gc.gridy = 4;
        gc.gridwidth = 2;

        this.add(lblCheminDangereux, gc);

        lblSeuil = new JLabel("Seuil de risque");
        gc.gridx = 0;
        gc.gridy = 5;
        gc.gridwidth = 1;
        this.add(lblSeuil, gc);

        tfSeuil = new JTextField(7);
        tfSeuil.setPreferredSize(new Dimension(80, 25));
        gc.gridy = 6;
        tfSeuil.setText("Entre 0 et 100");
        this.add(tfSeuil, gc);

        btCheminDangereux = new JButton("Calculer");
        gc.gridx = 1;
        this.add(btCheminDangereux, gc);

        lblEtiquettes = new JLabel("▼ ÉTIQUETTES CHEMINS");
        gc.gridx = 0;
        gc.gridy = 7;
        gc.gridwidth = 2;
        this.add(lblEtiquettes, gc);
        gc.gridx = 0;
        gc.gridy = 8;
        gc.gridwidth = 1;
        buttonGroup = new ButtonGroup();
        rbDuree = new JRadioButton("Durée");
        rbFiab = new JRadioButton("Fiabilité");
        rbDist = new JRadioButton("Distance");
        buttonGroup.add(rbDuree);
        this.add(rbDuree, gc);
        gc.gridy = 9;
        this.add(rbFiab, gc);
        buttonGroup.add(rbFiab);
        gc.gridy = 10;
        buttonGroup.add(rbDist);
        this.add(rbDist, gc);

        lblFiltresCentres = new JLabel("▼ FILTRES CENTRES");
        gc.gridx = 0;
        gc.gridy = 11;
        gc.gridwidth = 2;
        this.add(lblFiltresCentres, gc);

        ckBloc = new JCheckBox("Bloc Opératoire");
        ckBloc.setSelected(true);
        gc.gridy = 12;
        gc.gridwidth = 2;
        this.add(ckBloc, gc);

        ckMater = new JCheckBox("Maternité");
        ckMater.setSelected(true);
        gc.gridy = 13;
        this.add(ckMater, gc);

        ckNutri = new JCheckBox("Centre de Nutrition");
        ckNutri.setSelected(true);
        gc.gridy = 14;
        this.add(ckNutri, gc);

        gc.gridy = 15;
        lblAlgo = new JLabel("🚚 LIVRAISON CENTRE");
        this.add(lblAlgo, gc);

        gc.gridy = 16;
        btAlgo = new JButton("Tournée des Camions");
        this.add(btAlgo, gc);

        gc.gridx = 2;
        gc.gridy = 100;
        gc.weightx = 1.0;
        gc.weighty = 1.0;
        this.add(new JLabel(""), gc); // Filler, prend tout espace bas et fait remonter éléments vers haut.
    }

    /**
     * Attache à chaque composant interactif (boutons, boutons radio, cases à
     * cocher, champ de saisie) son écouteur d'événement, qui délègue le
     * traitement métier à la FenetrePrincipale associée :
     * 
     *  btCheminDangereux : calcule et colore le chemin selon le
     * seuil de risque saisi (affiche une erreur si le seuil n'est pas un nombre
     * valide)
     *  btTrajet : calcule et affiche l'itinéraire entre les deux
     * sommets sélectionnés (affiche une erreur si les sommets sont invalides ou
     * identiques)
     *  tfSeuil : vide le champ de saisie au premier clic
     *  rbDist/ rbFiab/ rbDuree : changent l'étiquette
     * affichée sur les arêtes du graphe
     *  ckBloc/ ckMater/ ckNutri : filtrent l'affichage
     * des centres par type
     *  btAlgo : ouvre la fenêtre de choix de l'algorithme de tournée
     * des camions
     * 
     */
    private void initEcouteurs() {

        btCheminDangereux.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (fen.grapheCourant() != null) {
                    try {
                        String texteSeuil = tfSeuil.getText();
                        double seuil = Double.parseDouble(texteSeuil);
                        fen.colorationCheminDanger(seuil, fen.grapheCourant());

                    } catch (NumberFormatException nfe) {
                        JOptionPane.showMessageDialog(fen, "ERREUR : Le seuil doit être entier ou décimal et non nul", "ERREUR", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btTrajet.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (fen.grapheCourant() != null) {

                    SingleGraph graphe = fen.grapheCourant();

                    String depart = cbDepart.getSelectedItem().toString().trim();
                    String arrivee = cbArrive.getSelectedItem().toString().trim();

                    if (graphe.getNode(depart) != null && graphe.getNode(arrivee) != null) {

                        if (!depart.equals(arrivee)) {
                            CalculItineraire calcItineraire = new CalculItineraire(graphe);
                            double[] durees = calcItineraire.colorierDeuxChemins(depart, arrivee);

                            FenetreLegendeItineraire legende = new FenetreLegendeItineraire(
                                    fen, depart, arrivee, durees[0], durees[1]
                            );
                            legende.setVisible(true);
                        } else {
                            JOptionPane.showMessageDialog(
                                    fen,
                                    "ERREUR : Les deux sommets ne doivent pas être identiques",
                                    "ERREUR",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } else {
                        JOptionPane.showMessageDialog(
                                fen,
                                "ERREUR : Au moins un sommet est invalide",
                                "ERREUR",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        });

        tfSeuil.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tfSeuil.setText("");
            }
        });

        rbDist.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtreAretes("Distance", fen.grapheCourant());
            }
        });
        rbFiab.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtreAretes("Fiabilite", fen.grapheCourant());
            }
        });
        rbDuree.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtreAretes("Duree", fen.grapheCourant());
            }
        });

        ckBloc.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtrerCentres("Bloc Opératoire", ckBloc.isSelected());
            }
        });

        ckMater.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtrerCentres("Maternité", ckMater.isSelected());
            }
        });

        ckNutri.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fen.filtrerCentres("Centre de Nutrition", ckNutri.isSelected());
            }
        });

        btAlgo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                FenetreChoixAlgo fenetreChoix = new FenetreChoixAlgo(fen, fen.grapheCourant());
                fenetreChoix.setVisible(true);
            }
        });

    }

    /**
     * Remplit les listes déroulantes de départ et d'arrivée avec les nœuds du
     * graphe courant.
     */
    public void remplirCombo() {
        DefaultComboBoxModel<Node> modelDepart = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<Node> modelArrive = new DefaultComboBoxModel<>();

        if (fen.grapheCourant() != null) {
            for (Node noeud : fen.grapheCourant().getEachNode()) {
                modelDepart.addElement(noeud);
                modelArrive.addElement(noeud);
            }
        }

        cbDepart.setModel(modelDepart);
        cbArrive.setModel(modelArrive);
    }

    /**
     * Vide les listes déroulantes de départ et d'arrivée.
     */
    public void resetCombo() {
        cbDepart.setModel(new DefaultComboBoxModel<>());
        cbArrive.setModel(new DefaultComboBoxModel<>());
    }

    /**
     * Remet toutes les cases à cocher des filtres de centres à l'état
     * sélectionné.
     */
    public void resetCheckbox() {
        ckBloc.setSelected(true);
        ckMater.setSelected(true);
        ckNutri.setSelected(true);
    }

    /**
     * Applique les couleurs et bordures de l'application aux composants de la
     * barre verticale (listes déroulantes, boutons, boutons radio, cases à
     * cocher), à partir des constantes de couleur définies dans la classe.
     */
    private void style() {
        cbDepart.setBackground(Color.decode("#F0F5FA"));
        cbDepart.setBorder(new LineBorder(Color.decode("#C8D8E8"), 1, true));
        cbArrive.setBackground(COULEUR_FOND);
        cbArrive.setBorder(new LineBorder(Color.decode("#C8D8E8"), 1, true));
        btTrajet.setBackground(COULEUR_BOUTON);
        btTrajet.setForeground(COULEUR_TEXTE_BOUTON);
        btCheminDangereux.setBackground(COULEUR_BOUTON);
        btCheminDangereux.setForeground(COULEUR_TEXTE_BOUTON);

        rbDuree.setBackground(COULEUR_FOND);
        rbDist.setBackground(COULEUR_FOND);
        rbFiab.setBackground(COULEUR_FOND);
        ckBloc.setBackground(COULEUR_FOND);
        ckMater.setBackground(COULEUR_FOND);
        ckNutri.setBackground(COULEUR_FOND);

        btAlgo.setBackground(COULEUR_BOUTON);
        btAlgo.setForeground(COULEUR_TEXTE_BOUTON);
    }

    /**
     * Décoche les boutons radio des étiquettes et remet les cases à cocher à
     * l'état sélectionné.
     */
    public void resetRadioEtCheckbox() {
        buttonGroup.clearSelection();
        resetCheckbox();
    }
}
