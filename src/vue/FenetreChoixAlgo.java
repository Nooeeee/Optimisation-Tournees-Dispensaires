package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EmptyBorder;
import modele.AlgoGrasp;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import modele.Algorithmes;
import modele.GenereCSV;
import modele.ResultatTournee;

/**
 * Boîte de dialogue modale permettant de choisir et configurer l'algorithme de
 * tournée à exécuter sur le graphe courant : un ou deux camions, sur l'ensemble
 * des centres ou seulement sur un type donné (Maternité, Bloc Opératoire,
 * Centre de Nutrition). Lance le calcul correspondant puis affiche le résultat
 * dans une FenetreResultatsAlgo.
 *
 * @author Ewen Fournier
 */
public class FenetreChoixAlgo extends JDialog {

    private JRadioButton rbUnCamionTout, rbUnCamionType, rbDeuxCamionsTout, rbDeuxCamionstType;
    private JComboBox<String> comboType1Camion;
    private JComboBox<String> comboType2Camions;
    private JButton btnValider, btnAnnuler;
    private SingleGraph grapheCourant;
    private GenereCSV generationCSV = new GenereCSV();
    private static final Color COULEUR_PRINCIPALE = Color.decode("#376ED3");
    private static final Color COULEUR_FOND = Color.WHITE;

    /**
     * Crée la fenêtre de choix de l'algorithme de tournée.
     *
     * @param parent le cadre parent de la fenêtre
     * @param graphe le graphe sur lequel exécuter l'algorithme
     */
    public FenetreChoixAlgo(JFrame parent, SingleGraph graphe) {
        super(parent, "Configuration", true);
        this.grapheCourant = graphe;
        initComposants();
        initEcouteurs();
        this.pack();
        this.setLocationRelativeTo(parent);
        this.setResizable(false);
    }

    /**
     * Crée et positionne l'ensemble des composants graphiques de la fenêtre :
     * en-tête avec titre, corps contenant les quatre options de tournée sous
     * forme de boutons radio (avec leurs listes déroulantes de type de centre
     * associées, désactivées par défaut), et pied de page avec les boutons
     * "Annuler" et "Lancer la tournée".
     */
    private void initComposants() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COULEUR_FOND);

        // En-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COULEUR_PRINCIPALE);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel lblTitre = new JLabel("Choix de l'itinéraire");
        lblTitre.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitre.setForeground(COULEUR_FOND);
        headerPanel.add(lblTitre, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Corps
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setBackground(COULEUR_FOND);
        bodyPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Deux combos indépendants, un par option "type donné"
        String[] types = {"Maternité", "Bloc Opératoire", "Centre de Nutrition"};
        comboType1Camion = new JComboBox<>(types);
        comboType2Camions = new JComboBox<>(types);
        comboType1Camion.setEnabled(false);
        comboType2Camions.setEnabled(false);

        // Option 1 : 1 camion, tous les dispensaires
        rbUnCamionTout = new JRadioButton("1 Camion : Livrer tous les dispensaires", true);
        rbUnCamionTout.setAlignmentX(JRadioButton.LEFT_ALIGNMENT);
        rbUnCamionTout.setBackground(COULEUR_FOND);

        // Option 2 : 1 camion, type donné
        rbUnCamionType = new JRadioButton("1 Camion : Cibler uniquement les ");
        rbUnCamionType.setBackground(COULEUR_FOND);

        JPanel pnlType1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlType1.setBackground(COULEUR_FOND);
        pnlType1.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        pnlType1.add(rbUnCamionType);
        pnlType1.add(comboType1Camion);

        // Option 3 : 2 camions, tous les dispensaires
        rbDeuxCamionsTout = new JRadioButton("2 Camions : Livrer tous les dispensaires");
        rbDeuxCamionsTout.setAlignmentX(JRadioButton.LEFT_ALIGNMENT);
        rbDeuxCamionsTout.setBackground(COULEUR_FOND);

        // Option 4 : 2 camions, type donné
        rbDeuxCamionstType = new JRadioButton("2 Camions : Cibler uniquement les ");
        rbDeuxCamionstType.setBackground(COULEUR_FOND);

        JPanel pnlType2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlType2.setBackground(COULEUR_FOND);
        pnlType2.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        pnlType2.add(rbDeuxCamionstType);
        pnlType2.add(comboType2Camions);

        ButtonGroup groupeBoutons = new ButtonGroup();
        groupeBoutons.add(rbUnCamionTout);
        groupeBoutons.add(rbUnCamionType);
        groupeBoutons.add(rbDeuxCamionsTout);
        groupeBoutons.add(rbDeuxCamionstType);

        bodyPanel.add(rbUnCamionTout);
        bodyPanel.add(Box.createVerticalStrut(15));
        bodyPanel.add(pnlType1);
        bodyPanel.add(Box.createVerticalStrut(15));
        bodyPanel.add(rbDeuxCamionsTout);
        bodyPanel.add(Box.createVerticalStrut(15));
        bodyPanel.add(pnlType2);

        mainPanel.add(bodyPanel, BorderLayout.CENTER);

        // Pied de page
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerPanel.setBackground(COULEUR_FOND);
        footerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));
        btnAnnuler = new JButton("Annuler");
        btnValider = new JButton("Lancer la tournée");
        btnValider.setBackground(COULEUR_PRINCIPALE);
        btnValider.setForeground(COULEUR_FOND);
        footerPanel.add(btnAnnuler);
        footerPanel.add(btnValider);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        this.setContentPane(mainPanel);
    }

    /**
     * Attache les écouteurs d'événements aux composants interactifs : les
     * boutons radio activent ou désactivent leur liste déroulante de type de
     * centre associée selon la sélection, le bouton "Annuler" ferme la fenêtre
     * sans action, et le bouton "Lancer la tournée" déclenche
     * executerAlgorithme().
     */
    private void initEcouteurs() {
        // Chaque combo s'active uniquement pour son propre bouton radio
        ActionListener radioListener = e -> {
            comboType1Camion.setEnabled(rbUnCamionType.isSelected());
            comboType2Camions.setEnabled(rbDeuxCamionstType.isSelected());
        };
        rbUnCamionTout.addActionListener(radioListener);
        rbUnCamionType.addActionListener(radioListener);
        rbDeuxCamionsTout.addActionListener(radioListener);
        rbDeuxCamionstType.addActionListener(radioListener);

        btnAnnuler.addActionListener(e -> dispose());
        btnValider.addActionListener(e -> executerAlgorithme());
    }

    /**
     * Exécute l'algorithme de tournée correspondant à l'option sélectionnée (1
     * ou 2 camions, sur tous les centres ou un type donné), construit le titre
     * et le texte de résultat associés, puis ferme cette fenêtre et ouvre une
     * FenetreResultatsAlgo affichant le résultat.
     */
    private void executerAlgorithme() {
        String titre = "", chemin = "", duree = "";
        String nomFichier = grapheCourant.getAttribute("nomFichier");

        if (rbUnCamionTout.isSelected()) {
            titre = "Algorithme 1 Camion";
            ResultatTournee resultat = Algorithmes.algoUnCamionOpti(grapheCourant);
            duree = String.valueOf(resultat.getDureeMax());
            chemin = ResultatTournee.formaterChemin(resultat.getRoute1());

            ResultatTournee resGlouton = Algorithmes.algoUnCamion(grapheCourant);

            try {
                generationCSV = new GenereCSV();
                generationCSV.ajouterLigne1Camion(nomFichier, resGlouton.getDureeMax(), resultat);
                generationCSV.ecrireFichier1Camion("resultats1camionEquipe5Groupe2");
            } catch (Exception e) {
                System.out.println("Erreur ecriture du fichier : " + e.getMessage());
            }

        } else if (rbUnCamionType.isSelected()) {
            String typeSelectionne = null;
            try {
                typeSelectionne = String.valueOf(comboType1Camion.getSelectedItem());
            } catch (Exception e) {
                System.out.println("Erreur lors de la conversion du type selectionne : " + e.getMessage());
            }
            titre = "Algorithme 1 Camion (Type: " + typeSelectionne + ")";
            ResultatTournee res = AlgoGrasp.algoGrasp(grapheCourant, typeSelectionne);
            duree = String.valueOf(res.getDureeMax());
            chemin = ResultatTournee.formaterChemin(res.getRoute1());

        } else if (rbDeuxCamionsTout.isSelected()) {
            titre = "Algorithme 2 Camions";
            ResultatTournee resultatBase = Algorithmes.algoUnCamionOpti(grapheCourant);
            ResultatTournee resultat = Algorithmes.algo2camions(
                    grapheCourant,
                    resultatBase.getRoute1().toArray(new Node[0])
            );
            duree = String.valueOf(resultat.getDureeMax());
            chemin = "Camion 1 :\n" + ResultatTournee.formaterChemin(resultat.getRoute1())
                    + "\n\nCamion 2 :\n" + ResultatTournee.formaterChemin(resultat.getRoute2());

            try {
                generationCSV = new GenereCSV();
                generationCSV.ajouterLigne2Camions(nomFichier, resultat);
                generationCSV.ecrireFichier2Camions("resultats2camionEquipe5Groupe2");
            } catch (Exception e) {
                System.out.println("Erreur ecriture du fichier : " + e.getMessage());
            }

        } else if (rbDeuxCamionstType.isSelected()) {
            String typeSelectionne = null;
            try {
                typeSelectionne = String.valueOf(comboType2Camions.getSelectedItem());
            } catch (Exception e) {
                System.out.println("Erreur lors de la conversion du type selectionne : " + e.getMessage());
            }
            titre = "Algorithme 2 Camions (Type: " + typeSelectionne + ")";
            ResultatTournee resultatBase = Algorithmes.algoUnCamionOpti(grapheCourant);
            ResultatTournee resultat = Algorithmes.algo2camions(
                    grapheCourant,
                    resultatBase.getRoute1().toArray(new Node[0]),
                    typeSelectionne
            );
            duree = String.valueOf(resultat.getDureeMax());
            chemin = "Camion 1 :\n" + ResultatTournee.formaterChemin(resultat.getRoute1())
                    + "\n\nCamion 2 :\n" + ResultatTournee.formaterChemin(resultat.getRoute2());
        }

        this.dispose();
        new FenetreResultatsAlgo((JFrame) this.getParent(), titre, chemin, duree).setVisible(true);
    }
}
