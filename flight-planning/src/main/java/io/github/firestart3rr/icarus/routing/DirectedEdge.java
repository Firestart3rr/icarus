package io.github.firestart3rr.icarus.routing;

public record DirectedEdge(
        NodeId from,
        NodeId to,
        double distanceMeters
) {
    public DirectedEdge {
        if (from == null || to == null) {
            throw new IllegalArgumentException("DirectedEdge endpoint must not be null");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("DirectedEdge cannot be self-loop");
        }
        if (!Double.isFinite(distanceMeters)) {
            throw new IllegalArgumentException("DirectedEdge distanceMeters must be finite");
        }
        if (distanceMeters < 0.0) {
            throw new IllegalArgumentException("DirectedEdge distanceMeters cannot be negative");
        }
        if (distanceMeters == 0.0) {
            distanceMeters = 0.0; // normalize -0.0 == 0.0
        }
    }
}
