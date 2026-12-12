package com.cgvsu.math;

public class Vector3f {
    public float x;
    public float y;
    public float z;

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public void normalize() {
        float length = length();
        if (length > 0) {
            x /= length;
            y /= length;
            z /= length;
        }
    }

    public void add(Vector3f other) {
        x += other.x;
        y += other.y;
        z += other.z;
    }

    public boolean epsilonEquals(Vector3f other, float epsilon) {
        return Math.abs(x - other.x) <= epsilon
                && Math.abs(y - other.y) <= epsilon
                && Math.abs(z - other.z) <= epsilon;
    }

    public boolean equals(Vector3f other) {
        final float eps = 1e-7f;
        return Math.abs(x - other.x) < eps
                && Math.abs(y - other.y) < eps
                && Math.abs(z - other.z) < eps;
    }
}