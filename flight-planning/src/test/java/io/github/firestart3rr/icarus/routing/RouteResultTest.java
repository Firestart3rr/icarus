package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class RouteResultTest {

    private static final NodeId EPWA = new NodeId("EPWA");
    private static final NodeId EPLL = new NodeId("EPLL");
    private static final NodeId EPKK = new NodeId("EPKK");
    private static final NodeId EPGD = new NodeId("EPGD");

    // --- Warian Found - przypadki poprawne ---

    @Test
    void shouldCreateZeroLengthRouteWhenOriginEqualsDestination() {
        RouteResult.Found found = new RouteResult.Found(
                EPWA,
                new NodeId("EPWA"),
                List.of(),
                new RoutingCost(0.0)
        );

        assertThat(found.legs()).isEmpty();
        assertThat(found.totalDistanceMeters()).isZero();
        assertThat(found.intermediateStops()).isZero();
        assertThat(found.optimazationCost()).isEqualTo(new RoutingCost(0.0));
    }

    @Test
    void shouldCreateDirectRouteWithZeroIntermediateStops() {
        RouteLeg directLeg = new RouteLeg(EPWA, EPKK, 250_000.0);
        RoutingCost cost = new RoutingCost(280_000.0);

        RouteResult.Found found = new RouteResult.Found(EPWA, EPKK, List.of(directLeg), cost);

        assertThat(found.legs()).containsExactly(directLeg);
        assertThat(found.totalDistanceMeters()).isEqualTo(250_000.0);
        assertThat(found.intermediateStops()).isZero();
        assertThat(found.optimazationCost()).isEqualTo(cost);
    }

    @Test
    void shouldComputeTotalDistanceAndIntermediateStopsForMultiLegRoute() {
        RouteLeg leg1 = new RouteLeg(EPGD, EPWA, 280_000.0);
        RouteLeg leg2 = new RouteLeg(EPWA, EPLL, 120_000.0);
        RouteLeg leg3 = new RouteLeg(EPLL, EPKK, 190_000.0);
        RoutingCost cost = new RoutingCost(680_000.0);

        RouteResult.Found found = new RouteResult.Found(
                EPGD,
                EPKK,
                List.of(leg1, leg2, leg3),
                cost
        );

        assertThat(found.totalDistanceMeters()).isEqualTo(590_000.0);
        assertThat(found.intermediateStops()).isEqualTo(2);
    }

    @Test
    void shouldDefensivelyCopyLegsListInFound() {
        List<RouteLeg> mutableLegs = new ArrayList<>();
        mutableLegs.add(new RouteLeg(EPWA, EPKK, 250_000.0));

        RouteResult.Found found = new RouteResult.Found(
                EPWA,
                EPKK,
                mutableLegs,
                new RoutingCost(250_000.0)
        );

        mutableLegs.clear();

        assertThat(found.legs()).hasSize(1);
        assertThatThrownBy(() -> found.legs().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    // ---Wariant Found: naruszenia niezmienników ---

    @Test
    void shouldRejectNullComponentsAndNullElementsInLegs() {
        List<RouteLeg> validLegs = List.of(new RouteLeg(EPWA, EPKK, 250_000.0));
        RoutingCost cost = new RoutingCost(250_000.0);

        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(null, EPKK, validLegs, cost));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, null, validLegs, cost));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPKK, null, cost));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPKK, validLegs, null));

        List<RouteLeg> legsWithNull = new ArrayList<>();
        legsWithNull.add(new RouteLeg(EPWA, EPKK, 250_000.0));
        legsWithNull.add(null);
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPKK, legsWithNull, cost));
    }

    @Test
    void shouldRejectZeroLengthRouteWithLegsOrNonZeroCost() {
        List<RouteLeg> loopLegs = List.of(
                new RouteLeg(EPWA, EPKK, 250_000.0),
                new RouteLeg(EPKK, EPWA, 250_000.0)
        );

        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPWA, loopLegs, new RoutingCost(0.0)));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPWA, List.of(), new RoutingCost(Double.MIN_VALUE)));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPWA, loopLegs, new RoutingCost(100.0)));
    }

    @Test
    void shouldRejectDistinctEndpointsWithEmptyLegs() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPKK, List.of(), new RoutingCost(0.0)));
    }

    @Test
    void shouldRejectRouteWithMismatchedOriginOrDestination() {
        RouteLeg leg = new RouteLeg(EPLL, EPKK, 190_000.0);
        RoutingCost cost = new RoutingCost(190_000.0);

        // First leg doesn't start at origin
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPWA, EPKK, List.of(leg), cost));

        // Last leg doesn't start at end
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(EPLL, EPWA, List.of(leg), cost));
    }

    @Test
    void shouldRejectDiscontinuousChainOfLegs() {
        RouteLeg first = new RouteLeg(EPGD, EPWA, 280_000.0);
        RouteLeg disconnectedSecond = new RouteLeg(EPLL, EPKK, 190_000.0);

        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Found(
                EPGD,
                EPKK,
                List.of(first, disconnectedSecond),
                new RoutingCost(470_000.0)
        ));
    }

    // --- Unreachable ---

    @Test
    void shouldCreateUnreachableForDistinctNodes() {
        RouteResult.Unreachable unreachable = new RouteResult.Unreachable(EPWA, EPKK);

        assertThat(unreachable.origin()).isEqualTo(EPWA);
        assertThat(unreachable.destination()).isEqualTo(EPKK);
    }

    @Test
    void shouldRejectInvalidUnreachableEndpoints() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Unreachable(null, EPKK));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Unreachable(EPWA, null));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteResult.Unreachable(EPWA, new NodeId("EPWA")));
    }
}