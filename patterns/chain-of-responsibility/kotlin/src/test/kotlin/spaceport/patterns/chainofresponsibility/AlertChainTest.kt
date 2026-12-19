package spaceport.patterns.chainofresponsibility

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import spaceport.patterns.chainofresponsibility.Severity.EMERGENCY
import spaceport.patterns.chainofresponsibility.Severity.MINOR
import spaceport.patterns.chainofresponsibility.Severity.MODERATE
import spaceport.patterns.chainofresponsibility.Severity.SERIOUS

class AlertChainTest {

    @Nested
    inner class OnACrewedShip {

        private val underTest = aCrewedShipChain()

        @Test
        fun `lets the onboard computer handle a minor alert`() {
            val resolution = underTest.handle(anAlert(severity = MINOR))

            assertThat(resolution.handledBy).isEqualTo("Onboard computer")
        }

        @Test
        fun `lets the crew handle a moderate alert`() {
            val resolution = underTest.handle(anAlert(severity = MODERATE))

            assertThat(resolution.handledBy).isEqualTo("Crew")
        }

        @Test
        fun `lets mission control handle a serious alert`() {
            val resolution = underTest.handle(anAlert(severity = SERIOUS))

            assertThat(resolution.handledBy).isEqualTo("Mission control")
        }

        @Test
        fun `lets the director handle an emergency`() {
            val resolution = underTest.handle(anAlert(severity = EMERGENCY))

            assertThat(resolution.handledBy).isEqualTo("Director")
        }
    }

    @Nested
    inner class OnAProbe {

        private val underTest = aProbeChain()

        @Test
        fun `sends a moderate alert straight to mission control`() {
            val resolution = underTest.handle(anAlert(severity = MODERATE))

            assertThat(resolution.handledBy).isEqualTo("Mission control")
        }

        @Test
        fun `still lets the onboard computer handle a minor alert`() {
            val resolution = underTest.handle(anAlert(severity = MINOR))

            assertThat(resolution.handledBy).isEqualTo("Onboard computer")
        }
    }

    @Nested
    inner class WhenNoHandlerTakesTheAlert {

        private val underTest = AlertChain(onboardComputer)

        @Test
        fun `reports the alert as unhandled`() {
            val resolution = underTest.handle(anAlert(severity = SERIOUS))

            assertThat(resolution.handled).isFalse()
        }

        @Test
        fun `keeps the alert in the resolution`() {
            val alert = anAlert(ship = "Swift", severity = SERIOUS)

            val resolution = underTest.handle(alert)

            assertThat(resolution.alert).isEqualTo(alert)
        }
    }
}
