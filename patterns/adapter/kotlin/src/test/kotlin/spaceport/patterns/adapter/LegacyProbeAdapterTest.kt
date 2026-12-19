package spaceport.patterns.adapter

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class LegacyProbeAdapterTest {

    @Nested
    inner class WithAWellFormedFrame {

        @Test
        fun `takes the ship name from the probe`() {
            val underTest = LegacyProbeAdapter(LegacyProbe("Lantern", "FUEL=40;TEMP=-63"))

            assertThat(underTest.reading().ship).isEqualTo("Lantern")
        }

        @Test
        fun `reads the fuel percentage`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63"))

            assertThat(underTest.reading().fuelPercent).isEqualTo(40)
        }

        @Test
        fun `converts the temperature from Celsius to Kelvin`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63"))

            assertThat(underTest.reading().hullKelvin).isEqualTo(210)
        }

        @Test
        fun `accepts the fields in any order`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("TEMP=-63;FUEL=40"))

            assertThat(underTest.reading()).isEqualTo(TelemetryReading("any-probe", 40, 210))
        }

        @Test
        fun `ignores fields it does not know`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=40;SIG=3;TEMP=-63"))

            assertThat(underTest.reading()).isEqualTo(TelemetryReading("any-probe", 40, 210))
        }

        @Test
        fun `can be made from the probe with asTelemetrySource`() {
            val underTest = aLegacyProbe("FUEL=40;TEMP=-63").asTelemetrySource()

            assertThat(underTest.reading()).isEqualTo(TelemetryReading("any-probe", 40, 210))
        }
    }

    @Nested
    inner class WithAMalformedFrame {

        @Test
        fun `rejects a frame without fuel`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("TEMP=-63"))

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.reading() }
                .withMessage("Frame from any-probe has no FUEL: TEMP=-63")
        }

        @Test
        fun `rejects a frame without temperature`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=40"))

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.reading() }
                .withMessage("Frame from any-probe has no TEMP: FUEL=40")
        }

        @Test
        fun `rejects a non-numeric value`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=forty;TEMP=-63"))

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.reading() }
                .withMessage("Frame from any-probe has a non-numeric FUEL: FUEL=forty;TEMP=-63")
        }

        @Test
        fun `rejects a field without an equals sign`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL40;TEMP=-63"))

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.reading() }
                .withMessage("Frame from any-probe has a malformed field 'FUEL40': FUEL40;TEMP=-63")
        }

        @Test
        fun `rejects a trailing separator`() {
            val underTest = LegacyProbeAdapter(aLegacyProbe("FUEL=40;TEMP=-63;"))

            assertThatIllegalArgumentException()
                .isThrownBy { underTest.reading() }
                .withMessage("Frame from any-probe has a malformed field '': FUEL=40;TEMP=-63;")
        }
    }
}
