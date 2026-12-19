package io.github.firestart3rr.icarus.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class NodeIdTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "EPWA",
            "PL-0042",
            "A",
            "epwa",
            "EP WA"
    })
    void shouldCreateNodeIdAndPreserveExactValue(String validInput) {
        NodeId nodeId = new NodeId(validInput);

        assertThat(nodeId.value()).isEqualTo(validInput);
    }

    @Test
    void shouldRejectNullValue() {
        assertThatIllegalArgumentException().isThrownBy(() -> new NodeId(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "   ",
            "\t",
            "\n",
            "\u00A0",   // NO-BREAK SPACE
            "\u202F",   // NARROW NO-BREAK SPACE
            " EPWA",
            "EPWA ",
            "\tEPWA",
            "EPWA\n",
            "\u00A0EPWA",
            "EPWA\u00A0"
    })
    void shouldRejectEmptyBlankAndEdgeWhitespaceValues(String invalidValue) {
        assertThatIllegalArgumentException().isThrownBy(() -> new NodeId(invalidValue));
    }
}