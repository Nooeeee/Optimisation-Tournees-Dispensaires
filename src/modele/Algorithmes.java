package modele;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.graphstream.algorithm.APSP;
import org.graphstream.algorithm.APSP.APSPInfo;
import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;
import org.graphstream.graph.Path;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Regroupe l'ensemble des algorithmes de calcul de tournée utilisés dans
 * l'application : tournée à un camion (plus proche voisin), recherche locale
 * 2-opt, tournée optimisée à un ou deux camions, et calcul de la matrice des
 * plus courts chemins (APSP) entre tous les nœuds du graphe.
 *
 * Toutes les méthodes sont statiques : cette classe est une boîte à outils et
 * n'est pas destinée à être instanciée.
 *
 * @author Ewen Fournier
 */
public class Algorithmes {

    /**
     * Valeur de l'attribut "Visite" pour un nœud non encore visité.
     */
    private static final int NON_VISITE = 0;

    /**
     * Valeur de l'attribut "Visite" pour un nœud déjà visité.
     */
    private static final int VISITE = 1;

    /**
     * Identifiant du nœud de départ (siège / entrepôt) dans le graphe.
     */
    private static final String NOEUD_DEPART = "S1";

    /**
     * Nom de l'attribut GraphStream portant la durée d'un trajet sur une arête.
     */
    private static final String ATTRIBUT_DUREE = "Duree";

    /**
     * Calcule une tournée passant par tous les nœuds du graphe en partant du
     * nœud de départ (NOEUD_DEPART), selon l'algorithme du plus
     * proche voisin (glouton) : à chaque étape, on se déplace vers le voisin
     * direct non visité le plus proche. Si aucun voisin direct n'est disponible
     * (tous déjà visités), on recherche le nœud non visité le plus proche via
     * Dijkstra sur l'ensemble du graphe.
     *
     * @param graph le graphe à parcourir (non null, doit contenir un nœud
     * NOEUD_DEPART)
     * @return un ResultatTournee contenant la route complète (du
     * premier au dernier nœud visité) et sa durée totale réelle
     */
    public static ResultatTournee algoUnCamion(SingleGraph graph) {
        reinitialiserVisites(graph);

        int nbNoeud = graph.getNodeCount();
        Node noeudCourant = graph.getNode(NOEUD_DEPART);

        ArrayList<Node> route1 = new ArrayList<>();
        double dureeTotal = 0;
        int nbTraite = 0;

        marquerVisite(noeudCourant);
        route1.add(noeudCourant);
        nbTraite++;

        while (nbTraite < nbNoeud) {
            Node minDest = null;
            int minDuree = Integer.MAX_VALUE;

            for (Edge e : noeudCourant.getEachEdge()) {
                int dureeTraj = (int) e.getAttribute(ATTRIBUT_DUREE);
                Node dest = e.getNode0().equals(noeudCourant) ? e.getNode1() : e.getNode0();
                if (dureeTraj < minDuree && (int) dest.getAttribute("Visite") == NON_VISITE) {
                    minDuree = dureeTraj;
                    minDest = dest;
                }
            }

            if (minDest != null) {
                dureeTotal += minDuree;
                marquerVisite(minDest);
                route1.add(minDest);
                nbTraite++;
                noeudCourant = minDest;
            } else {
                Dijkstra dijkstra = new Dijkstra(Dijkstra.Element.EDGE, null, ATTRIBUT_DUREE);
                dijkstra.init(graph);
                dijkstra.setSource(noeudCourant);
                dijkstra.compute();

                Node prochaineDestination = null;
                double dureeMin = Double.MAX_VALUE;
                for (Node n : graph.getEachNode()) {
                    if ((int) n.getAttribute("Visite") == NON_VISITE) {
                        double duree = dijkstra.getPathLength(n);
                        if (duree < dureeMin) {
                            dureeMin = duree;
                            prochaineDestination = n;
                        }
                    }
                }

                if (prochaineDestination == null) {
                    dijkstra.clear();
                    break;
                }

                // Récupère chemin complet (noeuds intermédiaires inclus)
                Path chemin = dijkstra.getPath(prochaineDestination);
                List<Node> noeudsChemin = chemin.getNodePath();
                dijkstra.clear();

                dureeTotal += dureeMin;

                // Ajoute chaque noeud du chemin à route (sauf premier déjà présent)
                for (int k = 1; k < noeudsChemin.size(); k++) {
                    Node noeudChemin = noeudsChemin.get(k);
                    route1.add(noeudChemin);
                    if ((int) noeudChemin.getAttribute("Visite") == NON_VISITE) {
                        marquerVisite(noeudChemin);
                        nbTraite++;
                    }
                }

                noeudCourant = prochaineDestination;
            }
        }

        dureeTotal = ResultatTournee.calculerDureeReelle(route1);
        return new ResultatTournee(route1, null, dureeTotal);
    }

    /**
     * Remet à zéro l'attribut "Visite" de tous les nœuds du graphe, et
     * réinitialise leur style d'affichage. Étape préalable indispensable avant
     * de lancer un nouveau parcours du graphe.
     *
     * @param graph le graphe dont les nœuds doivent être réinitialisés
     */
    private static void reinitialiserVisites(SingleGraph graph) {
        for (Node n : graph) {
            n.setAttribute("Visite", NON_VISITE);
        }
    }

    /**
     * Marque un nœud comme visité, à la fois dans son attribut métier "Visite"
     * et dans son style d'affichage graphique (couleur de remplissage cyan).
     *
     * @param noeud le nœud à marquer comme visité
     */
    private static void marquerVisite(Node noeud) {
        noeud.setAttribute("Visite", VISITE);
        noeud.setAttribute("ui.style", "fill-color: rgb(0,255,255); ");
    }

    /**
     * Améliore un cycle de nœuds par la méthode de recherche locale 2-opt :
     * tant qu'une amélioration est possible, on recherche une paire d'arêtes du
     * cycle dont l'inversion du segment intermédiaire réduit la durée totale,
     * et on l'applique. Le premier nœud (position 0, point de départ) n'est
     * jamais déplacé.
     *
     * Algorithme glouton : il ne garantit pas l'optimum global, mais élimine
     * les croisements évidents d'un chemin construit de façon gloutonne (ex.
     * plus proche voisin).
     *
     * @param cycle le chemin/cycle de nœuds à optimiser ; ce tableau est
     * modifié en place
     * @param matriceDistances la matrice des durées entre chaque paire de nœuds
     * (indexée par getIndex())
     * @return le même tableau  cycle, réordonné pour minimiser la durée
     * totale au sens de l'optimum local 2-opt
     */
    public static Node[] algo2opt(Node[] cycle, double[][] matriceDistances) {
        int n = cycle.length;
        boolean amelioration = true;

        while (amelioration) {
            amelioration = appliquerMeilleureAmeliorationPossible(cycle, matriceDistances, n);
        }
        return cycle;
    }

    /**
     * Parcourt une fois toutes les paires d'arêtes du cycle et applique
     * l'inversion 2-opt dès qu'elle réduit la durée totale.
     *
     * @param cycle le cycle de nœuds, modifié en place si une amélioration est
     * trouvée
     * @param matriceDistances la matrice des durées entre nœuds
     * @param n la taille du cycle
     * @return true si au moins une amélioration a été appliquée pendant
     * ce passage,  false sinon
     */
    private static boolean appliquerMeilleureAmeliorationPossible(Node[] cycle, double[][] matriceDistances, int n) {
        boolean amelioration = false;
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 2; j <= n - 2; j++) {
                if (i != 0 || j != n - 1) {
                    if (echangerSiAmeliore(cycle, matriceDistances, i, j)) {
                        amelioration = true;
                    }
                }
            }
        }
        return amelioration;
    }

    /**
     * Calcule le gain obtenu en inversant le segment du cycle compris entre les
     * positions i+1 et j, et applique cette inversion si elle
     * réduit la durée totale du cycle (delta strictement positif).
     *
     * @param cycle le cycle de nœuds, modifié en place si l'échange améliore la
     * solution
     * @param matriceDistances la matrice des durées entre nœuds
     * @param i position de la première arête testée (entre cycle[i] et cycle[i+1])
     * @param j position de la seconde arête testée (entre cycle[j] et cycle[j+1])
     * @return true si l'inversion a été appliquée, false sinon
     */
    private static boolean echangerSiAmeliore(Node[] cycle, double[][] matriceDistances, int i, int j) {
        Node ni = cycle[i];
        Node ni1 = cycle[i + 1];
        Node nj = cycle[j];
        Node nj1 = cycle[j + 1];

        double dureeA = matriceDistances[ni.getIndex()][ni1.getIndex()];
        double dureeB = matriceDistances[nj.getIndex()][nj1.getIndex()];
        double dureeC = matriceDistances[ni.getIndex()][nj.getIndex()];
        double dureeD = matriceDistances[ni1.getIndex()][nj1.getIndex()];

        double delta = (dureeA + dureeB) - (dureeC + dureeD);

        if (delta > 0) {
            inverserSegment(cycle, i + 1, j);
            return true;
        }
        return false;
    }

    /**
     * Inverse l'ordre des éléments du tableau cycle compris entre les
     * positions debut et fin (incluses), en place.
     *
     * @param cycle le tableau de nœuds à modifier
     * @param debut indice de début du segment à inverser
     * @param fin indice de fin du segment à inverser
     */
    private static void inverserSegment(Node[] cycle, int debut, int fin) {
        while (debut < fin) {
            Node tmp = cycle[debut];
            cycle[debut] = cycle[fin];
            cycle[fin] = tmp;
            debut++;
            fin--;
        }
    }

    /**
     * Calcule une tournée à un seul camion optimisée : construit d'abord une
     * tournée gloutonne par plus proche voisin (algoUnCamion), puis
     * l'améliore par recherche locale 2-opt (algo2opt).
     *
     * @param graph le graphe à parcourir (non null, doit contenir un nœud
     * NOEUD_DEPART)
     * @return un ResultatTournee contenant la route optimisée et sa
     * durée totale
     */
    public static ResultatTournee algoUnCamionOpti(SingleGraph graph) {
        double[][] matriceDistances = creerMatriceAdjacence(graph);

        ResultatTournee glouton = algoUnCamion(graph);
        ArrayList<Node> route = glouton.getRoute1();

        Node[] routeOpti = algo2opt(route.toArray(new Node[0]), matriceDistances);

        ArrayList<Node> routeFinale = new ArrayList<>(java.util.Arrays.asList(routeOpti));
        double duree = calculerDureeDepuisMatrice(routeFinale, matriceDistances);

        return new ResultatTournee(routeFinale, null, duree);
    }

    /**
     * Calcule la durée totale d'une route en faisant la somme, pour chaque
     * paire de nœuds consécutifs, des durée lues dans la matrice de distances
     * précalculée (matrice des plus courts chemins).
     *
     * @param route la route dont on veut calculer la durée
     * @param matriceDistances la matrice des durées entre chaque paire de nœuds
     * (indexée par getIndex())
     * @return la durée totale de la route
     */
    private static double calculerDureeDepuisMatrice(ArrayList<Node> route, double[][] matriceDistances) {
        double total = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            total += matriceDistances[route.get(i).getIndex()][route.get(i + 1).getIndex()];
        }
        return total;
    }

    /**
     * Tournée optimale pour deux camions partant de S1. Si typeCentre est non
     * null, seuls les nœuds de ce type sont visités. Teste tous les découpages
     * possibles de l'ordre de parcours et retient celui qui minimise le temps
     * du camion le plus lent.
     *
     * @param graph le graphe à parcourir
     * @param ordreParcours l'ordre de visite initial (issu de algoUnCamion)
     * @param typeCentre le type de centre à filtrer ("Maternité", "Bloc
     * Opératoire", "Centre de Nutrition"), ou null pour tous les centres
     * @return les deux routes et la durée maximale entre les deux camions
     */
    public static ResultatTournee algo2camions(SingleGraph graph, Node[] ordreParcours, String typeCentre) {
        Node noeudDebut = graph.getNode("S1");

        // Filtre l'ordre de parcours si un type est demandé
        if (typeCentre != null && !typeCentre.isBlank()) {
            ArrayList<Node> ordreFiltre = new ArrayList<>();
            ordreFiltre.add(noeudDebut);
            for (Node n : ordreParcours) {
                if (!n.equals(noeudDebut) && typeCentre.equals(n.getAttribute("Type"))) {
                    ordreFiltre.add(n);
                }
            }
            ordreParcours = ordreFiltre.toArray(new Node[0]);
        }

        double[][] matriceDistances = creerMatriceAdjacence(graph);

        // Cas limite : moins de 3 nœuds, impossible de répartir sur 2 camions
        if (ordreParcours.length < 3) {
            ArrayList<Node> routeSeule = new ArrayList<>(Arrays.asList(ordreParcours));
            double duree = calculerDureeDepuisMatrice(routeSeule, matriceDistances);
            return new ResultatTournee(routeSeule, new ArrayList<>(), duree);
        }

        double meilleurScore = Double.MAX_VALUE;
        Node[] route1 = null, route2 = null;
        double meilleureDuree1 = 0;
        double meilleureDuree2 = 0;

        for (int split = 2; split < ordreParcours.length; split++) {
            ArrayList<Node> route1Possible = new ArrayList<>();
            ArrayList<Node> route2Possible = new ArrayList<>();
            route1Possible.add(noeudDebut);
            route2Possible.add(noeudDebut);

            for (int k = 1; k < split; k++) {
                route1Possible.add(ordreParcours[k]);
            }
            for (int k = split; k < ordreParcours.length; k++) {
                route2Possible.add(ordreParcours[k]);
            }

            Node[] routeOptimisee1 = algo2opt(route1Possible.toArray(new Node[0]), matriceDistances);
            Node[] routeOptimisee2 = algo2opt(route2Possible.toArray(new Node[0]), matriceDistances);

            double dureeRoute1 = calculerDureeDepuisMatrice(new ArrayList<>(Arrays.asList(routeOptimisee1)), matriceDistances);
            double dureeRoute2 = calculerDureeDepuisMatrice(new ArrayList<>(Arrays.asList(routeOptimisee2)), matriceDistances);

            double score = Math.max(dureeRoute1, dureeRoute2);
            if (score < meilleurScore) {
                meilleurScore = score;
                route1 = routeOptimisee1;
                route2 = routeOptimisee2;
                meilleureDuree1 = dureeRoute1;
                meilleureDuree2 = dureeRoute2;
            }
        }
        ResultatTournee res = new ResultatTournee(
                new ArrayList<>(Arrays.asList(route1)),
                new ArrayList<>(Arrays.asList(route2)),
                meilleurScore
        );

        res.setDureeRoute1(meilleureDuree1);
        res.setDureeRoute2(meilleureDuree2);

        return res;
    }

    /**
     * Tournée optimale pour deux camions partant de S1, sur tous les
     * dispensaires. Teste tous les découpages possibles de l'ordre de parcours
     * et retient celui qui minimise le temps du camion le plus lent.
     *
     * @param graph le graphe à parcourir
     * @param ordreParcours l'ordre de visite initial (issu de algoUnCamion)
     * @return les deux routes et la durée maximale entre les deux camions
     */
    public static ResultatTournee algo2camions(SingleGraph graph, Node[] ordreParcours) {
        return algo2camions(graph, ordreParcours, null);
    }

    /**
     * Calcule la matrice des plus courtes durées (APSP : All Pairs Shortest
     * Path) entre chaque paire de nœuds du graphe, en se basant sur l'attribut
     * ATTRIBUT_DUREE de chaque arête comme poids. Le graphe est
     * considéré non orienté pour ce calcul.
     *
     * La matrice retournée sert de cache : elle évite de relancer un calcul de
     * plus court chemin à chaque besoin de distance entre deux nœuds dans les
     * autres algorithmes de cette classe (2-opt, découpage en deux camions,
     * etc.).
     *
     * @param graph le graphe sur lequel calculer la matrice (non null)
     * @return une matrice carrée n x n (où n est le nombre de
     * nœuds du graphe) telle que matrice[i][j] est la durée du plus
     * court chemin entre le nœud d'indice i et celui d'indice j
     * vaut Double.MAX_VALUE si aucun chemin n'existe entre les deux
     * nœuds (graphe non connexe)
     */
    public static double[][] creerMatriceAdjacence(SingleGraph graph) {
        APSP apsp = new APSP();
        apsp.init(graph);
        apsp.setWeightAttributeName(ATTRIBUT_DUREE);
        apsp.setDirected(false);
        apsp.compute();

        int n = graph.getNodeCount();
        double[][] matriceDistances = new double[n][n];

        for (Node source : graph) {
            APSPInfo info = source.getAttribute(APSPInfo.ATTRIBUTE_NAME);

            for (Node dest : graph) {
                int i = source.getIndex();
                int j = dest.getIndex();

                if (i == j) {
                    matriceDistances[i][j] = 0.0;
                } else {
                    Path chemin = info.getShortestPathTo(dest.getId());

                    if (chemin != null) {
                        double dureeTotale = 0.0;
                        for (Edge edge : chemin.getEdgePath()) {
                            dureeTotale += ((Number) edge.getAttribute(ATTRIBUT_DUREE)).doubleValue();
                        }
                        matriceDistances[i][j] = dureeTotale;
                    } else {
                        matriceDistances[i][j] = Double.MAX_VALUE;
                    }
                }
            }
        }
        return matriceDistances;
    }
}
