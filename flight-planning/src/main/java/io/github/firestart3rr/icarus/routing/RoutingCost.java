package io.github.firestart3rr.icarus.routing;

public record RoutingCost(double value) {

    public RoutingCost {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("RoutingCost must contain finite value");
        }

        if (value < 0.0) {
            throw new IllegalArgumentException("RoutingCost cannot be negative");
        }

        if (value == 0.0) {
            value = 0.0;  // normalize -0.0 == 0.0
        }
    }
}
