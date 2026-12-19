package io.github.firestart3rr.icarus.routing;

public record RouteLeg(
        NodeId from,
        NodeId to,
        double distanceMeters
) {
    public RouteLeg {
        if (from == null || to == null) {
            throw new IllegalArgumentException("RouteLeg endpoint must not be null");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("RouteLeg cannot be self-loop");
        }
        if (!Double.isFinite(distanceMeters)) {
            throw new IllegalArgumentException("RouteLeg distanceMeters must be finite");
        }
        if (distanceMeters < 0.0) {
            throw new IllegalArgumentException("RouteLeg distanceMeters cannot be negative");
        }
        if (distanceMeters == 0.0) {
            distanceMeters = 0.0; // normalize -0.0 == 0.0
        }
    }
}
