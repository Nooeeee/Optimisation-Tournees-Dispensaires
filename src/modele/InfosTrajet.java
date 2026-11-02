package modele;

import org.graphstream.graph.Node;

/**
 * Contient les informations d'un trajet vers un centre médical. Regroupe le
 * centre le plus proche selon deux critères : la durée brute et la durée
 * estimée (tenant compte de la fiabilité).
 *
 * @author Noe Robert
 */
public class InfosTrajet {

    private Node centreDuree;
    private double dureeMini;

    private Node centreDureeEstimee;
    private double dureeEstimee;

    /**
     * Crée un InfosTrajet avec les centres les plus proches selon les deux
     * critères.
     *
     * @param centreDuree le centre le plus proche en durée brute
     * @param dureeMini la durée minimale brute en minutes
     * @param centreDureeEstimee le centre le plus proche en durée estimée
     * @param dureeEstimee la durée minimale estimée en minutes
     */
    public InfosTrajet(Node centreDuree, double dureeMini, Node centreDureeEstimee, double dureeEstimee) {
        this.centreDuree = centreDuree;
        this.dureeMini = dureeMini;
        this.centreDureeEstimee = centreDureeEstimee;
        this.dureeEstimee = dureeEstimee;
    }

    public Node getCentreDuree() {
        return centreDuree;
    }

    public void setCentreDuree(Node centreDuree) {
        this.centreDuree = centreDuree;
    }

    public double getDureeMini() {
        return dureeMini;
    }

    public void setDureeMini(double dureeMini) {
        this.dureeMini = dureeMini;
    }

    public Node getCentreDureeEstimee() {
        return centreDureeEstimee;
    }

    public void setCentreDureeEstimee(Node centreDureeEstimee) {
        this.centreDureeEstimee = centreDureeEstimee;
    }

    public double getDureeEstimee() {
        return dureeEstimee;
    }

    public void setDureeEstimee(double dureeEstimee) {
        this.dureeEstimee = dureeEstimee;
    }
}
