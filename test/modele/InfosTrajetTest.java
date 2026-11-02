package modele;

import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * @author Bogdan Kamenski
 */
public class InfosTrajetTest {
    private InfosTrajet infosTrajet;
    private SingleGraph graph;

    @Before
    public void setUp() {
        graph = new SingleGraph("InfosTrajet");
        Node a = graph.addNode("A");
        Node b = graph.addNode("B");
        infosTrajet = new InfosTrajet(a, 1, b, 2);
    }

    @After
    public void tearDown() {
        infosTrajet = null;
    }


    @Test
    public void testInfosTrajet() {
        assertNotNull(infosTrajet);
    }

    @Test
    public void testInfosTrajetGetters() {
        assertEquals(graph.getNode("A"), infosTrajet.getCentreDuree());
        assertEquals(graph.getNode("B"), infosTrajet.getCentreDureeEstimee());
        assertEquals(1, infosTrajet.getDureeMini(), 0.001);
        assertEquals(2, infosTrajet.getDureeEstimee(), 0.001);
    }

    @Test
    public void testInfosTrajetSetters() {
        infosTrajet.setCentreDuree(graph.getNode("B"));
        assertEquals(graph.getNode("B"), infosTrajet.getCentreDuree());
        infosTrajet.setCentreDureeEstimee(graph.getNode("A"));
        assertEquals(graph.getNode("A"), infosTrajet.getCentreDureeEstimee());
        infosTrajet.setDureeMini(3);
        assertEquals(3, infosTrajet.getDureeMini(), 0.001);
        infosTrajet.setDureeEstimee(4);
        assertEquals(4, infosTrajet.getDureeEstimee(), 0.001);
    }
}
