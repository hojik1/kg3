package com.cgvsu.objreader;

import com.cgvsu.NormalCalculator;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

public class NormalCalculatorTest {

    private static final float EPS = 1e-5f;

    private ArrayList<Vector3f> vertices(Vector3f... vectors) {
        return new ArrayList<>(Arrays.asList(vectors));
    }

    private Polygon polygon(Integer... indices) {
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(new ArrayList<>(Arrays.asList(indices)));
        return polygon;
    }

    private ArrayList<Polygon> polygons(Polygon... polygons) {
        return new ArrayList<>(Arrays.asList(polygons));
    }

    @Test
    public void testSingleTriangle() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices, polygons(polygon(0, 1, 2)));

        for (Vector3f normal : result) {
            Assertions.assertTrue(
                    normal.epsilonEquals(new Vector3f(0, 0, 1), EPS));
        }
    }

    @Test
    public void testReversedTriangle() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices, polygons(polygon(0, 2, 1)));

        Assertions.assertTrue(
                result.get(0).epsilonEquals(new Vector3f(0, 0, -1), EPS));
    }

    @Test
    public void testNormalIsNormalized() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(5, 0, 0),
                new Vector3f(0, 7, 0));

        Vector3f result = NormalCalculator.calculatePolygonNormal(
                vertices, polygon(0, 1, 2));

        Assertions.assertEquals(1.0f, result.length(), EPS);
    }

    @Test
    public void testSharedVertexAveragesNormals() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(0, 0, 1));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices,
                polygons(polygon(0, 1, 2), polygon(0, 3, 1)));

        float s = (float) Math.sqrt(0.5);

        Assertions.assertTrue(
                result.get(0).epsilonEquals(new Vector3f(0, s, s), EPS));
        Assertions.assertTrue(
                result.get(2).epsilonEquals(new Vector3f(0, 0, 1), EPS));
        Assertions.assertTrue(
                result.get(3).epsilonEquals(new Vector3f(0, 1, 0), EPS));
    }

    @Test
    public void testQuadUsesFirstThreeVertices() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(1, 1, 0),
                new Vector3f(0, 1, 0));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices, polygons(polygon(0, 1, 2, 3)));

        for (Vector3f normal : result) {
            Assertions.assertTrue(
                    normal.epsilonEquals(new Vector3f(0, 0, 1), EPS));
        }
    }

    @Test
    public void testUnusedVertexHasZeroNormal() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(5, 5, 5));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices, polygons(polygon(0, 1, 2)));

        Assertions.assertTrue(
                result.get(3).epsilonEquals(new Vector3f(0, 0, 0), EPS));
    }

    @Test
    public void testDegeneratePolygonIsIgnored() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 1, 1),
                new Vector3f(2, 2, 2));

        ArrayList<Vector3f> result = NormalCalculator.calculateVertexNormals(
                vertices, polygons(polygon(0, 1, 2)));

        for (Vector3f normal : result) {
            Assertions.assertTrue(
                    normal.epsilonEquals(new Vector3f(0, 0, 0), EPS));
            Assertions.assertFalse(Float.isNaN(normal.x));
        }
    }

    @Test
    public void testEmptyModel() {
        ArrayList<Vector3f> result =
                NormalCalculator.calculateVertexNormals(
                        new ArrayList<>(), new ArrayList<>());

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void testPolygonWithTwoVertices() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0));

        Polygon polygon = new Polygon();
        polygon.getVertexIndices().add(0);
        polygon.getVertexIndices().add(1);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> NormalCalculator.calculateVertexNormals(
                        vertices, polygons(polygon)));
    }

    @Test
    public void testIndexOutOfRange() {
        ArrayList<Vector3f> vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> NormalCalculator.calculateVertexNormals(
                        vertices, polygons(polygon(0, 1, 5))));
    }

    @Test
    public void testApplyToModelSetsNormalIndices() {
        Model model = new Model();
        model.vertices = vertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));
        model.polygons = polygons(polygon(0, 1, 2));

        NormalCalculator.applyToModel(model);

        Assertions.assertEquals(3, model.normals.size());
        Assertions.assertEquals(
                Arrays.asList(0, 1, 2),
                model.polygons.get(0).getNormalIndices());
    }
}