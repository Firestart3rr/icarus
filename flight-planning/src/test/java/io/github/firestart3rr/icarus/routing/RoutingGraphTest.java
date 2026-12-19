package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.*;

import static org.assertj.core.api.Assertions.*;


class RoutingGraphTest {

    private static final NodeId EPWA = new NodeId("EPWA");
    private static final NodeId EPKK = new NodeId("EPKK");
    private static final NodeId EPGD = new NodeId("EPGD");
    private static final double MAX_LEG = 300_000.0;

    @Test
    void shouldCreateValidGraphIncludingIsolatedNodeAndBoundaryEdgeLength() {
        DirectedEdge exactMaxEdge = new DirectedEdge(EPWA, EPKK, MAX_LEG);
        RoutingGraph graph = new RoutingGraph(
                Set.of(EPWA, EPKK, EPGD),
                Map.of(
                        EPWA, List.of(exactMaxEdge),
                        EPKK, List.of(),
                        EPGD, List.of()
                ),
                MAX_LEG
        );

        assertThat(graph.containsNode(EPWA)).isTrue();
        assertThat(graph.containsNode(EPGD)).isTrue();
        assertThat(graph.containsNode(new NodeId("EPWR"))).isFalse();
        assertThat(graph.outgoingEdges(EPWA)).containsExactly(exactMaxEdge);
        assertThat(graph.outgoingEdges(EPGD)).isEmpty();
    }

    @Test
    void shouldAllowEmptyGraph() {
        RoutingGraph graph = new RoutingGraph(Set.of(), Map.of(), MAX_LEG);

        assertThat(graph.nodes()).isEmpty();
        assertThat(graph.adjacency()).isEmpty();
    }

    @Test
    void shouldDefensivelyCopyNodesMapAndEdgeLists() {
        Set<NodeId> mutableNodes = new HashSet<>(Set.of(EPWA, EPKK));
        List<DirectedEdge> mutableEdges = new ArrayList<>(List.of(new DirectedEdge(EPWA, EPKK, 100_000.0)));
        Map<NodeId, List<DirectedEdge>> mutableAdjacency = new HashMap<>();
        mutableAdjacency.put(EPWA, mutableEdges);
        mutableAdjacency.put(EPKK, new ArrayList<>());

        RoutingGraph graph = new RoutingGraph(mutableNodes, mutableAdjacency, MAX_LEG);

        // Mutacja kolekcji wejściowych po konstrukcji
        mutableNodes.add(EPGD);
        mutableEdges.clear();
        mutableAdjacency.put(EPGD, List.of());

        assertThat(graph.nodes()).containsExactlyInAnyOrder(EPWA, EPKK);
        assertThat(graph.outgoingEdges(EPWA)).hasSize(1);

        // Kolekcje zwracane z grafu muszą być niemutowalne
        assertThatThrownBy(() -> graph.nodes().add(EPGD)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> graph.adjacency().put(EPGD, List.of())).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> graph.outgoingEdges(EPWA).clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            0.0,
            -0.0,
            -Double.MIN_VALUE,
            -100.0,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
    })
    void shouldRejectInvalidMaxEdgeDistance(double invalidMaxDistance) {
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(Set.of(), Map.of(), invalidMaxDistance));
    }

    @Test
    void shouldRejectNullArgumentsAndNullCollectionElements() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(null, Map.of(), MAX_LEG));
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(Set.of(), null, MAX_LEG));

        Set<NodeId> nodesWithNull = new HashSet<>();
        nodesWithNull.add(null);
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(nodesWithNull, Map.of(), MAX_LEG));

        Map<NodeId, List<DirectedEdge>> adjacencyWithNullKey = new HashMap<>();
        adjacencyWithNullKey.put(null, List.of());
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(Set.of(EPWA), adjacencyWithNullKey, MAX_LEG));

        Map<NodeId, List<DirectedEdge>> adjacencyWithNullList = new HashMap<>();
        adjacencyWithNullList.put(EPWA, null);
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(Set.of(EPWA), adjacencyWithNullList, MAX_LEG));

        List<DirectedEdge> edgesWithNull = new ArrayList<>();
        edgesWithNull.add(null);
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingGraph(Set.of(EPWA), Map.of(EPWA, edgesWithNull), MAX_LEG));
    }

    @Test
    void shouldRejectMismatchBetweenNodesAndAdjacencyKeys() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA, EPKK),
                        Map.of(EPWA, List.of()),
                        MAX_LEG
                ));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA),
                        Map.of(EPKK, List.of()),
                        MAX_LEG
                ));
    }

    @Test
    void shouldRejectEdgeWithWrongSourceOrUnknownTarget() {
        DirectedEdge wrongSourceEdge = new DirectedEdge(EPKK, EPWA, 100_000.0);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA, EPKK),
                        Map.of(
                                EPWA, List.of(wrongSourceEdge),
                                EPKK, List.of()
                        ),
                        MAX_LEG
                ));

        DirectedEdge unknownTargetEdge = new DirectedEdge(EPWA, EPGD, 100_000.0);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA),
                        Map.of(EPWA, List.of(unknownTargetEdge)),
                        MAX_LEG
                ));
    }

    @Test
    void shouldRejectEdgeExceedingMaxEdgeDistanceBySingleUlp() {
        DirectedEdge slightlyTooLong = new DirectedEdge(EPWA, EPKK, Math.nextUp(MAX_LEG));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA, EPKK),
                        Map.of(
                                EPWA, List.of(slightlyTooLong),
                                EPKK, List.of()
                        ),
                        MAX_LEG
                ));
    }

    @Test
    void shouldRejectDuplicateDirectedEdgeBetweenSamePairOfNodes() {
        DirectedEdge first = new DirectedEdge(EPWA, EPKK, 100_000.0);
        DirectedEdge duplicate = new DirectedEdge(EPWA, EPKK, 120_000.0);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RoutingGraph(
                        Set.of(EPWA, EPKK),
                        Map.of(
                                EPWA, List.of(first, duplicate),
                                EPKK, List.of()
                        ),
                        MAX_LEG
                ));
    }

    @Test
    void shouldRejectNullAndUnknownNodeInQueryMethods() {
        RoutingGraph graph = new RoutingGraph(
                Set.of(EPWA),
                Map.of(EPWA, List.of()),
                MAX_LEG
        );

        assertThatIllegalArgumentException().isThrownBy(() -> graph.containsNode(null));
        assertThatIllegalArgumentException().isThrownBy(() -> graph.outgoingEdges(null));
        assertThatIllegalArgumentException().isThrownBy(() -> graph.outgoingEdges(EPKK));
    }
}