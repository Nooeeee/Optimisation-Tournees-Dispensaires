package modele;

import org.graphstream.graph.implementations.SingleGraph;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * @author Bogdan Kamenski
 */
public class AlgoGraspTest {
    
    public AlgoGraspTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of algoGrasp method, of class AlgoGrasp.
     */
    @Test
    public void testAlgoGrasp() {
        SingleGraph graph = Graphe.depuisFichierCSV("src/data/graphe1.csv");
        ResultatTournee resultat = AlgoGrasp.algoGrasp(graph, "Maternité");

        assertNotNull(resultat);
        assertNotNull(resultat.getRoute1());

        assertEquals(6, resultat.getRoute1().size());
        assertNull(resultat.getRoute2());

        assertTrue(resultat.getDureeMax() > 0);
        assertTrue(resultat.getDureeMax() < Double.MAX_VALUE);

    }
    
}
