package spaceport.patterns.observer

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class TelemetryListenersTest {

    private val screen = mutableListOf<String>()

    @Nested
    inner class FuelGaugeListener {

        private val underTest = FuelGauge { screen += it }

        @Test
        fun `shows the fuel level of the ship`() {
            underTest.onReading(aReading(ship = "Swift", fuelPercent = 82))

            assertThat(screen).containsExactly("Fuel gauge  | Swift: 82% fuel")
        }
    }

    @Nested
    inner class HullTemperatureAlarmAboveTheThreshold {

        private val underTest = HullTemperatureAlarm(thresholdKelvin = 1000) { screen += it }

        @Test
        fun `raises the alarm`() {
            underTest.onReading(aReading(ship = "Swift", hullKelvin = 1180))

            assertThat(screen).containsExactly("Hull alarm  | Swift: hull at 1180 K, above 1000 K!")
        }
    }

    @Nested
    inner class HullTemperatureAlarmAtOrBelowTheThreshold {

        private val underTest = HullTemperatureAlarm(thresholdKelvin = 1000) { screen += it }

        @Test
        fun `stays silent below the threshold`() {
            underTest.onReading(aReading(hullKelvin = 640))

            assertThat(screen).isEmpty()
        }

        @Test
        fun `stays silent at the threshold`() {
            underTest.onReading(aReading(hullKelvin = 1000))

            assertThat(screen).isEmpty()
        }
    }

    @Nested
    inner class MissionLogListener {

        private val underTest = MissionLog { screen += it }

        @Test
        fun `records every value of the reading`() {
            underTest.onReading(aReading(ship = "Swift", fuelPercent = 79, hullKelvin = 1180))

            assertThat(screen).containsExactly("Mission log | Swift: fuel 79%, hull 1180 K")
        }
    }
}
