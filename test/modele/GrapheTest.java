package modele;

import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * @author Ewen Fournier
 */
public class GrapheTest {

    @Test
    public void aleatoireNombreNoeuds() {
        SingleGraph graphe = Graphe.aleatoire(10);
        assertEquals(10, graphe.getNodeCount());
    }

    @Test
    public void aleatoireGrapheNonVide() {
        SingleGraph graphe = Graphe.aleatoire(5);
        assertTrue(graphe.getNodeCount() > 0);
    }

    @Test
    public void aleatoireADesAretes() {
        // Avec 10 noeuds, très peu probable d'avoir 0 arête
        SingleGraph graphe = Graphe.aleatoire(10);
        assertTrue(graphe.getEdgeCount() > 0);
    }

    @Test
    public void aleatoireNoeudsOntUnType() {
        SingleGraph graphe = Graphe.aleatoire(10);
        for (Node noeud : graphe) {
            assertNotNull(noeud.getAttribute("Type"));
        }
    }

    @Test
    public void aleatoireTypesValides() {
        SingleGraph graphe = Graphe.aleatoire(20);
        for (Node noeud : graphe) {
            String type = noeud.getAttribute("Type");
            assertTrue(
                    type.equals("Maternité")
                    || type.equals("Bloc Opératoire")
                    || type.equals("Centre de Nutrition")
            );
        }
    }

    @Test
    public void compteursOmmeEgaleNbNoeuds() {
        SingleGraph graphe = Graphe.aleatoire(15);
        int[] compteurs = Graphe.mettreAJourCompteurs(graphe);
        assertEquals(graphe.getNodeCount(), compteurs[0] + compteurs[1] + compteurs[2]);
    }

    @Test
    public void compteursNonNegatifs() {
        SingleGraph graphe = Graphe.aleatoire(10);
        int[] compteurs = Graphe.mettreAJourCompteurs(graphe);
        assertTrue(compteurs[0] >= 0);
        assertTrue(compteurs[1] >= 0);
        assertTrue(compteurs[2] >= 0);
    }

    @Test
    public void compteursGrapheVide() {
        SingleGraph graphe = new SingleGraph("vide");
        int[] compteurs = Graphe.mettreAJourCompteurs(graphe);
        assertEquals(0, compteurs[0]);
        assertEquals(0, compteurs[1]);
        assertEquals(0, compteurs[2]);
    }
}
