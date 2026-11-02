package modele;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.graphstream.graph.Node;

/**
 * Classe utilitaire pour générer les fichiers CSV de résultats demandés pour
 * l'évaluation, dans les deux formats : - situation "1 camion" :
 * nomFichier;dureeGlouton;dureeMeilleure;ordre... - situation "2 camions" :
 * nomFichier;dureeCamion1;dureeCamion2;ordre1...;ordre2...
 *
 * Exemple d'utilisation : pour chaque graphe testé, on appelle :
 * GenereCSVobj.ajouterLigne1Camion("grapheEval1",
 * dureeGlouton,resultat1Camion); ou
 * GenereCSVobj.ajouterLigne2Camions("grapheEval1", resultat2Camions); puis à la
 * fin on appelle :
 * GenereCSVobj.ecrireFichier1Camion("resultats1camionEquipeXGroupeY");
 * GenereCSVobj.ecrireFichier2Camions("resultats2camionsEquipeXGroupeY");
 *
 * @author Noe Robert
 */
public class GenereCSV {

    private static final String SEPARATEUR = ";";
    private static final String CHEMIN_FICHIER = "src/fichierEvaluation/";
    private static final String EXTENSION_FICHIER = ".csv";

    private final List<String> lignes1Camion = new ArrayList<>();
    private final List<String> lignes2Camions = new ArrayList<>();

    public GenereCSV() {
    }

    /**
     * Ajoute une ligne pour la situation "1 seul camion".
     *
     * @param nomFichier nom du graphe traité (ex: "grapheEval1")
     * @param dureeGlouton durée obtenue avec l'algorithme glouton
     * @param resultat résultat contenant la meilleure route trouvée (route1)
     */
    public void ajouterLigne1Camion(String nomFichier, double dureeGlouton, ResultatTournee resultat) {
        String ordre = formaterOrdrePourCsv(resultat.getRoute1());

        String ligne = nomFichier + SEPARATEUR
                + dureeGlouton + SEPARATEUR
                + resultat.getDureeMax() + SEPARATEUR
                + ordre;

        lignes1Camion.add(ligne);
    }

    /**
     * Ajoute une ligne pour la situation "2 camions". Sur la ligne générée :
     * durée camion1, durée camion2, puis la route1 (en commençant par 1) suivie
     * directement de la route2 (en recommençant par 1), un sommet par colonne.
     *
     * @param nomFichier nom du graphe traité
     * @param resultat résultat contenant route1 et route2
     */
    public void ajouterLigne2Camions(String nomFichier, ResultatTournee resultat) {
        double duree1 = resultat.getDureeRoute1();
        double duree2 = resultat.getDureeRoute2();
        double dureeMin = resultat.getDureeMax() == duree1 ? duree2 : duree1;

        String ordre1 = formaterOrdrePourCsv(resultat.getRoute1());
        String ordre2 = formaterOrdrePourCsv(resultat.getRoute2());

        String ligne = nomFichier + SEPARATEUR
                + dureeMin + SEPARATEUR
                + resultat.getDureeMax() + SEPARATEUR
                + ordre1 + SEPARATEUR
                + ordre2;

        lignes2Camions.add(ligne);
    }

    /**
     * Formate une route en une suite d'identifiants séparés par ";" (un sommet
     * par colonne dans le CSV).
     */
    private String formaterOrdrePourCsv(List<Node> route) {
        if (route == null || route.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < route.size(); i++) {
            sb.append(route.get(i).getIndex() + 1);
            if (i < route.size() - 1) {
                sb.append(SEPARATEUR);
            }
        }
        return sb.toString();
    }

    /**
     * Écrit le fichier CSV pour la situation "1 camion".
     *
     * @param nomFichier ex: "resultats1camionEquipeXGroupeY"
     * @throws IOException si une erreur est rencontrée lors de l'écriture du
     * fichier CSV.
     */
    public void ecrireFichier1Camion(String nomFichier) throws IOException {
        String entete = "nomFichier;duréeAlgoGlouton1camion;meilleureDurée1camion;ordreMeilleureDurée";
        ecrireLignes(nomFichier, entete, lignes1Camion);
    }

    /**
     * Écrit le fichier CSV pour la situation "2 camions".
     *
     * @param nomFichier ex: "resultats2camionsEquipe5Groupe2"
     * @throws java.io.IOException
     */
    public void ecrireFichier2Camions(String nomFichier) throws IOException {
        String entete = "nomFichier;DuréeCamion1;DuréeCamion2;ordreMeilleureDurée";
        ecrireLignes(nomFichier, entete, lignes2Camions);
    }

    private void ecrireLignes(String nomFichier, String entete, List<String> lignes) throws IOException {
        File fichier = new File(CHEMIN_FICHIER + nomFichier + EXTENSION_FICHIER);
        boolean fichierExiste = fichier.exists() && fichier.length() > 0;

        try (FileWriter writer = new FileWriter(fichier, true)) {
            if (!fichierExiste) {
                writer.write(entete);
                writer.write("\n");
            }

            for (String ligne : lignes) {
                writer.write(ligne);
                writer.write("\n");
            }
        }
        lignes.clear();
    }
}
