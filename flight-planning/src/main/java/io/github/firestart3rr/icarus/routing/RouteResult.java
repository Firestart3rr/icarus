package io.github.firestart3rr.icarus.routing;


import java.util.List;

public sealed interface RouteResult permits RouteResult.Found, RouteResult.Unreachable {

    record Found(
            NodeId origin,
            NodeId destination,
            List<RouteLeg> legs,
            RoutingCost optimazationCost
    ) implements RouteResult {
        public Found {
            if (origin == null || destination == null || legs == null || optimazationCost == null) {
                throw new IllegalArgumentException("Found components must not be null");
            }
            for (RouteLeg leg : legs) {
                if (leg == null) {
                    throw new IllegalArgumentException("legs must not contain null");
                }
            }

            List<RouteLeg> immutableLegs = List.copyOf(legs);

            if (origin.equals(destination)) {
                if (!immutableLegs.isEmpty()) {
                    throw new IllegalArgumentException("Zero-length route not contain legs");
                }
                if (optimazationCost.value() != 0.0) {
                    throw new IllegalArgumentException("Zero-length route must have zero optimazationCost");
                }
            } else {
                if (immutableLegs.isEmpty()) {
                    throw new IllegalArgumentException("Route between distinct nodes must contain at least one leg");
                }
                if (!immutableLegs.getFirst().from().equals(origin)) {
                    throw new IllegalArgumentException("First leg must start at origin");
                }
                if (!immutableLegs.getLast().to().equals(destination)) {
                    throw new IllegalArgumentException("Last leg must end at destination");
                }
                for (int i = 0; i < immutableLegs.size() - 1; i++) {
                    if (!immutableLegs.get(i).to().equals(immutableLegs.get(i + 1).from())) {
                        throw new IllegalArgumentException("Route legs must form a continuous chain");
                    }
                }
            }

            legs = immutableLegs;
        }

        public double totalDistanceMeters() {
            double total = 0.0;
            for (RouteLeg leg : legs) {
                total += leg.distanceMeters();
            }
            return total;
        }

        public int intermediateStops() {
            return Math.max(0, legs.size() - 1);
        }
    }

    record Unreachable(
            NodeId origin,
            NodeId destination
    ) implements RouteResult {
        public Unreachable {
            if (origin == null || destination == null) {
                throw new IllegalArgumentException("Unreachable endpoints must not be null");
            }
            if (origin.equals(destination)) {
                throw new IllegalArgumentException("Origin is always reachable from itself");
            }
        }
    }
}

