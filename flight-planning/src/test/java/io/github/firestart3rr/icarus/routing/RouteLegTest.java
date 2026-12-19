package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class RouteLegTest {

    private static final NodeId EPWA = new NodeId("EPWA");
    private static final NodeId EPKK = new NodeId("EPKK");

    @ParameterizedTest
    @ValueSource(doubles = {0.0, Double.MIN_VALUE, 250_000.0, Double.MAX_VALUE})
    void shouldCreateDirectedEdgeWithValidDistance(double validDistance) {
        RouteLeg leg = new RouteLeg(EPWA, EPKK, validDistance);

        assertThat(leg.from()).isEqualTo(EPWA);
        assertThat(leg.to()).isEqualTo(EPKK);
        assertThat(leg.distanceMeters()).isEqualTo(validDistance);
    }

    @Test
    void shouldNormalizeNegativeZeroToPositiveZero() {
        RouteLeg fromNegativeZero = new RouteLeg(EPWA, EPKK, -0.0);
        RouteLeg fromPositiveZero = new RouteLeg(EPWA, EPKK, 0.0);

        assertThat(fromNegativeZero).isEqualTo(fromPositiveZero);
        assertThat(fromNegativeZero).hasSameHashCodeAs(fromPositiveZero);
        assertThat(Double.doubleToRawLongBits(fromNegativeZero.distanceMeters())).isZero();
    }

    @Test
    void shouldRejectNullEndpoints() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteLeg(null, EPKK, 100.0));
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteLeg(EPWA, null, 100.0));
    }

    @Test
    void shouldRejectSelfLoop() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteLeg(EPWA, new NodeId("EPWA"), 100.0));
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
        assertThatIllegalArgumentException().isThrownBy(() -> new RouteLeg(EPWA, EPKK, invalidDistance));
    }
}