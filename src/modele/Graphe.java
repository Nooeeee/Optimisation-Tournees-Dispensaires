package modele;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Scanner;
import org.graphstream.algorithm.ConnectedComponents;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

/**
 * Classe utilitaire responsable de la construction des graphes utilisés par
 * l'application : chargement d'un graphe depuis un fichier CSV au format du
 * projet, ou génération d'un graphe aléatoire connexe.
 *
 * Gère également la mise en forme visuelle des graphes (couleurs et labels des
 * nœuds selon leur type, feuille de style des arêtes).
 *
 * @author Noe Robert (Récupération des données), Ewen Fournier (Graphe
 * aléatoire + coloration graphe/aretes)
 */
public class Graphe {

    /**
     * Ajoute un nœud au graphe et lui affecte son attribut "Type".
     *
     * Le paramètre  type accepte soit un code court ("M", "O", "N") qui
     * est alors traduit en libellé complet, soit directement un libellé complet
     * (ex. "Maternité"), qui est dans ce cas utilisé tel quel.
     *
     * @param graphe le graphe dans lequel ajouter le nœud
     * @param id l'identifiant du nœud, ex. "S1", "S2", ...
     * @param type le type du centre : code court ("M" = Maternité, "O" = Bloc
     * Opératoire, "N" = Centre de Nutrition) ou libellé complet déjà renseigné
     */
    private static void ajouterNoeud(SingleGraph graphe, String id, String type) {
        graphe.addNode(id);
        switch (type) {
            case "M":
                graphe.getNode(id).setAttribute("Type", "Maternité");
                break;
            case "O":
                graphe.getNode(id).setAttribute("Type", "Bloc Opératoire");
                break;
            case "N":
                graphe.getNode(id).setAttribute("Type", "Centre de Nutrition");
                break;
            default:
                graphe.getNode(id).setAttribute("Type", type);
                break;
        }
    }

    /**
     * Ajoute une arête entre deux sommets et calcule ses attributs : durée et
     * distance réelles, fiabilité du trajet, et une "durée estimée" pénalisée
     * en fonction de la fiabilité (plus la fiabilité est faible, plus la durée
     * estimée est dégradée ; en dessous de 25% de fiabilité, le trajet est
     * considéré comme infaisable).
     *
     * @param graphe le graphe dans lequel ajouter l'arête
     * @param sommetDepart l'identifiant du sommet de départ
     * @param sommetArrive l'identifiant du sommet d'arrivée
     * @param fiabilite la fiabilité du trajet, exprimée en pourcentage (0 à
     * 100)
     * @param distance la distance du trajet, en km
     * @param duree la durée réelle du trajet, en minutes
     */
    private static void ajouterArete(SingleGraph graphe, String sommetDepart, String sommetArrive, double fiabilite, int distance, int duree) {
        Edge arete = graphe.addEdge(sommetDepart + "-" + sommetArrive, sommetDepart, sommetArrive);
        arete.setAttribute("Fiabilite", fiabilite);
        arete.setAttribute("Distance", distance);
        arete.setAttribute("Duree", duree);

        if (fiabilite / 100 < 0.25) {
            arete.setAttribute("dureeEstimee", Double.MAX_VALUE);
        } else {
            fiabilite = fiabilite / 10;
            arete.setAttribute("dureeEstimee", duree * (20 - fiabilite) / 10);
        }
    }

    /**
     * Affecte à chaque nœud du graphe sa classe de style graphique
     * ( ui.class) et son label ( ui.label) en fonction de son
     * type de centre (Maternité, Bloc Opératoire, ou Centre de Nutrition par
     * défaut).
     *
     * @param graphe le graphe dont les nœuds doivent être colorés
     */
    private static void colorationNoeuds(SingleGraph graphe) {
        for (Node n : graphe) {
            // Utilisation d'une vérification sécurisée pour éviter les NullPointerException
            if ("Maternité".equals(n.getAttribute("Type"))) {
                n.setAttribute("ui.class", "maternite");
                n.setAttribute("ui.label", "🚼");
            } else if ("Bloc Opératoire".equals(n.getAttribute("Type"))) {
                n.setAttribute("ui.class", "bloc");
                n.setAttribute("ui.label", "✂");
            } else {
                n.setAttribute("ui.class", "nutri");
                n.setAttribute("ui.label", "🍎");
            }
        }
    }

    /**
     * Applique la feuille de style CSS du projet à toutes les arêtes du graphe,
     * pour leur affichage graphique.
     *
     * @param graphe le graphe dont les arêtes doivent être stylées
     */
    private static void colorationAretes(SingleGraph graphe) {
        for (int i = 0; i < graphe.getEdgeCount(); i++) {
            graphe.getEdge(i).setAttribute("ui.stylesheet", "/style/style.css");
        }
    }

    /**
     * Construit un graphe à partir d'un fichier CSV au format du projet.
     *
     * @param nomFichier le chemin vers le fichier CSV
     * @return le graphe chargé et mis en forme
     * @throws RuntimeException si le fichier est introuvable ou mal formaté
     */
    public static SingleGraph depuisFichierCSV(String nomFichier) {
        SingleGraph graphe = new SingleGraph(nomFichier);
        chargerNoeuds(graphe, nomFichier);
        chargerAretes(graphe, nomFichier);
        colorationNoeuds(graphe);
        colorationAretes(graphe);
        return graphe;
    }

    /**
     * Lit le fichier CSV et crée un nœud du graphe pour chaque ligne valide
     * (lignes non vides et ne commençant pas par "//", qui sont traitées comme
     * des commentaires). Chaque ligne doit avoir le format  id;type;,
     * seules les deux premières colonnes étant utilisées ici.
     *
     * @param graphe le graphe dans lequel insérer les nœuds
     * @param nomFichier le chemin vers le fichier CSV à lire
     * @throws RuntimeException si le fichier est introuvable ou illisible
     */
    private static void chargerNoeuds(SingleGraph graphe, String nomFichier) {
        try {
            FileInputStream file = new FileInputStream(nomFichier);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNext()) {
                String ligneCSV = scanner.nextLine();
                if (!ligneCSV.startsWith("//") && !ligneCSV.isBlank()) {
                    String[] ligne = ligneCSV.split(";");
                    ajouterNoeud(graphe, ligne[0], ligne[1]);
                }
            }
            scanner.close();
        } catch (FileNotFoundException exception) {
            throw new RuntimeException("Erreur lors du chargement du fichier : " + nomFichier, exception);
        }
    }

    /**
     * Lit le fichier CSV une seconde fois et crée les arêtes du graphe à partir
     * des colonnes situées après les deux premières colonnes (identifiant et
     * type de chaque sommet). Le fichier doit suivre une structure de matrice :
     * pour la ligne du sommet d'indice  indSommet, chaque colonne
     * suivante à partir de l'indice 2 décrit le trajet vers le sommet
     * correspondant, au format  "fiabilite,distance,duree", ou
     *  "0" si aucun trajet direct n'existe entre les deux sommets.
     *
     * @param graphe le graphe dans lequel insérer les arêtes (les nœuds doivent
     * déjà avoir été créés via chargerNoeuds)
     * @param nomFichier le chemin vers le fichier CSV à lire
     * @throws RuntimeException si le fichier est introuvable, illisible, ou mal
     * formaté (valeurs non numériques par exemple)
     */
    private static void chargerAretes(SingleGraph graphe, String nomFichier) {
        try {
            FileInputStream file = new FileInputStream(nomFichier);
            Scanner scanner = new Scanner(file);
            int indSommet = 1;
            while (scanner.hasNext()) {
                String ligneCSV = scanner.nextLine();
                if (!ligneCSV.startsWith("//") && !ligneCSV.isBlank()) {
                    String[] sommetSi = ligneCSV.split(";");
                    // Début à 2 car format : Si;M;... (tab[2] = 1ère arete)
                    for (int indArete = indSommet + 2; indArete < sommetSi.length; indArete++) {
                        if (!sommetSi[indArete].equals("0")) {
                            String[] infosArete = sommetSi[indArete].split(",");
                            double fiabilite = Double.parseDouble(infosArete[0].trim()) * 10;
                            int distance = Integer.parseInt(infosArete[1].trim());
                            int duree = Integer.parseInt(infosArete[2].trim());
                            ajouterArete(graphe, "S" + indSommet, "S" + (indArete - 1), fiabilite, distance, duree);
                        }
                    }
                    indSommet++;
                }
            }
            scanner.close();
        } catch (Exception exception) {
            throw new RuntimeException("Erreur lors du chargement du fichier : " + nomFichier, exception);
        }
    }

    /**
     * Génère un graphe aléatoire connexe de n sommets. Types tirés
     * aléatoirement (60% Maternité, 20% Bloc, 20% Nutrition). Arêtes créées
     * avec une probabilité de 1/5.
     *
     * @param n le nombre de sommets à générer
     * @return le graphe généré et mis en forme
     */
    public static SingleGraph aleatoire(int n) {
        SingleGraph graphe = new SingleGraph("Random");
        genererNoeuds(graphe, n);
        genererAretes(graphe);
        genererAttributsAretes(graphe);
        colorationNoeuds(graphe);
        colorationAretes(graphe);
        return graphe;
    }

    /**
     * Génère  n nœuds identifiés "S1" à "Sn", chacun avec un type tiré
     * aléatoirement : 60% de chance d'être "Maternité", 20% "Bloc Opératoire",
     * 20% "Centre de Nutrition".
     *
     * @param graphe le graphe dans lequel ajouter les nœuds
     * @param n le nombre de nœuds à générer
     */
    private static void genererNoeuds(SingleGraph graphe, int n) {
        for (int i = 1; i <= n; i++) {
            double chance = Math.random();
            String type;
            if (chance < 0.6) {
                type = "Maternité";
            } else if (chance < 0.8) {
                type = "Bloc Opératoire";
            } else {
                type = "Centre de Nutrition";
            }
            ajouterNoeud(graphe, "S" + i, type);
        }
    }

    /**
     * Génère aléatoirement les arêtes entre les nœuds du graphe : chaque paire
     * de nœuds distincts a une probabilité de 1/5 d'être reliée. Une fois les
     * arêtes tirées, vérifie la connexité du graphe via
     * ConnectedComponents et, si certains nœuds sont isolés de la
     * composante principale (composante géante), les y relie un par un en
     * ajoutant une arête depuis un nœud de la composante principale, jusqu'à
     * obtenir un graphe entièrement connexe.
     *
     * @param graphe le graphe dont les nœuds ont déjà été générés (via
     * genererNoeuds), et dans lequel ajouter les arêtes
     */
    private static void genererAretes(SingleGraph graphe) {
        for (Node n1 : graphe) {
            for (Node n2 : graphe) {
                String id1 = n1.getId();
                String id2 = n2.getId();
                if (id1.compareTo(id2) > 0) {
                    double chance = Math.random();
                    if (chance < 0.2) {
                        graphe.addEdge(id1 + "-" + id2, id1, id2);
                    }
                }
            }
        }
        ConnectedComponents composantesConnexes = new ConnectedComponents();
        composantesConnexes.init(graphe);
        // Vérfie et rend le graphe connexe si nécessaire
        if (composantesConnexes.getConnectedComponentsCount() > 0) {
            Node noeudConnecteur = null;
            int i = 0;
            while (noeudConnecteur == null && i < graphe.getNodeCount()) {
                if (composantesConnexes.getGiantComponent().contains(graphe.getNode(i))) {
                    noeudConnecteur = graphe.getNode(i);
                }
                i++;
            }
            for (int j = 0; j < graphe.getNodeCount(); j++) {
                if (!(composantesConnexes.getGiantComponent().contains(graphe.getNode(j)))) {
                    graphe.addEdge(noeudConnecteur + "-" + graphe.getNode(j), noeudConnecteur, graphe.getNode(j));
                    composantesConnexes.init(graphe);
                    if (composantesConnexes.getConnectedComponentsCount() == 1) {
                        j = graphe.getNodeCount();
                    }
                }
            }
        }
    }

    /**
     * Affecte aléatoirement à chaque arête du graphe ses attributs : une
     * fiabilité entre 20% et 100% (arrondie à 1 chiffre après la virgule), une
     * distance entre 10 et 50 km, et une durée entre 10 et 120 minutes. Calcule
     * également une "durée estimée" pénalisée selon la même logique que
     * ajouterArete (trajet considéré infaisable en dessous de 25% de
     * fiabilité).
     *
     * @param graphe le graphe dont les arêtes ont déjà été générées (via
     * genererAretes), et dont les attributs doivent être renseignés
     */
    private static void genererAttributsAretes(SingleGraph graphe) {
        for (Edge edge : graphe.getEachEdge()) {
            double fiab = 20 + Math.random() * 80.0;
            fiab = Math.round(fiab * 10.0) / 10.0; // arrondi 1 chiffre après virgule

            int distance = (int) (10 + Math.random() * 41);
            int duree = (int) (10 + Math.random() * 111);

            edge.setAttribute("Fiabilite", fiab);
            edge.setAttribute("Distance", distance);
            edge.setAttribute("Duree", duree);

            if (fiab / 100 < 0.25) {
                edge.setAttribute("dureeEstimee", Double.MAX_VALUE);
            } else {
                double fiabilite = fiab / 10;
                edge.setAttribute("dureeEstimee", duree * (20 - fiabilite) / 10);
            }
        }
    }

    /**
     * Compte le nombre de nœuds par type dans le graphe.
     *
     * @param graphe le graphe à analyser
     * @return un tableau de 3 entiers : [0] Maternités, [1] Blocs Opératoires,
     * [2] Centres de Nutrition
     */
    public static int[] mettreAJourCompteurs(SingleGraph graphe) {

        int[] compteur = new int[3];

        for (Node n : graphe) {
            if (n.getAttribute("Type").equals("Maternité")) {
                compteur[0]++;
            } else if (n.getAttribute("Type").equals("Bloc Opératoire")) {
                compteur[1]++;
            } else {
                compteur[2]++;
            }
        }
        return compteur;
    }
}
