package com.cgvsu;

import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {

        Path fileName = Path.of("../../3DModels/Faceform/WrapHead.obj");
        String fileContent = Files.readString(fileName);

        System.out.println("Loading model ...");
        Model model = ObjReader.read(fileContent);

        System.out.println("Vertices: " + model.vertices.size());
        System.out.println("Texture vertices: " + model.textureVertices.size());
        System.out.println("Original normals: " + model.normals.size());
        System.out.println("Polygons: " + model.polygons.size());

        System.out.println("Calculating normals ...");
        NormalCalculator.applyToModel(model);

        System.out.println("Calculated normals: " + model.normals.size());
        System.out.println("Normals calculation completed!");
    }
}
