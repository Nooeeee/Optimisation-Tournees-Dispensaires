package modele;

import org.graphstream.algorithm.Dijkstra;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

/**
 * @author Bogdan Kamenski
 */
public class CalculItineraireTest {
    private SingleGraph graphe;
    private CalculItineraire calculItineraire;
    private SingleGraph grapheCSV;
    private CalculItineraire calculItineraireCSV;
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

        for (Node n : nodes)
            n.setAttribute("Type", "Maternité");

        calculItineraire = new CalculItineraire(graphe);

        grapheCSV = Graphe.depuisFichierCSV("src/data/graphe1.csv");
        calculItineraireCSV = new CalculItineraire(grapheCSV);
    }

    @After
    public void tearDown() {
        graphe = null;
        grapheCSV = null;
        calculItineraireCSV = null;
        nodes = null;
    }


    @Test
    public void newInitAlgoDuree() {
        CalculItineraire calcul = new CalculItineraire(graphe);
        Dijkstra dijkstra = calcul.initAlgo("S1", "Duree");

        assertEquals(0.0,
                dijkstra.getPathLength(graphe.getNode("S1")),
                0.001);

        assertEquals(10.0,
                dijkstra.getPathLength(graphe.getNode("S2")),
                0.001);

        // S1 -> S2 -> S4
        assertEquals(15.0,
                dijkstra.getPathLength(graphe.getNode("S4")),
                0.001);

        // S1 -> S2 -> S4 -> S5
        assertEquals(25.0,
                dijkstra.getPathLength(graphe.getNode("S5")),
                0.001);

        // S1 -> S2 -> S3
        assertEquals(30.0,
                dijkstra.getPathLength(graphe.getNode("S3")),
                0.001);
    }

    @Test
    public void newInitAlgoDureeEstimee() {
        CalculItineraire calcul = new CalculItineraire(grapheCSV);
        Dijkstra dijkstra = calcul.initAlgo("S1", "dureeEstimee");

        assertEquals(0.0,
                dijkstra.getPathLength(grapheCSV.getNode("S1")),
                0.001);

        assertEquals(79.8,
                dijkstra.getPathLength(grapheCSV.getNode("S2")),
                0.001);

        assertEquals(74.8,
                dijkstra.getPathLength(grapheCSV.getNode("S4")),
                0.001);

        assertEquals(132.7,
                dijkstra.getPathLength(grapheCSV.getNode("S5")),
                0.001);

        assertEquals(144.8,
                dijkstra.getPathLength(grapheCSV.getNode("S3")),
                0.001);
    }

    @Test
    public void testColorierDeuxChemins() {
        double[] expected = {10.0, 0.0};
        double[] resultat = calculItineraire.colorierDeuxChemins("S1", "S2");
        assertEquals( expected[0], resultat[0], 0.001 );
        assertEquals( expected[1], resultat[1], 0.001 );
    }

    @Test
    public void testColorierDeuxCheminsCSV() {
        double[] expected = {57.0, 57.0};
        double[] resultat = calculItineraireCSV.colorierDeuxChemins("S1", "S2");
        assertEquals( expected[0], resultat[0], 0.001 );
        assertEquals( expected[1], resultat[1], 0.001 );
    }

    @Test
    public void testCentresProchesCSV() {
        HashMap<String, InfosTrajet> map = calculItineraireCSV.centresProches(grapheCSV.getNode("S1"));
        assertEquals("S10", map.get("Maternité").getCentreDuree().getId());
        assertEquals(34.0, map.get("Maternité").getDureeMini(), 0.001);

        assertEquals("S5", map.get("Bloc Opératoire").getCentreDuree().getId());
        assertEquals(85.0, map.get("Bloc Opératoire").getDureeMini(), 0.001);

        assertEquals("S4", map.get("Centre de Nutrition").getCentreDuree().getId());
        assertEquals(44.0, map.get("Centre de Nutrition").getDureeMini(), 0.001);
    }

    @Test
    public void testCentresProches() {
        HashMap<String, InfosTrajet> map = calculItineraire.centresProches(graphe.getNode("S1"));
        try {
            map.get("Maternité").getCentreDuree();
            fail();
        } catch (Exception ignored) {
        }
        assertNull(map.get("Bloc Opératoire"));
        assertNull(map.get("Centre de Nutrition"));
    }
}
