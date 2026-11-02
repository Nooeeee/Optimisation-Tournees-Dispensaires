package modele;

import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

/**
 * @author Bogdan Kamenski
 */
public class AlgorithmesTest {
    private SingleGraph graphe;
    private Node[] nodes;

    @Before
    public void setUp() {
        // S1 --(10)-- S2 --(20)-- S3
        //   \         |(5)        |(10)
        //    --(20)-- S4 --(10)-- S5
        graphe = new SingleGraph("test");

        nodes = new Node[5];
        for (int i = 1; i <= 5; i++)
            nodes[i-1] = graphe.addNode("S"+i);

        graphe.addEdge("S1-S2", "S1", "S2").setAttribute("Duree", 10);
        graphe.addEdge("S2-S3", "S2", "S3").setAttribute("Duree", 20);
        graphe.addEdge("S1-S4", "S1", "S4").setAttribute("Duree", 20);
        graphe.addEdge("S2-S4", "S2", "S4").setAttribute("Duree", 5);
        graphe.addEdge("S4-S5", "S4", "S5").setAttribute("Duree", 10);
        graphe.addEdge("S3-S5", "S3", "S5").setAttribute("Duree", 10);

        for (Node n : nodes) {
            n.setAttribute("Type", "Maternité");

        }
    }

    @After
    public void tearDown() {
        graphe = null;
        nodes = null;
    }


    @Test
    public void algoUnCamionTest() {
        SingleGraph singleGraph = Graphe.depuisFichierCSV("./src/data/graphe1.csv");
        ResultatTournee resultatTournee = Algorithmes.algoUnCamion(singleGraph);
        ResultatTournee resultatTournee2 = Algorithmes.algoUnCamion(graphe);

        ArrayList<Node> listeResultatTournee = new ArrayList<>();
        listeResultatTournee.add( graphe.getNode("S1") );
        listeResultatTournee.add( graphe.getNode("S2") );
        listeResultatTournee.add( graphe.getNode("S4") );
        listeResultatTournee.add( graphe.getNode("S5") );
        listeResultatTournee.add( graphe.getNode("S3") );

        assertEquals(listeResultatTournee, resultatTournee2.getRoute1());
        assertEquals(35.0, resultatTournee2.getDureeMax(), 0.001);

        ArrayList<Node> listeResultatTournee2 = new ArrayList<>();
        listeResultatTournee2.add( singleGraph.getNode("S1") );
        listeResultatTournee2.add( singleGraph.getNode("S10") );
        listeResultatTournee2.add( singleGraph.getNode("S4") );
        listeResultatTournee2.add( singleGraph.getNode("S2") );
        listeResultatTournee2.add( singleGraph.getNode("S3") );
        listeResultatTournee2.add( singleGraph.getNode("S6") );
        listeResultatTournee2.add( singleGraph.getNode("S5") );
        listeResultatTournee2.add( singleGraph.getNode("S7") );
        listeResultatTournee2.add( singleGraph.getNode("S9") );
        listeResultatTournee2.add( singleGraph.getNode("S3") );
        listeResultatTournee2.add( singleGraph.getNode("S2") );
        listeResultatTournee2.add( singleGraph.getNode("S8") );

        assertEquals(listeResultatTournee2, resultatTournee.getRoute1());
        assertEquals(530.0, resultatTournee.getDureeMax(), 0.001);
    }

    @Test
    public void algoUnCamionOptiTest() {
        SingleGraph singleGraph = Graphe.depuisFichierCSV("./src/data/graphe1.csv");
        ResultatTournee resultatTournee = Algorithmes.algoUnCamionOpti(singleGraph);
        ResultatTournee resultatTournee2 = Algorithmes.algoUnCamionOpti(graphe);

        ArrayList<Node> listeResultatTournee = new ArrayList<>();
        listeResultatTournee.add( graphe.getNode("S1") );
        listeResultatTournee.add( graphe.getNode("S2") );
        listeResultatTournee.add( graphe.getNode("S4") );
        listeResultatTournee.add( graphe.getNode("S5") );
        listeResultatTournee.add( graphe.getNode("S3") );

        assertEquals(listeResultatTournee, resultatTournee2.getRoute1());
        assertEquals(35.0, resultatTournee2.getDureeMax(), 0.001);

        ArrayList<Node> listeResultatTournee2 = new ArrayList<>();
        listeResultatTournee2.add( singleGraph.getNode("S1") );
        listeResultatTournee2.add( singleGraph.getNode("S10") );
        listeResultatTournee2.add( singleGraph.getNode("S4") );
        listeResultatTournee2.add( singleGraph.getNode("S5") );
        listeResultatTournee2.add( singleGraph.getNode("S7") );
        listeResultatTournee2.add( singleGraph.getNode("S9") );
        listeResultatTournee2.add( singleGraph.getNode("S3") );
        listeResultatTournee2.add( singleGraph.getNode("S6") );
        listeResultatTournee2.add( singleGraph.getNode("S3") );
        listeResultatTournee2.add( singleGraph.getNode("S2") );
        listeResultatTournee2.add( singleGraph.getNode("S2") );
        listeResultatTournee2.add( singleGraph.getNode("S8") );

        assertEquals(listeResultatTournee2, resultatTournee.getRoute1());
        assertEquals(411.0, resultatTournee.getDureeMax(), 0.001);
    }

    @Test
    public void algo2OptTest() {
        Node[] result = Algorithmes.algo2opt(nodes, Algorithmes.creerMatriceAdjacence(graphe));
        Node[] expected = { nodes[0], nodes[1], nodes[2], nodes[3], nodes[4] };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testAlgo2camionsNull() {
        SingleGraph graph = new SingleGraph("test");
        Node s1 = graph.addNode("S1");
        Node s2 = graph.addNode("S2");
        graph.addEdge("S1-S2", "S1", "S2").setAttribute("Duree", 10.0);
        Node[] ordreParcours = { s1, s2 };
        ResultatTournee resultat =
                Algorithmes.algo2camions(graph, ordreParcours, null);

        assertEquals(2, resultat.getRoute1().size());
        assertTrue(resultat.getRoute2().isEmpty());

        assertEquals(s1, resultat.getRoute1().get(0));
        assertEquals(s2, resultat.getRoute1().get(1));

        assertTrue(resultat.getDureeMax() >= 0);
    }

    @Test
    public void algo2camions() {
        ResultatTournee resultatTournee = Algorithmes.algo2camions(graphe, nodes, "Maternité");
        String[] list = {"S1", "S2", "S3"};
        for (int i = 0; i < resultatTournee.getRoute1().size(); i++) {
            assertEquals(list[i], resultatTournee.getRoute1().get(i).getId());
        }
    }

    @Test
    public void testCreerMatriceAdjacence() {
        double[][] matrice = Algorithmes.creerMatriceAdjacence(graphe);

        assertEquals(0.0, matrice[0][0], 0.001);
        assertEquals(10.0, matrice[0][1], 0.001);
        assertEquals(15.0, matrice[0][3], 0.001);
        assertEquals(25.0, matrice[0][4], 0.001);
        assertEquals(30.0, matrice[0][2], 0.001);
        assertEquals(matrice[0][1], matrice[1][0], 0.001);
    }
}
