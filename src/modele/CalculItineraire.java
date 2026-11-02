package modele;

import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;
import org.graphstream.graph.Path;
import java.util.HashMap;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Regroupe l'ensemble des algorithmes de calcul du plus court trajet entre deux
 * centres en utilisant Dijkstra.
 *
 *
 * Les plus courts trajets avec comme unité : durée et durée estimée entre deux
 * centres
 *
 * @author Noe Robert
 */
public class CalculItineraire {

    private SingleGraph graphe;

    /**
     * Constructeur de la classe CalculItineraire.
     *
     * @param graphe Le graphe contenant les nœuds et les arêtes sur lequel les
     * calculs d'itinéraires seront effectués.
     */
    public CalculItineraire(SingleGraph graphe) {
        this.graphe = graphe;
    }

    /**
     * Initialise et exécute l'algorithme de Dijkstra depuis un sommet de
     * départ.
     *
     * @param sommetDepart l'identifiant du sommet de départ, formaté "Si"
     * @param unite l'attribut de pondération à utiliser ("Duree" ou
     * "dureeEstimee")
     * @return l'objet Dijkstra calculé, prêt à être interrogé
     */
    public Dijkstra initAlgo(String sommetDepart, String unite) {
        Dijkstra algo = new Dijkstra(Dijkstra.Element.EDGE, null, unite);
        algo.init(graphe);
        algo.setSource(graphe.getNode(sommetDepart));
        algo.compute();
        return algo;
    }

    /**
     * Calcule le plus court chemin en durée entre deux sommets.
     *
     * @param sommetDepart le sommet de départ, formaté "Si"
     * @param sommetArrive le sommet d'arrivée, formaté "Si"
     * @return le chemin le plus court en durée
     */
    public Path cheminPlusCourt(String sommetDepart, String sommetArrive) {
        Dijkstra algo = initAlgo(sommetDepart, "Duree");
        Path cheminPlusCourt = algo.getPath(graphe.getNode(sommetArrive));
        algo.clear();
        return cheminPlusCourt;
    }

    /**
     * Calcule le chemin le plus fiable entre deux sommets, en pondérant la
     * durée par la fiabilité de chaque route.
     *
     * @param sommetDepart le sommet de départ, formaté "Si"
     * @param sommetArrive le sommet d'arrivée, formaté "Si"
     * @return le chemin minimisant la durée estimée
     */
    public Path cheminPlusSur(String sommetDepart, String sommetArrive) {
        Dijkstra algo = initAlgo(sommetDepart, "dureeEstimee");
        Path cheminPlusSur = algo.getPath(graphe.getNode(sommetArrive));
        algo.clear();
        return cheminPlusSur;
    }

    /**
     * Affiche les deux chemins simultanément avec des couleurs distinctes : le
     * chemin le plus rapide en jaune, le plus sûr en vert. Les arêtes communes
     * aux deux chemins sont affichées en vert.
     *
     * @param sommetDepart le sommet de départ, formaté "Si"
     * @param sommetArrive le sommet d'arrivée, formaté "Si"
     * @return un tableau de deux doubles : [0] durée du chemin le plus court
     * (min), [1] durée estimée du chemin le plus fiable (min)
     */
    public double[] colorierDeuxChemins(String sommetDepart, String sommetArrive) {
        Dijkstra algoCourt = initAlgo(sommetDepart, "Duree");
        Dijkstra algoSur = initAlgo(sommetDepart, "dureeEstimee");

        Node noeudArrive = graphe.getNode(sommetArrive);

        Path cheminRapide = algoCourt.getPath(noeudArrive);
        Path cheminSur = algoSur.getPath(noeudArrive);

        double dureeCourt = Math.round(algoCourt.getPathLength(noeudArrive) * 10.0) / 10.0;
        // on recalcule la vraie durée en minutes pour l'affichage.
        double dureeSure = 0;
        if (cheminSur != null) {
            for (Edge arete : cheminSur.getEdgePath()) {
                dureeSure += (int) arete.getAttribute("Duree");
            }
        }
        dureeSure = Math.round(dureeSure * 10.0) / 10.0;

        algoCourt.clear();
        algoSur.clear();

        // Réinitialise toutes les arêtes
        for (Edge arete : graphe.getEachEdge()) {
            arete.setAttribute("ui.class", "edge");
        }

        // Colorie le chemin le plus rapide en jaune
        if (cheminRapide != null) {
            for (Edge arete : cheminRapide.getEdgePath()) {
                arete.setAttribute("ui.class", "cheminRapide");
            }
        }

        // Colorie le chemin le plus sûr en vert (écrase le jaune si arête commune)
        if (cheminSur != null) {
            for (Edge arete : cheminSur.getEdgePath()) {
                arete.setAttribute("ui.class", "cheminSur");
            }
        }

        return new double[]{dureeCourt, dureeSure};
    }

    /**
     * Identifie, pour chaque type, le centre le plus proche du point de départ
     * (en fonction de l'attribut duree et dureeEstimee).
     *
     * @param source Le sommet de départ (le sommet cliqué par l'utilisateur).
     * @return Une Map associant chaque type de centre (String) à un objet
     * InfosTrajet. Cet objet contient les sommets les plus proches et les
     * durées minimales pour les deux durées.
     */
    public HashMap<String, InfosTrajet> centresProches(Node source) {

        // Dijkstra durée simple : temps
        Dijkstra algoDuree = initAlgo(source.getId(), "Duree");

        // Dijkstra durée estimée (durée + fiabilité)
        Dijkstra algoEstime = initAlgo(source.getId(), "dureeEstimee");

        HashMap<String, Node> nodeDuree = new HashMap<>();
        HashMap<String, Double> minDuree = new HashMap<>();
        HashMap<String, Node> nodeEstime = new HashMap<>();
        HashMap<String, Double> minEstime = new HashMap<>();

        // Insère max value pour être forcément + petit
        String[] types = {"Maternité", "Bloc Opératoire", "Centre de Nutrition"};
        for (String type : types) {
            minDuree.put(type, Double.MAX_VALUE);
            minEstime.put(type, Double.MAX_VALUE);
        }

        for (Node noeud : graphe.getEachNode()) {
            if (!noeud.equals(source)) {
                String typeNode = noeud.getAttribute("Type");

                if (typeNode != null && minDuree.containsKey(typeNode)) {

                    double duree = algoDuree.getPathLength(noeud);
                    if (duree < minDuree.get(typeNode)) {
                        duree = Math.round(duree * 10.0) / 10.0;
                        minDuree.put(typeNode, duree);
                        nodeDuree.put(typeNode, noeud);
                    }

                    double dureeEstimee = algoEstime.getPathLength(noeud);
                    if (dureeEstimee < minEstime.get(typeNode)) {
                        dureeEstimee = Math.round(dureeEstimee * 10.0) / 10.0; // Arrondi pour l'affichage à l'utilisateur
                        minEstime.put(typeNode, dureeEstimee);
                        nodeEstime.put(typeNode, noeud);
                    }
                }
            }
        }
        algoDuree.clear();
        algoEstime.clear();

        HashMap<String, InfosTrajet> centresParType = new HashMap<>();
        for (String type : types) {
            if (nodeDuree.containsKey(type) && nodeEstime.containsKey(type)) {
                InfosTrajet infos = new InfosTrajet(nodeDuree.get(type), minDuree.get(type),
                        nodeEstime.get(type), minEstime.get(type));
                centresParType.put(type, infos);
            }
        }

        return centresParType;
    }

    /**
     * Réinitialise la couleur de toutes les arêtes du graphe.
     */
    public void reinitialiserCouleursAretes() {
        for (Edge arete : graphe.getEachEdge()) {
            arete.setAttribute("ui.class", "edge");
        }
    }
}
