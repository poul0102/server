package dev.mps.common.util;

public final class DistanceUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceUtils() {}

    public static double calculateDistanceKm(
            double lat1, double lon1,
            double lat2, double lon2
    ) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(dLon / 2), 2);

        double c = 2 * Math.asin(Math.sqrt(a));

        return EARTH_RADIUS_KM * c;
    }

    public static BoundingBox createBoundingBox(
            double lat,
            double lng,
            double radiusKm
    ) {
        final double earthRadius = EARTH_RADIUS_KM;

        double latDelta = Math.toDegrees(radiusKm / earthRadius);
        double lngDelta = Math.toDegrees(radiusKm / (earthRadius * Math.cos(Math.toRadians(lat))));

        return new BoundingBox(
                lat - latDelta,
                lat + latDelta,
                lng - lngDelta,
                lng + lngDelta
        );
    }
}
