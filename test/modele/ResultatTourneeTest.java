package modele;

import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

import java.util.ArrayList;
import java.util.List;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import org.junit.Before;
import org.junit.Test;

/**
 * @author Ewen Fournier
 */
public class ResultatTourneeTest {

    private SingleGraph graphe;
    private Node s1, s2, s3;

    @Before
    public void setUp() {
        // Graphe simple S1 --> (10)--> S2 --(20)--> S3
        graphe = new SingleGraph("test");
        s1 = graphe.addNode("S1");
        s2 = graphe.addNode("S2");
        s3 = graphe.addNode("S3");

        graphe.addEdge("S1-S2", "S1", "S2").setAttribute("Duree", 10);
        graphe.addEdge("S2-S3", "S2", "S3").setAttribute("Duree", 20);
    }


    @Test
    public void dureeRouteNull() {
        assertEquals(0.0, ResultatTournee.calculerDureeReelle(null));
    }

    @Test
    public void dureeRouteVide() {
        assertEquals(0.0, ResultatTournee.calculerDureeReelle(new ArrayList<>()));
    }

    @Test
    public void dureeUnSeulNoeud() {
        List<Node> route = new ArrayList<>();
        route.add(s1);
        assertEquals(0.0, ResultatTournee.calculerDureeReelle(route));
    }

    @Test
    public void dureeDeuxNoeuds() {
        List<Node> route = new ArrayList<>();
        route.add(s1);
        route.add(s2);
        assertEquals(10.0, ResultatTournee.calculerDureeReelle(route));
    }

    @Test
    public void dureeTroisNoeuds() {
        List<Node> route = new ArrayList<>();
        route.add(s1);
        route.add(s2);
        route.add(s3);
        assertEquals(30.0, ResultatTournee.calculerDureeReelle(route));
    }

    @Test
    public void dureeAreteManquante() {
        List<Node> route = new ArrayList<>();
        route.add(s1);
        route.add(s3); // pas directement connectés
        assertEquals(Double.MAX_VALUE, ResultatTournee.calculerDureeReelle(route));
    }


    @Test
    public void dureeMaxDeuxRoutes() {
        ArrayList<Node> route1 = new ArrayList<>();
        route1.add(s1);
        route1.add(s2); // durée = 10

        ArrayList<Node> route2 = new ArrayList<>();
        route2.add(s2);
        route2.add(s3); // durée = 20

        ResultatTournee resultat = new ResultatTournee(route1, route2, 0);
        resultat.recalculerDureeMaxDepuisRoutes();
        assertEquals(20.0, resultat.getDureeMax());
    }

    @Test
    public void dureeMaxSansRoute2() {
        ArrayList<Node> route1 = new ArrayList<>();
        route1.add(s1);
        route1.add(s2); // durée = 10

        ResultatTournee resultat = new ResultatTournee(route1, null, 0);
        resultat.recalculerDureeMaxDepuisRoutes();
        assertEquals(10.0, resultat.getDureeMax());
    }


    @Test
    public void route1NullDevientListeVide() {
        ResultatTournee resultat = new ResultatTournee(null, null, 0);
        assertNotNull(resultat.getRoute1());
        assertTrue(resultat.getRoute1().isEmpty());
    }

    @Test
    public void route2NullResteNull() {
        ResultatTournee resultat = new ResultatTournee(new ArrayList<>(), null, 0);
        assertNull(resultat.getRoute2());
    }
}