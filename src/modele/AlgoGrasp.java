package modele;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Implémentation de l'algorithme GRASP pour livrer un seul type de centre.
 *
 * @author Noe Robert
 */
public class AlgoGrasp {

    /**
     * Nombre d'itérations sans amélioration avant d'arrêter l'algorithme.
     */
    private static final int MAX_ITERATIONS_SANS_AMELIORATION = 150;

    /**
     * Nombre maximal d'itérations au total, quoi qu'il arrive.
     */
    private static final int ITERATIONS_MAX = 1000;

    /**
     * Taille maximale de la "Restricted Candidate List" (liste restreinte des
     * meilleurs candidats parmi lesquels on tire au hasard).
     */
    private static final int TAILLE_RCL_MAX = 3;

    /**
     * Valeur de l'attribut "Visite" pour un nœud non encore visité.
     */
    private static final int NON_VISITE = 0;

    /**
     * Valeur de l'attribut "Visite" pour un nœud déjà visité.
     */
    private static final int VISITE = 1;

    /**
     * Calcule une tournée optimisée passant par tous les centres du type donné,
     * en exécutant l'algorithme GRASP (construction + recherche locale 2-opt)
     * sur plusieurs itérations et en conservant la meilleure solution
     * rencontrée.
     *
     * @param graph le graphe sur lequel calculer la tournée (non null)
     * @param typeCentre le type de centre à visiter, ex. "Maternité" (non null)
     * @return la meilleure  ResultatTournee trouvée
     */
    public static ResultatTournee algoGrasp(SingleGraph graph, String typeCentre) {
        if (graph == null || typeCentre.isBlank()) {
            System.out.println("Incorrecte : Paramètre(s) null");
            return null;
        }

        double[][] matriceAdjacence = Algorithmes.creerMatriceAdjacence(graph);
        int nbCentres = nbCentresType(graph, typeCentre);

        ArrayList<Node> meilleurChemin = new ArrayList<>();
        double meilleureDuree = Double.MAX_VALUE;

        int iterationsSansAmelioration = 0;
        int iteration = 0;

        while (iterationsSansAmelioration < MAX_ITERATIONS_SANS_AMELIORATION
                && iteration < ITERATIONS_MAX) {

            ResultatTournee resultatIteration = executerUneIteration(graph,
                    typeCentre, nbCentres, matriceAdjacence);

            if (resultatIteration.getDureeMax() < meilleureDuree) {
                meilleurChemin = resultatIteration.getRoute1();
                meilleureDuree = resultatIteration.getDureeMax();
                iterationsSansAmelioration = 0;
            } else {
                iterationsSansAmelioration++;
            }
            iteration++;
        }

        return new ResultatTournee(meilleurChemin, null, meilleureDuree);
    }

    /**
     * Exécute une itération complète de GRASP : réinitialisation des nœuds,
     * construction d'une solution gloutonne randomisée, puis amélioration par
     * recherche locale.
     */
    private static ResultatTournee executerUneIteration(SingleGraph graph, String typeCentre,
            int nbCentres, double[][] matriceAdjacence) {
        reinitialiserNoeuds(graph);
        ResultatTournee resConstruction = construction(graph, typeCentre, nbCentres);
        return recherche(resConstruction, matriceAdjacence);
    }

    /**
     * Compte le nombre de nœuds du graphe correspondant au type donné.
     */
    private static int nbCentresType(SingleGraph graph, String type) {
        int nbCentres = 0;
        for (Node n : graph) {
            if (type.equals(n.getAttribute("Type"))) {
                nbCentres++;
            }
        }
        return nbCentres;
    }

    /**
     * Phase de construction de GRASP : construit un chemin glouton et
     * partiellement aléatoire en partant du nœud 0, en choisissant à chaque
     * étape un candidat parmi les plus proches non encore visités (RCL).
     */
    private static ResultatTournee construction(SingleGraph graph, String typeCentre, int nbCentres) {
        ArrayList<Node> cheminCourant = new ArrayList<>();
        double dureeTotale = 0;
        Node noeudCourant = graph.getNode(0);
        int nbTraite = marquerNoeudDepart(noeudCourant, typeCentre);

        cheminCourant.add(noeudCourant);

        ResultatTournee resultatConstruction = null;

        while (nbTraite < nbCentres) {
            Dijkstra dijkstra = null;

            try {
                CalculItineraire itineraire = new CalculItineraire(graph);
                dijkstra = itineraire.initAlgo(noeudCourant.getId(), "Duree");

                ArrayList<Candidat> candidats = trouverCandidats(graph, typeCentre, dijkstra);
                if (candidats.isEmpty()) {
                    break;
                }

                Candidat noeudChoisi = choisirCandidatAleatoire(candidats);

                noeudCourant = noeudChoisi.getNoeud();
                noeudCourant.setAttribute("Visite", VISITE);

                dureeTotale += noeudChoisi.getDistance();
                nbTraite++;
                cheminCourant.add(noeudCourant);
            } finally {
                if (dijkstra != null) {
                    dijkstra.clear();
                }
            }
        }

        try {
            resultatConstruction = new ResultatTournee(cheminCourant, null, dureeTotale);
        } catch (Exception e) {
            System.out.println("Erreur création de l'objet ResultatTournee : " + e.getMessage());
        }

        return resultatConstruction;
    }

    /**
     * Marque le nœud de départ comme visité s'il correspond au type recherché,
     * et renvoie le nombre de centres déjà traités (0 ou 1).
     */
    private static int marquerNoeudDepart(Node noeudDepart, String typeCentre) {
        if (typeCentre.equals(noeudDepart.getAttribute("Type"))) {
            noeudDepart.setAttribute("Visite", VISITE);
            return 1;
        }
        return 0;
    }

    /**
     * Recherche, parmi tous les nœuds du graphe, les candidats valides : non
     * visités et du type de centre recherché. Chaque candidat est associé à sa
     * distance (durée) depuis le nœud courant, calculée par Dijkstra.
     */
    private static ArrayList<Candidat> trouverCandidats(SingleGraph graph, String typeCentre, Dijkstra dijkstra) {
        ArrayList<Candidat> candidats = new ArrayList<>();
        for (Node n : graph.getEachNode()) {
            boolean nonVisite = (int) n.getAttribute("Visite") == NON_VISITE;
            boolean bonType = typeCentre.equals(n.getAttribute("Type"));
            if (nonVisite && bonType) {
                double dist = dijkstra.getPathLength(n);
                candidats.add(new Candidat(n, dist));
            }
        }
        return candidats;
    }

    /**
     * Trie les candidats par distance croissante, construit la RCL (Restricted
     * Candidate List) limitée à TAILLE_RCL_MAX éléments, puis en tire
     * un au hasard.
     */
    private static Candidat choisirCandidatAleatoire(List<Candidat> candidats) {
        candidats.sort(Comparator.comparingDouble(Candidat::getDistance));

        // RCL = Restricted candidate list
        int tailleRCL = Math.min(TAILLE_RCL_MAX, candidats.size());
        List<Candidat> rcl = candidats.subList(0, tailleRCL);
        
        int indexAleatoire = (int) (Math.random() * tailleRCL);
        return rcl.get(indexAleatoire);
    }

    /**
     * Phase d'amélioration (recherche locale) du GRASP. Réutilise le 2-opt et
     * la matrice de durées (APSP) déjà écrits dans AlgoGlouton pour optimiser
     * l'ordre de visite des centres construits.
     *
     * @param resConstruct la solution construite par la phase de construction
     * @param matriceAdjacence la matrice d'adjacence du graphe
     * @return la solution après recherche locale (2-opt)
     */
    private static ResultatTournee recherche(ResultatTournee resConstruct, double[][] matriceAdjacence) {
        List<Node> chemin = resConstruct.getRoute1();

        if (chemin.size() <= 2) {
            return resConstruct;
        }
        Node[] cheminOpti = Algorithmes.algo2opt(chemin.toArray(new Node[0]), matriceAdjacence);

        double dureeTotale = calculerDureeTotale(cheminOpti, matriceAdjacence);
        ArrayList<Node> cheminOptiFinal = new ArrayList<>(Arrays.<Node>asList(cheminOpti));

        return new ResultatTournee(cheminOptiFinal, null, dureeTotale);
    }

    /**
     * Calcule la durée totale d'un chemin à partir de la matrice d'adjacence,
     * en faisant la somme des durées de chaque arête consécutive.
     */
    private static double calculerDureeTotale(Node[] chemin, double[][] matriceAdjacence) {
        double dureeTotale = 0;
        for (int i = 0; i < chemin.length - 1; i++) {
            dureeTotale += matriceAdjacence[chemin[i].getIndex()][chemin[i + 1].getIndex()];
        }
        return dureeTotale;
    }

    /**
     * Réinitialise l'attribut "Visite" de tous les nœuds du graphe avant une
     * nouvelle itération de construction.
     */
    private static void reinitialiserNoeuds(SingleGraph graph) {
        for (Node n : graph.getEachNode()) {
            n.setAttribute("Visite", NON_VISITE);
        }
    }

    /**
     * Représente un nœud candidat à l'ajout dans le chemin courant, avec sa
     * distance (durée) depuis le nœud courant.
     */
    private static class Candidat {

        Node noeud;
        double distance;

        Candidat(Node noeud, double distance) {
            this.noeud = noeud;
            this.distance = distance;
        }

        public Node getNoeud() {
            return noeud;
        }

        public void setNoeud(Node noeud) {
            this.noeud = noeud;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }
    }
}
