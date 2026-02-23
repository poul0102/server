package dev.mps.common.util;

public record BoundingBox(
        double southLat,
        double northLat,
        double westLng,
        double eastLng
) {}
