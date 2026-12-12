import javax.vecmath.Vector3f;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class NormalCalculator {

    public static ArrayList<Vector3f> calculateVertexNormals(ArrayList<Vector3f> vertices, ArrayList<Polygon> polygons) {
        ArrayList<Vector3f> normals = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            normals.add(new Vector3f(0, 0, 0));
        }

        for (Polygon polygon : polygons) {
            Vector3f polygonNormal = calculatePolygonNormal(vertices, polygon);
            if (polygonNormal == null) {
                continue;
            }
            for (int index : polygon.getVertexIndices()) {
                normals.get(index).add(polygonNormal);
            }
        }

        for (Vector3f normal : normals) {
            if (normal.length() > 0) {
                normal.normalize();
            }
        }

        return normals;
    }

    public static Vector3f calculatePolygonNormal(ArrayList<Vector3f> vertices, Polygon polygon) {
        ArrayList<Integer> indices = polygon.getVertexIndices();
        if (indices.size() < 3) {
            throw new IllegalArgumentException("У полигона меньше трёх вершин");
        }
        for (int index : indices) {
            if (index < 0 || index >= vertices.size()) {
                throw new IllegalArgumentException("Индекс вершины " + index + " вне диапазона");
            }
        }

        Vector3f v0 = vertices.get(indices.get(0));
        Vector3f v1 = vertices.get(indices.get(1));
        Vector3f v2 = vertices.get(indices.get(2));

        Vector3f a = new Vector3f();
        Vector3f b = new Vector3f();
        a.sub(v1, v0);
        b.sub(v2, v0);

        Vector3f normal = new Vector3f();
        normal.cross(a, b);

        if (normal.length() == 0) {
            return null;
        }
        normal.normalize();
        return normal;
    }

    public static void applyToModel(Model model) {
        model.normals = calculateVertexNormals(model.vertices, model.polygons);
        for (Polygon polygon : model.polygons) {
            polygon.setNormalIndices(new ArrayList<>(polygon.getVertexIndices()));
        }
    }

    public static void main(String[] args) throws IOException {
        String fileContent = Files.readString(Path.of(args[0]));
        Model model = ObjReader.read(fileContent);

        applyToModel(model);

        for (Vector3f normal : model.normals) {
            System.out.println("vn " + normal.x + " " + normal.y + " " + normal.z);
        }
    }
}
