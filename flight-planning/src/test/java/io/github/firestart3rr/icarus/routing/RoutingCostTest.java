package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class RoutingCostTest {

    @ParameterizedTest
    @ValueSource(doubles = {
            0.0,
            Double.MIN_VALUE,
            123.45,
            Double.MAX_VALUE
    })
    void shouldCreateRoutingCostAndPreserveExactValue(double validInput) {
        RoutingCost routingCost = new RoutingCost(validInput);

        assertThat(validInput).isEqualTo(routingCost.value());
    }

    @Test
    void shouldNormalizeNegativeZeroToPositiveZero() {
        RoutingCost fromNegativeZero = new RoutingCost(-0.0);
        RoutingCost fromPositiveZero = new RoutingCost(0.0);

        assertThat(fromNegativeZero).isEqualTo(fromPositiveZero);
        assertThat(fromNegativeZero).hasSameHashCodeAs(fromPositiveZero);
        assertThat(Double.doubleToRawLongBits(fromNegativeZero.value())).isZero();
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
    })
    void shouldRejectNonFiniteValues(double nonFiniteValue) {
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingCost(nonFiniteValue));
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            -Double.MIN_VALUE,
            -0.01,
            -Double.MAX_VALUE
    })
    void shouldRejectNegativeValues(double negativeValue) {
        assertThatIllegalArgumentException().isThrownBy(() -> new RoutingCost(negativeValue));
    }
}