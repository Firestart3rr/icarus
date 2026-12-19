package io.github.firestart3rr.icarus.routing;

import java.util.*;

public record RoutingGraph(
        Set<NodeId> nodes,
        Map<NodeId, List<DirectedEdge>> adjacency,
        double maxEdgeDistanceMeters
) {
    public RoutingGraph {
        if (!Double.isFinite(maxEdgeDistanceMeters) || maxEdgeDistanceMeters <= 0.0) {
            throw new IllegalArgumentException("maxEdgeDistanceMeters must be finite and positive");
        }
        if (nodes == null || adjacency == null) {
            throw new IllegalArgumentException("nodes and adjacency must not be null");
        }

        for (NodeId node : nodes) {
            if (node == null) {
                throw new IllegalArgumentException("nodes must not contain null");
            }
        }
        Set<NodeId> immutableNodes = Set.copyOf(nodes);

        if (adjacency.size() != immutableNodes.size()) {
            throw new IllegalArgumentException("adjacency keys must match nodes set exactly");
        }

        Map<NodeId, List<DirectedEdge>> copiedAdjacency = HashMap.newHashMap(adjacency.size());
        for (Map.Entry<NodeId, List<DirectedEdge>> entry : adjacency.entrySet()) {
            NodeId source = entry.getKey();
            List<DirectedEdge> edges = entry.getValue();

            if (source == null || edges == null) {
                throw new IllegalArgumentException("adjacency keys and edge lists must not be null");
            }
            if (!immutableNodes.contains(source)) {
                throw new IllegalArgumentException("adjacency contains node outside nodes set: " + source);
            }

            Set<NodeId> seenTargets = HashSet.newHashSet(edges.size());
            for (DirectedEdge edge : edges) {
                if (edge == null) {
                    throw new IllegalArgumentException("edge list must not contain null");
                }
                if (!edge.from().equals(source)) {
                    throw new IllegalArgumentException("edge source does not match adjacency key");
                }
                if (!immutableNodes.contains(edge.to())) {
                    throw new IllegalArgumentException("edge target does not exist in nodes set: " + edge.to());
                }
                if (edge.distanceMeters() > maxEdgeDistanceMeters) {
                    throw new IllegalArgumentException("edge distance exceeds maxEdgeDistanceMeters");
                }
                if (!seenTargets.add(edge.to())) {
                    throw new IllegalArgumentException("duplicate directed edge to target: " + edge.to());
                }
            }
            copiedAdjacency.put(source, List.copyOf(edges));
        }

        nodes = immutableNodes;
        adjacency = Map.copyOf(copiedAdjacency);
    }

    public boolean containsNode(NodeId nodeId) {
        if (nodeId == null) {
            throw new IllegalArgumentException("nodeId must not be null");
        }
        return nodes.contains(nodeId);
    }

    public List<DirectedEdge> outgoingEdges(NodeId nodeId) {
        if (!containsNode(nodeId)) {
            throw new IllegalArgumentException("nodeId does not exist in graph: " + nodeId);
        }
        return adjacency.get(nodeId);
    }
}
