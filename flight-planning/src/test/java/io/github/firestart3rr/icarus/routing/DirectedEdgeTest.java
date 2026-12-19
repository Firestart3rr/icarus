package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class DirectedEdgeTest {

    private static final NodeId EPWA = new NodeId("EPWA");
    private static final NodeId EPKK = new NodeId("EPKK");

    @ParameterizedTest
    @ValueSource(doubles = {0.0, Double.MIN_VALUE, 250_000.0, Double.MAX_VALUE})
    void shouldCreateDirectedEdgeWithValidDistance(double validDistance) {
        DirectedEdge edge = new DirectedEdge(EPWA, EPKK, validDistance);

        assertThat(edge.from()).isEqualTo(EPWA);
        assertThat(edge.to()).isEqualTo(EPKK);
        assertThat(edge.distanceMeters()).isEqualTo(validDistance);
    }

    @Test
    void shouldNormalizeNegativeZeroToPositiveZero() {
        DirectedEdge fromNegativeZero = new DirectedEdge(EPWA, EPKK, -0.0);
        DirectedEdge fromPositiveZero = new DirectedEdge(EPWA, EPKK, 0.0);

        assertThat(fromNegativeZero).isEqualTo(fromPositiveZero);
        assertThat(fromNegativeZero).hasSameHashCodeAs(fromPositiveZero);
        assertThat(Double.doubleToRawLongBits(fromNegativeZero.distanceMeters())).isZero();
    }

    @Test
    void shouldRejectNullEndpoints() {
        assertThatIllegalArgumentException().isThrownBy(() -> new DirectedEdge(null, EPKK, 100.0));
        assertThatIllegalArgumentException().isThrownBy(() -> new DirectedEdge(EPWA, null, 100.0));
    }

    @Test
    void shouldRejectSelfLoop() {
        assertThatIllegalArgumentException().isThrownBy(() -> new DirectedEdge(EPWA, new NodeId("EPWA"), 100.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY,
            -Double.MIN_VALUE,
            -1.0
    })
    void shouldRejectInvalidDistances(double invalidDistance) {
        assertThatIllegalArgumentException().isThrownBy(() -> new DirectedEdge(EPWA, EPKK, invalidDistance));
    }
}