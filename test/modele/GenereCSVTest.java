package modele;

import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import static org.junit.Assert.fail;

/**
 * @author Bogdan Kamenski
 */
public class GenereCSVTest {
    private GenereCSV genereCSV;
    private SingleGraph graph;

    @Before
    public void setUp() {
        genereCSV = new GenereCSV();
        graph = Graphe.depuisFichierCSV("src/data/graphe1.csv");
    }

    @After
    public void tearDown() {
        genereCSV = null;
        graph = null;
    }

    @Test
    public void test1Camion() {
        ArrayList<Node> nodes = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            nodes.add(graph.getNode(i));

        ResultatTournee resultat = new ResultatTournee(nodes, null, 1.0);

        genereCSV.ajouterLigne1Camion("fic", 2.0, resultat);

        try {
            genereCSV.ecrireFichier1Camion("nom");
        } catch (IOException e) {
            fail();
        }

        File file = new File("src/fichierEvaluation/nom.csv");
        if (! file.exists())
            fail();
    }

    @Test
    public void test2Camion() {
        ArrayList<Node> nodes = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            nodes.add(graph.getNode(i));

        ResultatTournee resultat = new ResultatTournee(nodes, null, 1.0);

        genereCSV.ajouterLigne2Camions("fic", resultat);

        try {
            genereCSV.ecrireFichier2Camions("nom2");
        } catch (IOException e) {
            fail();
        }

        File file = new File("src/fichierEvaluation/nom2.csv");
        if (! file.exists())
            fail();
    }
}
