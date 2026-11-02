package modele;

import java.util.ArrayList;
import java.util.List;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Node;

/**
 * Représente le résultat d'un algorithme de calcul de tournée(s) de camions :
 * une ou deux routes (séquences ordonnées de nœuds à parcourir) accompagnées de
 * la durée du trajet le plus long parmi elles (durée maximale).
 *
 * Selon l'algorithme utilisé, seule  route1 peut être renseignée (cas
 * d'un seul camion) ou les deux routes peuvent l'être (cas de deux camions
 * partageant la tournée).
 *
 * @author Ewen Fournier
 */
public class ResultatTournee {

    private ArrayList<Node> route1;
    private ArrayList<Node> route2;
    private double dureeRoute1;
    private double dureeRoute2;
    private double dureeMax;

    /**
     * Crée un ResultatTournee avec une ou deux routes et la durée maximale. Si
     * route1 est null, elle est initialisée à une liste vide.
     *
     * @param route1 la route du premier camion
     * @param route2 la route du second camion (null si un seul camion)
     * @param dureeMax la durée du trajet le plus long
     */
    public ResultatTournee(ArrayList<Node> route1, ArrayList<Node> route2, double dureeMax) {
        if (route1 == null) {
            this.route1 = new ArrayList<>();
        } else {
            this.route1 = route1;
        }

        this.route2 = route2;

        this.dureeMax = dureeMax;
    }

    /**
     * Calcule la durée réelle d'une route en sommant les durées des arêtes.
     *
     * @param route la liste ordonnée de nœuds à parcourir
     * @return la durée totale en minutes, ou Double.MAX_VALUE si une arête est
     * manquante
     */
    public static double calculerDureeReelle(List<Node> route) {
        if (route == null) {
            return 0.0;
        }
        if (route.size() <= 1) {
            return 0.0;
        }

        double total = 0.0;

        for (int i = 0; i < route.size() - 1; i++) {
            Edge e = route.get(i).getEdgeBetween(route.get(i + 1));
            if (e == null) {
                return Double.MAX_VALUE;
            }

            int dureeArete = (int) e.getAttribute("Duree");
            total += dureeArete;
        }

        return total;
    }

    /**
     * Construit une représentation textuelle lisible d'une route, sous la forme
     * d'une chaîne des identifiants des nœuds séparés par "->".
     *
     * @param route la liste ordonnée de nœuds à formater
     * @return la chaîne représentant le chemin, ou vide si la route
     * est null ou vide
     */
    public static String formaterChemin(List<Node> route) {
        if (route == null || route.isEmpty()) {
            return "(vide)";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < route.size(); i++) {
            sb.append(route.get(i).getId());
            if (i < route.size() - 1) {
                sb.append(" -> ");
            }
        }

        return sb.toString();
    }

    public ArrayList<Node> getRoute1() {
        return route1;
    }

    public void setRoute1(ArrayList<Node> route1) {
        this.route1 = route1;
    }

    public ArrayList<Node> getRoute2() {
        return route2;
    }

    public void setRoute2(ArrayList<Node> route2) {
        this.route2 = route2;
    }

    public double getDureeMax() {
        return dureeMax;
    }

    public void setDureeMax(double dureeMax) {
        this.dureeMax = dureeMax;
    }

    public double getDureeRoute1() {
        return dureeRoute1;
    }

    public void setDureeRoute1(double dureeRoute1) {
        this.dureeRoute1 = dureeRoute1;
    }

    public double getDureeRoute2() {
        return dureeRoute2;
    }

    public void setDureeRoute2(double dureeRoute2) {
        this.dureeRoute2 = dureeRoute2;
    }

    /**
     * Recalcule et met à jour dureeMax à partir des routes actuelles.
     */
    public void recalculerDureeMaxDepuisRoutes() {
        double d1 = calculerDureeReelle(route1);
        double d2 = 0.0;

        if (route2 != null) {
            d2 = calculerDureeReelle(route2);
        }

        this.dureeMax = Math.max(d1, d2);
    }
}
