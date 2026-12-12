package com.cgvsu;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;

public class NormalCalculator {

    public static Vector3f calculatePolygonNormal(
            ArrayList<Vector3f> vertices, Polygon polygon) {

        ArrayList<Integer> indices = polygon.getVertexIndices();

        if (indices.size() < 3) {
            throw new IllegalArgumentException(
                    "Polygon must contain at least three vertices");
        }

        for (int index : indices) {
            if (index < 0 || index >= vertices.size()) {
                throw new IllegalArgumentException(
                        "Vertex index is out of range");
            }
        }

        Vector3f a = vertices.get(indices.get(0));
        Vector3f b = vertices.get(indices.get(1));
        Vector3f c = vertices.get(indices.get(2));

        float abX = b.x - a.x;
        float abY = b.y - a.y;
        float abZ = b.z - a.z;

        float acX = c.x - a.x;
        float acY = c.y - a.y;
        float acZ = c.z - a.z;

        Vector3f normal = new Vector3f(
                abY * acZ - abZ * acY,
                abZ * acX - abX * acZ,
                abX * acY - abY * acX
        );

        float length = normal.length();

        if (length < 1e-7f) {
            return new Vector3f(0, 0, 0);
        }

        normal.normalize();
        return normal;
    }

    public static ArrayList<Vector3f> calculateVertexNormals(
            ArrayList<Vector3f> vertices,
            ArrayList<Polygon> polygons) {

        ArrayList<Vector3f> normals = new ArrayList<>();

        for (int i = 0; i < vertices.size(); i++) {
            normals.add(new Vector3f(0, 0, 0));
        }

        for (Polygon polygon : polygons) {
            Vector3f polygonNormal =
                    calculatePolygonNormal(vertices, polygon);

            for (int index : polygon.getVertexIndices()) {
                normals.get(index).add(polygonNormal);
            }
        }

        for (Vector3f normal : normals) {
            normal.normalize();
        }

        return normals;
    }

    public static void applyToModel(Model model) {
        model.normals = calculateVertexNormals(
                model.vertices,
                model.polygons
        );

        for (Polygon polygon : model.polygons) {
            polygon.setNormalIndices(
                    new ArrayList<>(polygon.getVertexIndices())
            );
        }
    }
}